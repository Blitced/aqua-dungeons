package com.ylsoo.aquadungeons.manager;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.dungeon.*;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

/**
 * Manages active dungeon sessions including generation, mob spawning,
 * timers, and victory/defeat conditions.
 * A premium Ylsoo dungeon management system.
 */
public class DungeonManager {

    private final AquaDungeons plugin;
    private final Map<UUID, DungeonSession> activeSessions; // hostUUID -> session
    private final Map<String, DungeonSession> worldToSession; // worldName -> session

    public DungeonManager(AquaDungeons plugin) {
        this.plugin = plugin;
        this.activeSessions = new HashMap<>();
        this.worldToSession = new HashMap<>();
    }

    public void startDungeon(PartyManager.DungeonParty party) {
        Player host = party.getHost();

        // Create unique world name
        String worldName = "dungeon_" + host.getName().toLowerCase() + "_" + System.currentTimeMillis();

        // Create the world using Multiverse
        plugin.getWorldManager().createDungeonWorld(worldName, world -> {
            if (world == null) {
                host.sendMessage(plugin.getMessage("world-creation-failed"));
                return;
            }

            // Create session
            DungeonSession session = new DungeonSession(plugin, party, world);
            activeSessions.put(host.getUniqueId(), session);
            worldToSession.put(worldName, session);

            // Generate the dungeon
            DungeonGenerator generator = new DungeonGenerator(world);
            int roomCount = plugin.getConfig().getInt("dungeon.min-rooms", 8) +
                    new Random().nextInt(plugin.getConfig().getInt("dungeon.max-rooms", 15) -
                            plugin.getConfig().getInt("dungeon.min-rooms", 8));
            generator.generate(roomCount);

            session.setGenerator(generator);
            session.setRooms(generator.getRooms());
            session.setSpawnPoint(generator.getSpawnPoint());
            session.setTreasureLocation(generator.getTreasureLocation());

            // Fill chests with loot
            plugin.getLootManager().fillDungeonChests(session);

            // Teleport players and give kits
            for (Player member : party.getOnlineMembers()) {
                // Save original location only (inventory managed by kits)
                session.savePlayerLocation(member);

                // Teleport to dungeon
                member.teleport(generator.getSpawnPoint());

                // Clear inventory and give kit
                member.getInventory().clear();
                String kitName = party.getKit(member);
                if (kitName == null)
                    kitName = "warrior"; // Default kit
                plugin.getKitManager().giveKit(member, kitName);

                // Setup scoreboard
                plugin.getScoreboardManager().createDungeonScoreboard(member, session);

                // Send start message
                member.sendMessage(plugin.getMessage("dungeon-started"));
                member.sendMessage(
                        AquaDungeons.colorize("&7Tip: Find the treasure room to win! There is no time limit."));
                member.playSound(member.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 1.0f);

                // Add particle effects
                spawnStartEffects(member);
            }

            // Start elapsed time tracker (no timeout)
            startElapsedTimeTracker(session);

            // Spawn mobs in combat rooms
            spawnDungeonMobs(session);

            // Start boss bar
            createDungeonBossBar(session);

            // Start random dungeon events
            plugin.getEventsManager().startEventScheduler(session);

            party.setStarted(true);
        });
    }

