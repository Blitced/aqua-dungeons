package com.ylsoo.aquadungeons.combat;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

/**
 * Advanced combat system with elite mobs, combos, and revives.
 * A premium Ylsoo combat engine.
 */
public class CombatManager {

    private final AquaDungeons plugin;
    private final Map<UUID, ComboTracker> playerCombos;
    private final Map<UUID, DownedPlayer> downedPlayers;
    private final Random random = new Random();

    public CombatManager(AquaDungeons plugin) {
        this.plugin = plugin;
        this.playerCombos = new HashMap<>();
        this.downedPlayers = new HashMap<>();
    }

    // ==================== ELITE MOB SYSTEM ====================

    public LivingEntity spawnEliteMob(DungeonSession session, Location location, EntityType type) {
        World world = location.getWorld();
        Entity entity = world.spawnEntity(location, type);

        if (!(entity instanceof LivingEntity living)) {
            entity.remove();
            return null;
        }

        // Apply elite stats (3x health, 2x damage)
        if (living.getAttribute(Attribute.MAX_HEALTH) != null) {
            double baseHealth = living.getAttribute(Attribute.MAX_HEALTH).getBaseValue();
            living.getAttribute(Attribute.MAX_HEALTH).setBaseValue(baseHealth * 3);
            living.setHealth(baseHealth * 3);
        }

        if (living.getAttribute(Attribute.ATTACK_DAMAGE) != null) {
            double baseDamage = living.getAttribute(Attribute.ATTACK_DAMAGE).getBaseValue();
            living.getAttribute(Attribute.ATTACK_DAMAGE).setBaseValue(baseDamage * 2);
        }

        // Visual effects
        living.setGlowing(true);
        living.setCustomName(AquaDungeons.colorize("&c&l⚔ ELITE &c" + formatMobName(type) + " &c&l⚔"));
        living.setCustomNameVisible(true);
        living.addScoreboardTag("elite_mob");
        living.addScoreboardTag("session_" + session.getSessionId());

        // Add elite particles
        startEliteParticles(living);

        return living;
    }

    private void startEliteParticles(LivingEntity entity) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (entity.isDead() || !entity.isValid()) {
                    cancel();
                    return;
                }