    private void spawnStartEffects(Player player) {
        Location loc = player.getLocation();
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, loc.add(0, 1, 0), 50, 1, 1, 1, 0.1);
        player.getWorld().spawnParticle(Particle.END_ROD, loc, 30, 2, 2, 2, 0.05);
    }

    /**
     * Tracks elapsed time without timeout - dungeon is endless until treasure is
     * found
     */
    private void startElapsedTimeTracker(DungeonSession session) {
        session.setTimeRemaining(0); // Start at 0, counts up

        BukkitTask timerTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!session.isActive()) {
                    cancel();
                    return;
                }

                session.incrementElapsedTime();

                // Update scoreboards
                for (Player member : session.getParty().getOnlineMembers()) {
                    plugin.getScoreboardManager().updateDungeonScoreboard(member, session);
                }

                // Update boss bar
                updateBossBar(session);

                // No timeout check - dungeon is endless until treasure found!
            }
        }.runTaskTimer(plugin, 20L, 20L);

        session.setTimerTask(timerTask);
    }

    private void spawnDungeonMobs(DungeonSession session) {
        com.ylsoo.aquadungeons.dungeon.Difficulty difficulty = session.getParty().getDifficulty();
        List<String> mobTypes = plugin.getConfig().getStringList("dungeon.mobs.types");

        for (DungeonRoom room : session.getRooms()) {
            if (room.getType() == RoomType.COMBAT || room.getType() == RoomType.BOSS ||
                    (room.getType() == RoomType.PUZZLE && room.getPuzzleType() == PuzzleType.MOB_CLEAR)) {

                int mobCount = room.getMobSpawnCount();
                if (mobCount == 0) {
                    mobCount = plugin.getConfig().getInt("dungeon.mobs.min-per-room", 2) +
                            new Random().nextInt(plugin.getConfig().getInt("dungeon.mobs.max-per-room", 5) -
                                    plugin.getConfig().getInt("dungeon.mobs.min-per-room", 2));
                }

                World world = session.getWorld();
                Random random = new Random();

                for (int i = 0; i < mobCount; i++) {
                    Location spawnLoc = new Location(world,
                            room.getX() + 2 + random.nextInt(11),
                            room.getY() + 1,
                            room.getZ() + 2 + random.nextInt(11));

                    String mobTypeStr = mobTypes.get(random.nextInt(mobTypes.size()));
                    EntityType mobType = EntityType.valueOf(mobTypeStr);

                    Entity entity = world.spawnEntity(spawnLoc, mobType);
                    if (entity instanceof LivingEntity livingEntity) {
                        // Apply difficulty multipliers
                        if (livingEntity.getAttribute(Attribute.MAX_HEALTH) != null) {
                            double baseHealth = livingEntity.getAttribute(Attribute.MAX_HEALTH).getBaseValue();
                            double newHealth = baseHealth * difficulty.getHealthMultiplier();
                            livingEntity.getAttribute(Attribute.MAX_HEALTH).setBaseValue(newHealth);
                            livingEntity.setHealth(newHealth);
                        }

                        // Tag mob as dungeon mob
                        livingEntity.setCustomName(AquaDungeons.colorize("&c" + mobTypeStr.replace("_", " ")));
                        livingEntity.setCustomNameVisible(true);
                        livingEntity.addScoreboardTag("dungeon_mob");
                        livingEntity.addScoreboardTag("session_" + session.getSessionId());

                        session.addMob(livingEntity);
                    }
                }
            }
        }

        // Spawn boss if boss room exists
        if (session.getGenerator().getBossRoomLocation() != null) {
            spawnBoss(session);
        }
    }

    private void spawnBoss(DungeonSession session) {
        Location bossLoc = session.getGenerator().getBossRoomLocation();
        String bossTypeStr = plugin.getConfig().getString("dungeon.boss.type", "WARDEN");
        EntityType bossType = EntityType.valueOf(bossTypeStr);
        com.ylsoo.aquadungeons.dungeon.Difficulty difficulty = session.getParty().getDifficulty();

        Entity entity = session.getWorld().spawnEntity(bossLoc, bossType);
        if (entity instanceof LivingEntity boss) {
            double healthMult = plugin.getConfig().getDouble("dungeon.boss.health-multiplier", 2.0);

            if (boss.getAttribute(Attribute.MAX_HEALTH) != null) {
                double baseHealth = boss.getAttribute(Attribute.MAX_HEALTH).getBaseValue();
                double newHealth = baseHealth * healthMult * difficulty.getHealthMultiplier();
                boss.getAttribute(Attribute.MAX_HEALTH).setBaseValue(newHealth);
                boss.setHealth(newHealth);
            }

            boss.setCustomName(AquaDungeons.colorize("&4&l⚔ DUNGEON BOSS ⚔"));
            boss.setCustomNameVisible(true);
            boss.addScoreboardTag("dungeon_boss");
            boss.addScoreboardTag("session_" + session.getSessionId());
            boss.setGlowing(true);

            session.setBoss(boss);

            // Notify players
            for (Player member : session.getParty().getOnlineMembers()) {
                member.sendMessage(AquaDungeons.colorize("&4&l⚠ A powerful boss awaits in the Boss Chamber!"));
            }
        }
    }

    private void createDungeonBossBar(DungeonSession session) {
        BossBar bossBar = Bukkit.createBossBar(
                AquaDungeons.colorize("&6&l⚔ DUNGEON PROGRESS &6&l⚔"),
                BarColor.YELLOW,
                BarStyle.SEGMENTED_10);

        for (Player member : session.getParty().getOnlineMembers()) {
            bossBar.addPlayer(member);
        }

        session.setBossBar(bossBar);
    }

    private void updateBossBar(DungeonSession session) {
        BossBar bossBar = session.getBossBar();
        if (bossBar == null)
            return;

        int clearedRooms = session.getClearedRooms();
        int totalRooms = session.getRooms().size();
        double progress = (double) clearedRooms / totalRooms;

        bossBar.setProgress(Math.min(1.0, Math.max(0.0, progress)));
        bossBar.setTitle(AquaDungeons.colorize("&6&l⚔ Rooms: " + clearedRooms + "/" + totalRooms +
                " &8| &a⏱ " + formatTime(session.getTimeRemaining()) + " &6&l⚔"));
    }

    private String formatTime(int seconds) {
        int mins = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    public void endDungeon(DungeonSession session, boolean victory) {
        session.setActive(false);

        // Cancel timer
        if (session.getTimerTask() != null) {
            session.getTimerTask().cancel();
        }

        // Remove boss bar
        if (session.getBossBar() != null) {
            session.getBossBar().removeAll();
        }

        // Clear mobs
        for (LivingEntity mob : session.getMobs()) {
            if (mob != null && !mob.isDead()) {
                mob.remove();
            }
        }

        // Handle victory/defeat
        for (Player member : session.getParty().getOnlineMembers()) {
            if (victory) {
                member.sendMessage(plugin.getMessage("dungeon-complete"));
                member.playSound(member.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);

                // Victory effects
                Location loc = member.getLocation();
                member.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, loc.add(0, 1, 0), 100, 2, 2, 2, 0.1);

                // Update stats
                plugin.getStatsManager().recordVictory(member, session);
            } else {
                member.sendMessage(plugin.getMessage("dungeon-failed"));
                member.playSound(member.getLocation(), Sound.ENTITY_WITHER_DEATH, 1.0f, 0.5f);

                // Update stats
                plugin.getStatsManager().recordDefeat(member, session);
            }

            // Restore scoreboard
            plugin.getScoreboardManager().removeDungeonScoreboard(member);

            // Teleport back after delay
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                Location originalLoc = session.getOriginalLocation(member);
                if (originalLoc != null) {
                    member.teleport(originalLoc);
                } else {
                    member.teleport(member.getWorld().getSpawnLocation());
                }

                // Clear dungeon inventory (kits are temporary)
                member.getInventory().clear();
            }, 100L); // 5 seconds delay
        }

        // Delete dungeon world after delay
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            plugin.getWorldManager().deleteDungeonWorld(session.getWorld().getName());
        }, 200L); // 10 seconds delay

        // Cleanup session
        activeSessions.remove(session.getParty().getHost().getUniqueId());
        worldToSession.remove(session.getWorld().getName());
        plugin.getPartyManager().removeParty(session.getParty());
    }

    public void handlePlayerDeath(Player player, DungeonSession session) {
        session.incrementDeaths();
        session.addDeath(player);

        // Notify other players
        for (Player member : session.getParty().getOnlineMembers()) {
            if (!member.equals(player)) {
                member.sendMessage(plugin.getMessage("player-died").replace("%player%", player.getName()));
            }
        }

        // Check if all players are dead
        int aliveCount = 0;
        for (Player member : session.getParty().getOnlineMembers()) {
            if (!session.getDeadPlayers().contains(member.getUniqueId())) {
                aliveCount++;
            }
        }

        if (aliveCount == 0) {
            endDungeon(session, false);
        } else {
            // Respawn player after delay with reduced gear
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline() && session.isActive()) {
                    player.teleport(session.getSpawnPoint());
                    player.setHealth(player.getAttribute(Attribute.MAX_HEALTH).getValue());
                    player.setFoodLevel(20);
                    session.getDeadPlayers().remove(player.getUniqueId());

                    player.sendMessage(AquaDungeons.colorize("&aYou have respawned! Be more careful this time."));
                }
            }, 100L); // 5 second respawn
        }
    }

    public void handleMobKill(Player killer, LivingEntity mob, DungeonSession session) {
        session.addKill(killer);
        session.removeMob(mob);

        // Update scoreboard
        plugin.getScoreboardManager().updateDungeonScoreboard(killer, session);

        // Check if room is cleared
        DungeonRoom room = getRoomAtLocation(session, mob.getLocation());
        if (room != null && room.requiresClear()) {
            boolean allCleared = true;
            for (LivingEntity dungeonMob : session.getMobs()) {
                if (room.containsLocation(dungeonMob.getLocation())) {
                    allCleared = false;
                    break;
                }
            }

            if (allCleared) {
                room.setCleared(true);
                session.incrementClearedRooms();
                room.setPuzzleSolved(true);

                // Notify players
                for (Player member : session.getParty().getOnlineMembers()) {
                    member.sendMessage(AquaDungeons.colorize("&a✓ Room cleared!"));
                    member.playSound(member.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
                }
            }
        }

        // Check if boss was killed
        if (mob.getScoreboardTags().contains("dungeon_boss")) {
            session.setBossDefeated(true);
            for (Player member : session.getParty().getOnlineMembers()) {
                member.sendMessage(AquaDungeons.colorize("&6&l✦ BOSS DEFEATED! ✦"));
                member.playSound(member.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
            }
        }
    }

    public void handleTreasureFound(Player player, DungeonSession session) {
        // Victory!
        for (Player member : session.getParty().getOnlineMembers()) {
            member.sendMessage(plugin.getMessage("treasure-found"));
            member.playSound(member.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        }

        endDungeon(session, true);
    }

    private DungeonRoom getRoomAtLocation(DungeonSession session, Location location) {
        for (DungeonRoom room : session.getRooms()) {
            if (room.containsLocation(location)) {
                return room;
            }
        }
        return null;
    }

    public DungeonSession getSession(Player player) {
        PartyManager.DungeonParty party = plugin.getPartyManager().getParty(player);
        if (party == null)
            return null;
        return activeSessions.get(party.getHost().getUniqueId());
    }

    public DungeonSession getSessionByWorld(String worldName) {
        return worldToSession.get(worldName);
    }

    public boolean isInDungeon(Player player) {
        DungeonSession session = getSession(player);
        return session != null && session.isActive();
    }

    public void cleanupAllDungeons() {
        for (DungeonSession session : new ArrayList<>(activeSessions.values())) {
            endDungeon(session, false);
        }
    }

    public Collection<DungeonSession> getActiveSessions() {
        return activeSessions.values();
    }
}