                Location loc = entity.getLocation().add(0, 1, 0);
                entity.getWorld().spawnParticle(Particle.ENCHANT, loc, 10, 0.5, 0.5, 0.5, 0.1);
                entity.getWorld().spawnParticle(Particle.FLAME, loc, 3, 0.3, 0.3, 0.3, 0.01);
            }
        }.runTaskTimer(plugin, 0L, 10L);
    }

    public void handleEliteMobDeath(LivingEntity mob, Player killer, DungeonSession session) {
        Location loc = mob.getLocation();
        World world = loc.getWorld();

        // Death effects
        world.spawnParticle(Particle.TOTEM_OF_UNDYING, loc, 50, 1, 1, 1, 0.1);
        world.playSound(loc, Sound.ENTITY_WITHER_DEATH, 0.5f, 1.5f);

        // Drop elite loot
        dropEliteLoot(killer, loc);

        // Bonus XP and coins
        plugin.getProgressionManager().addExperience(killer, 100);
        plugin.getProgressionManager().addCoins(killer, 75);

        // Announce
        for (Player member : session.getParty().getOnlineMembers()) {
            member.sendMessage(
                    AquaDungeons.colorize("&6&l✦ " + killer.getName() + " &eslayed an &c&lELITE &emob! &6&l✦"));
        }
    }

    private void dropEliteLoot(Player killer, Location location) {
        Material[] eliteLoot = {
                Material.DIAMOND, Material.EMERALD, Material.GOLDEN_APPLE,
                Material.ENDER_PEARL, Material.EXPERIENCE_BOTTLE
        };

        // Drop 2-4 items
        int dropCount = 2 + random.nextInt(3);
        for (int i = 0; i < dropCount; i++) {
            ItemStack item = new ItemStack(eliteLoot[random.nextInt(eliteLoot.length)], 1 + random.nextInt(2));
            location.getWorld().dropItemNaturally(location, item);
        }

        // Rare chance for legendary item
        if (random.nextInt(100) < 15) {
            ItemStack legendary = createLegendaryItem();
            location.getWorld().dropItemNaturally(location, legendary);
            killer.sendMessage(AquaDungeons.colorize("&d&l✧ LEGENDARY DROP! ✧"));
        }
    }

    // ==================== MINI-BOSS SYSTEM ====================

    public LivingEntity spawnMiniBoss(DungeonSession session, Location location) {
        EntityType[] miniBossTypes = { EntityType.RAVAGER, EntityType.PIGLIN_BRUTE, EntityType.VINDICATOR };
        EntityType type = miniBossTypes[random.nextInt(miniBossTypes.length)];

        Entity entity = location.getWorld().spawnEntity(location, type);
        if (!(entity instanceof LivingEntity living))
            return null;

        // Mini-boss stats (5x health, 2.5x damage)
        if (living.getAttribute(Attribute.MAX_HEALTH) != null) {
            double baseHealth = living.getAttribute(Attribute.MAX_HEALTH).getBaseValue();
            living.getAttribute(Attribute.MAX_HEALTH).setBaseValue(baseHealth * 5);
            living.setHealth(baseHealth * 5);
        }

        living.setGlowing(true);
        living.setCustomName(AquaDungeons.colorize("&4&l⚔ MINI-BOSS ⚔"));
        living.setCustomNameVisible(true);
        living.addScoreboardTag("mini_boss");
        living.addScoreboardTag("session_" + session.getSessionId());

        // Give special abilities based on type
        applyMiniBossAbilities(living, type);

        // Announce
        for (Player member : session.getParty().getOnlineMembers()) {
            member.sendMessage(AquaDungeons.colorize("&4&l⚠ A MINI-BOSS HAS APPEARED! ⚠"));
            member.playSound(member.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.7f, 1.0f);
        }

        return living;
    }

    private void applyMiniBossAbilities(LivingEntity boss, EntityType type) {
        boss.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        boss.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 1, false, false));

        // Start ability timer
        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                if (boss.isDead() || !boss.isValid()) {
                    cancel();
                    return;
                }

                tick++;

                // Every 10 seconds, use special ability
                if (tick % 200 == 0) {
                    useMiniBossAbility(boss);
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void useMiniBossAbility(LivingEntity boss) {
        Location loc = boss.getLocation();
        World world = loc.getWorld();

        int ability = random.nextInt(3);
        switch (ability) {
            case 0 -> { // Ground slam
                world.playSound(loc, Sound.ENTITY_IRON_GOLEM_ATTACK, 2.0f, 0.5f);
                world.spawnParticle(Particle.EXPLOSION, loc, 20, 3, 1, 3, 0);

                // Damage nearby players
                for (Entity entity : loc.getNearbyEntities(5, 3, 5)) {
                    if (entity instanceof Player player) {
                        player.damage(6.0, boss);
                        player.setVelocity(player.getLocation().toVector().subtract(loc.toVector()).normalize()
                                .multiply(1.5).setY(0.5));
                    }
                }
            }
            case 1 -> { // Summon minions
                for (int i = 0; i < 3; i++) {
                    Location spawnLoc = loc.clone().add(random.nextInt(4) - 2, 0, random.nextInt(4) - 2);
                    world.spawnEntity(spawnLoc, EntityType.ZOMBIE);
                }
                world.playSound(loc, Sound.ENTITY_ZOMBIE_VILLAGER_CURE, 1.0f, 0.5f);
            }
            case 2 -> { // Rage mode
                boss.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 1));
                boss.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 100, 1));
                world.spawnParticle(Particle.ANGRY_VILLAGER, loc.add(0, 2, 0), 20, 0.5, 0.5, 0.5, 0.1);
            }
        }
    }

    // ==================== COMBO SYSTEM ====================

    public void registerKill(Player player) {
        UUID uuid = player.getUniqueId();
        ComboTracker tracker = playerCombos.computeIfAbsent(uuid, k -> new ComboTracker());

        tracker.addKill();
        int combo = tracker.getCombo();

        if (combo >= 3) {
            // Show combo message
            String comboText = getComboText(combo);
            player.sendMessage(AquaDungeons.colorize(comboText));

            // Play sound
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 0.8f + (combo * 0.1f));

            // Apply combo bonus
            applyComboBonus(player, combo);
        }

        // Reset combo after 5 seconds of no kills
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (tracker.getLastKillTime() == tracker.getLastKillTimeSnapshot()) {
                tracker.resetCombo();
            }
        }, 100L);

        tracker.snapshotTime();
    }

    private String getComboText(int combo) {
        if (combo >= 10)
            return "&c&l✦ GODLIKE! ✦ &6" + combo + "x COMBO!";
        if (combo >= 7)
            return "&d&l✦ UNSTOPPABLE! ✦ &6" + combo + "x COMBO!";
        if (combo >= 5)
            return "&e&l✦ RAMPAGE! ✦ &6" + combo + "x COMBO!";
        if (combo >= 3)
            return "&a&l✦ COMBO! ✦ &6" + combo + "x";
        return "";
    }

    private void applyComboBonus(Player player, int combo) {
        // Damage multiplier based on combo
        double damageBonus = 1.0 + (combo * 0.1); // +10% per combo level

        // Temporary strength effect
        int amplifier = Math.min(combo / 3, 2);
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 60, amplifier, false, false));

        // Bonus XP
        plugin.getProgressionManager().addExperience(player, combo * 5);
    }

    // ==================== REVIVE SYSTEM ====================

    public void enterDownedState(Player player, DungeonSession session) {
        UUID uuid = player.getUniqueId();

        // Create downed player state
        DownedPlayer downed = new DownedPlayer(player, player.getLocation());
        downedPlayers.put(uuid, downed);

        // Prevent actual death
        player.setHealth(1.0);
        player.setGameMode(GameMode.SPECTATOR);
        player.setAllowFlight(true);
        player.setFlying(false);

        // Anchor to death location
        player.teleport(downed.getDeathLocation());

        // Notify team
        for (Player member : session.getParty().getOnlineMembers()) {
            if (!member.equals(player)) {
                member.sendMessage(AquaDungeons
                        .colorize("&c&l⚠ " + player.getName() + " &cis downed! Revive them within 30 seconds!"));
            }
        }

        player.sendMessage(AquaDungeons.colorize("&c&l⚠ YOU ARE DOWNED! ⚠"));
        player.sendMessage(AquaDungeons.colorize("&7Wait for a teammate to revive you..."));

        // Show revive marker
        startReviveMarker(downed);

        // Start bleed-out timer
        startBleedoutTimer(downed, session);
    }

    private void startReviveMarker(DownedPlayer downed) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (downed.isRevived() || downed.isBledOut()) {
                    cancel();
                    return;
                }

                Location loc = downed.getDeathLocation().clone().add(0, 1, 0);
                loc.getWorld().spawnParticle(Particle.HEART, loc, 5, 0.3, 0.3, 0.3, 0.01);
                loc.getWorld().spawnParticle(Particle.END_ROD, loc, 10, 0.5, 1, 0.5, 0.02);
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void startBleedoutTimer(DownedPlayer downed, DungeonSession session) {
        new BukkitRunnable() {
            int seconds = 30;

            @Override
            public void run() {
                if (downed.isRevived()) {
                    cancel();
                    return;
                }

                seconds--;
                downed.setTimeRemaining(seconds);

                // Show countdown to downed player
                Player player = downed.getPlayer();
                if (player.isOnline()) {
                    player.sendActionBar(AquaDungeons.colorize("&c⏱ Bleed out in: &l" + seconds + "s"));
                }

                if (seconds <= 0) {
                    downed.setBledOut(true);
                    fullyDie(downed, session);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    public boolean attemptRevive(Player reviver, Player downed, DungeonSession session) {
        DownedPlayer downedState = downedPlayers.get(downed.getUniqueId());
        if (downedState == null || downedState.isRevived() || downedState.isBledOut()) {
            return false;
        }

        // Check distance
        if (reviver.getLocation().distance(downedState.getDeathLocation()) > 3) {
            reviver.sendMessage(AquaDungeons.colorize("&cGet closer to revive!"));
            return false;
        }

        // Start revive progress
        reviver.sendMessage(AquaDungeons.colorize("&a⟳ Reviving " + downed.getName() + "... Hold still!"));

        new BukkitRunnable() {
            int progress = 0;
            final int required = 60; // 3 seconds

            @Override
            public void run() {
                if (downedState.isRevived() || downedState.isBledOut()) {
                    cancel();
                    return;
                }

                // Check if reviver moved away
                if (reviver.getLocation().distance(downedState.getDeathLocation()) > 4) {
                    reviver.sendMessage(AquaDungeons.colorize("&cRevive cancelled - too far away!"));
                    cancel();
                    return;
                }

                progress++;

                // Show progress
                int bars = (progress * 10) / required;
                String progressBar = "&a" + "▌".repeat(bars) + "&7" + "▌".repeat(10 - bars);
                reviver.sendActionBar(AquaDungeons.colorize("&aReviving: " + progressBar));

                if (progress >= required) {
                    completeRevive(reviver, downedState, session);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        return true;
    }

    private void completeRevive(Player reviver, DownedPlayer downed, DungeonSession session) {
        downed.setRevived(true);
        downedPlayers.remove(downed.getPlayer().getUniqueId());

        Player player = downed.getPlayer();
        player.setGameMode(GameMode.SURVIVAL);
        player.teleport(downed.getDeathLocation());
        player.setHealth(player.getAttribute(Attribute.MAX_HEALTH).getValue() / 2);

        // Effects
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation(), 50, 1, 1, 1, 0.1);
        player.playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 1.0f, 1.0f);

        // Messages
        player.sendMessage(AquaDungeons.colorize("&a&l✓ You have been revived by " + reviver.getName() + "!"));
        reviver.sendMessage(AquaDungeons.colorize("&a&l✓ You revived " + player.getName() + "!"));

        // Bonus XP for reviver
        plugin.getProgressionManager().addExperience(reviver, 75);

        for (Player member : session.getParty().getOnlineMembers()) {
            if (!member.equals(player) && !member.equals(reviver)) {
                member.sendMessage(
                        AquaDungeons.colorize("&a" + reviver.getName() + " revived " + player.getName() + "!"));
            }
        }
    }

    private void fullyDie(DownedPlayer downed, DungeonSession session) {
        Player player = downed.getPlayer();
        player.setGameMode(GameMode.SPECTATOR);

        player.sendMessage(AquaDungeons.colorize("&c&l☠ YOU DIED ☠"));
        player.sendMessage(AquaDungeons.colorize("&7You will spectate until the dungeon ends."));

        session.addDeath(player);
        session.incrementDeaths();

        downedPlayers.remove(player.getUniqueId());
    }

    public boolean isPlayerDowned(Player player) {
        return downedPlayers.containsKey(player.getUniqueId());
    }

    // ==================== LEGENDARY ITEMS ====================

    private ItemStack createLegendaryItem() {
        LegendaryItem[] legendaries = LegendaryItem.values();
        LegendaryItem legendary = legendaries[random.nextInt(legendaries.length)];

        ItemStack item = new ItemStack(legendary.getMaterial());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize(legendary.getDisplayName()));

            List<String> lore = new ArrayList<>();
            lore.add(AquaDungeons.colorize("&d&lLEGENDARY"));
            lore.add("");
            for (String line : legendary.getLoreLines()) {
                lore.add(AquaDungeons.colorize(line));
            }
            lore.add("");
            lore.add(AquaDungeons.colorize("&7A premium Ylsoo artifact"));
            meta.setLore(lore);

            // Add enchant glow
            meta.addEnchant(org.bukkit.enchantments.Enchantment.UNBREAKING, 10, true);

            item.setItemMeta(meta);
        }
        return item;
    }

    // Utility
    private String formatMobName(EntityType type) {
        return type.name().replace("_", " ").toLowerCase();
    }

    // Inner classes
    private static class ComboTracker {
        private int combo = 0;
        private long lastKillTime = 0;
        private long lastKillSnapshot = 0;

        void addKill() {
            combo++;
            lastKillTime = System.currentTimeMillis();
        }

        void resetCombo() {
            combo = 0;
        }

        int getCombo() {
            return combo;
        }

        long getLastKillTime() {
            return lastKillTime;
        }

        long getLastKillTimeSnapshot() {
            return lastKillSnapshot;
        }

        void snapshotTime() {
            lastKillSnapshot = lastKillTime;
        }
    }

    public enum LegendaryItem {
        SOULREAPER("&5&l☠ Soulreaper", Material.NETHERITE_SWORD,
                "&7Steals life from enemies", "&a+10% Life Steal"),
        FROSTBANE("&b&l❄ Frostbane", Material.DIAMOND_SWORD,
                "&7Freezes enemies on hit", "&b+Slowness Effect"),
        THUNDERSTRIKE("&e&l⚡ Thunderstrike", Material.TRIDENT,
                "&7Calls lightning on critical hits", "&e+Lightning Damage"),
        PHOENIX_FEATHER("&6&l🔥 Phoenix Feather", Material.TOTEM_OF_UNDYING,
                "&7Rise from the ashes", "&6+Instant Revive"),
        VOID_WALKER("&8&l✧ Void Walker", Material.ELYTRA,
                "&7Phase through enemies", "&8+Invisibility Burst");

        private final String displayName;
        private final Material material;
        private final String[] loreLines;

        LegendaryItem(String displayName, Material material, String... loreLines) {
            this.displayName = displayName;
            this.material = material;
            this.loreLines = loreLines;
        }

        public String getDisplayName() {
            return displayName;
        }

        public Material getMaterial() {
            return material;
        }

        public String[] getLoreLines() {
            return loreLines;
        }
    }
}
