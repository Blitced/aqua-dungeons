package com.ylsoo.aquadungeons.puzzle;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

/**
 * Advanced puzzle system for premium dungeon experiences.
 * A sophisticated Ylsoo puzzle engine.
 */
public class PuzzleManager {

    private final AquaDungeons plugin;
    private final Map<String, ActivePuzzle> activePuzzles; // worldName -> puzzle
    private final Random random = new Random();

    public PuzzleManager(AquaDungeons plugin) {
        this.plugin = plugin;
        this.activePuzzles = new HashMap<>();
    }

    public enum AdvancedPuzzleType {
        MEMORY_SEQUENCE, // Remember and repeat colored block sequence
        PRESSURE_PLATES, // Step on plates in correct order
        TORCH_LIGHTING, // Light torches in pattern
        PARKOUR_CHALLENGE, // Complete parkour to unlock
        FLOOR_IS_LAVA, // Avoid certain blocks
        TIMED_SWITCHES, // Hit all switches within time limit
        COLOR_MATCHING, // Match colors on wool blocks
        LASER_MAZE, // Navigate through redstone "lasers"
        RIDDLE_DOOR, // Answer riddle correctly
        WAVE_SURVIVAL // Survive X waves of mobs
    }

    /**
     * Creates and starts a puzzle in a room
     */
    public void createPuzzle(DungeonSession session, Location center, AdvancedPuzzleType type) {
        ActivePuzzle puzzle = new ActivePuzzle(session, center, type);
        activePuzzles.put(session.getWorld().getName() + "_" + locationKey(center), puzzle);

        switch (type) {
            case MEMORY_SEQUENCE -> startMemoryPuzzle(puzzle);
            case PRESSURE_PLATES -> startPressurePlatePuzzle(puzzle);
            case TORCH_LIGHTING -> startTorchPuzzle(puzzle);
            case PARKOUR_CHALLENGE -> startParkourPuzzle(puzzle);
            case FLOOR_IS_LAVA -> startFloorIsLavaPuzzle(puzzle);
            case TIMED_SWITCHES -> startTimedSwitchPuzzle(puzzle);
            case COLOR_MATCHING -> startColorMatchingPuzzle(puzzle);
            case WAVE_SURVIVAL -> startWaveSurvivalPuzzle(puzzle);
        }
    }

    // ==================== MEMORY SEQUENCE PUZZLE ====================
    private void startMemoryPuzzle(ActivePuzzle puzzle) {
        Location center = puzzle.getCenter();
        World world = center.getWorld();

        // Create 4 colored blocks in a square
        Material[] colors = { Material.RED_WOOL, Material.BLUE_WOOL, Material.GREEN_WOOL, Material.YELLOW_WOOL };
        Location[] positions = {
                center.clone().add(2, 0, 0),
                center.clone().add(-2, 0, 0),
                center.clone().add(0, 0, 2),
                center.clone().add(0, 0, -2)
        };

        // Place colored blocks
        for (int i = 0; i < 4; i++) {
            positions[i].getBlock().setType(colors[i]);
            puzzle.addPuzzleBlock(positions[i], colors[i]);
        }

        // Generate sequence
        int sequenceLength = 4 + puzzle.getSession().getParty().getDifficulty().ordinal();
        List<Integer> sequence = new ArrayList<>();
        for (int i = 0; i < sequenceLength; i++) {
            sequence.add(random.nextInt(4));
        }
        puzzle.setSequence(sequence);

        // Announce puzzle
        broadcastToPuzzlePlayers(puzzle, "&d&l✦ MEMORY PUZZLE ✦");
        broadcastToPuzzlePlayers(puzzle, "&7Watch the sequence carefully and repeat it!");

        // Play sequence
        playMemorySequence(puzzle, positions, colors);
    }

    private void playMemorySequence(ActivePuzzle puzzle, Location[] positions, Material[] colors) {
        new BukkitRunnable() {
            int index = 0;

            @Override
            public void run() {
                if (index >= puzzle.getSequence().size()) {
                    broadcastToPuzzlePlayers(puzzle, "&e&lYour turn! Step on the blocks in order!");
                    puzzle.setAwaitingInput(true);
                    cancel();
                    return;
                }

                int colorIndex = puzzle.getSequence().get(index);
                Location loc = positions[colorIndex];

                // Flash effect
                loc.getBlock().setType(Material.GLOWSTONE);
                playPuzzleSound(puzzle, Sound.BLOCK_NOTE_BLOCK_CHIME, 0.5f + (colorIndex * 0.25f));
                loc.getWorld().spawnParticle(Particle.END_ROD, loc.clone().add(0.5, 1, 0.5), 20, 0.3, 0.3, 0.3, 0.05);

                // Restore color
                plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                    loc.getBlock().setType(colors[colorIndex]);
                }, 15L);

                index++;
            }
        }.runTaskTimer(plugin, 40L, 25L);
    }

    // ==================== PRESSURE PLATE PUZZLE ====================
    private void startPressurePlatePuzzle(ActivePuzzle puzzle) {
        Location center = puzzle.getCenter();
        World world = center.getWorld();

        // Create 3x3 grid of pressure plates
        List<Location> plateLocations = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                Location loc = center.clone().add(x * 2, 0, z * 2);
                loc.getBlock().setType(Material.STONE_PRESSURE_PLATE);
                plateLocations.add(loc);
                puzzle.addPuzzleBlock(loc, Material.STONE_PRESSURE_PLATE);
            }
        }

        // Generate correct order (use specific pattern)
        List<Integer> correctOrder = Arrays.asList(0, 2, 8, 6, 4); // Corners then center
        puzzle.setSequence(correctOrder);

        broadcastToPuzzlePlayers(puzzle, "&6&l✦ PRESSURE PLATE PUZZLE ✦");
        broadcastToPuzzlePlayers(puzzle, "&7Step on the plates in the correct order!");
        broadcastToPuzzlePlayers(puzzle, "&7Hint: Corners first, then the center.");
        puzzle.setAwaitingInput(true);
    }

    // ==================== TORCH LIGHTING PUZZLE ====================
    private void startTorchPuzzle(ActivePuzzle puzzle) {
        Location center = puzzle.getCenter();

        // Create unlit redstone torches in a pattern
        Location[] torchPositions = {
                center.clone().add(3, 1, 0),
                center.clone().add(-3, 1, 0),
                center.clone().add(0, 1, 3),
                center.clone().add(0, 1, -3),
                center.clone().add(2, 1, 2),
                center.clone().add(-2, 1, -2)
        };

        for (Location loc : torchPositions) {
            loc.getBlock().setType(Material.REDSTONE_TORCH);
            puzzle.addPuzzleBlock(loc, Material.REDSTONE_TORCH);
        }

        // Generate lighting order
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < torchPositions.length; i++)
            order.add(i);
        Collections.shuffle(order);
        puzzle.setSequence(order.subList(0, 4)); // Need to light 4 in correct order

        broadcastToPuzzlePlayers(puzzle, "&c&l✦ TORCH PUZZLE ✦");
        broadcastToPuzzlePlayers(puzzle, "&7Light the torches in the mystical order!");
        broadcastToPuzzlePlayers(puzzle, "&7The correct torches will glow brightly.");
        puzzle.setAwaitingInput(true);
    }

    // ==================== PARKOUR CHALLENGE ====================
    private void startParkourPuzzle(ActivePuzzle puzzle) {
        Location start = puzzle.getCenter();
        World world = start.getWorld();

        // Generate parkour platforms
        Location current = start.clone();
        List<Location> platforms = new ArrayList<>();

        for (int i = 0; i < 8; i++) {
            current = current.clone().add(
                    2 + random.nextInt(2),
                    random.nextInt(2),
                    random.nextInt(3) - 1);

            // Create platform
            for (int x = 0; x < 2; x++) {
                for (int z = 0; z < 2; z++) {
                    Location platLoc = current.clone().add(x, 0, z);
                    platLoc.getBlock().setType(Material.QUARTZ_BLOCK);
                    puzzle.addPuzzleBlock(platLoc, Material.QUARTZ_BLOCK);
                }
            }
            platforms.add(current.clone());
        }

        // Final platform with goal
        Location goal = current.clone().add(3, 0, 0);
        goal.getBlock().setType(Material.GOLD_BLOCK);
        goal.clone().add(0, 1, 0).getBlock().setType(Material.BEACON);
        puzzle.setGoalLocation(goal);
        puzzle.addPuzzleBlock(goal, Material.GOLD_BLOCK);

        broadcastToPuzzlePlayers(puzzle, "&b&l✦ PARKOUR CHALLENGE ✦");
        broadcastToPuzzlePlayers(puzzle, "&7Complete the parkour to reach the beacon!");
        broadcastToPuzzlePlayers(puzzle, "&7Falling resets your progress.");
        puzzle.setAwaitingInput(true);
    }

    // ==================== FLOOR IS LAVA ====================
    private void startFloorIsLavaPuzzle(ActivePuzzle puzzle) {
        Location center = puzzle.getCenter();
        World world = center.getWorld();

        // Create checkered floor pattern
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                Location loc = center.clone().add(x, -1, z);
                boolean isLava = (x + z) % 2 == 0;

                if (isLava) {
                    loc.getBlock().setType(Material.MAGMA_BLOCK);
                    puzzle.addDangerBlock(loc);
                } else {
                    loc.getBlock().setType(Material.STONE_BRICKS);
                }
                puzzle.addPuzzleBlock(loc, loc.getBlock().getType());
            }
        }

        // Goal on other side
        Location goal = center.clone().add(0, 0, 6);
        goal.getBlock().setType(Material.EMERALD_BLOCK);
        puzzle.setGoalLocation(goal);

        broadcastToPuzzlePlayers(puzzle, "&c&l✦ THE FLOOR IS LAVA ✦");
        broadcastToPuzzlePlayers(puzzle, "&7Navigate through without touching magma blocks!");
        broadcastToPuzzlePlayers(puzzle, "&7Reach the emerald block to complete.");
        puzzle.setAwaitingInput(true);

        // Start damage checker
        startLavaDamageChecker(puzzle);
    }

    private void startLavaDamageChecker(ActivePuzzle puzzle) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (puzzle.isSolved() || !puzzle.getSession().isActive()) {
                    cancel();
                    return;
                }

                for (Player player : puzzle.getSession().getParty().getOnlineMembers()) {
                    Location below = player.getLocation().clone().add(0, -0.5, 0);
                    if (puzzle.isDangerBlock(below)) {
                        player.damage(4.0);
                        player.setFireTicks(40);
                        player.getWorld().spawnParticle(Particle.FLAME, player.getLocation(), 20, 0.5, 0.5, 0.5, 0.1);
                    }
                }
            }
        }.runTaskTimer(plugin, 10L, 10L);
    }

    // ==================== TIMED SWITCHES ====================
    private void startTimedSwitchPuzzle(ActivePuzzle puzzle) {
        Location center = puzzle.getCenter();

        // Create lever switches around the room
        Location[] switchPositions = {
                center.clone().add(4, 1, 0),
                center.clone().add(-4, 1, 0),
                center.clone().add(0, 1, 4),
                center.clone().add(0, 1, -4),
                center.clone().add(3, 1, 3),
                center.clone().add(-3, 1, -3)
        };

        for (Location loc : switchPositions) {
            loc.getBlock().setType(Material.LEVER);
            puzzle.addPuzzleBlock(loc, Material.LEVER);
        }

        puzzle.setTimeLimit(15); // 15 seconds
        puzzle.setSwitchCount(switchPositions.length);

        broadcastToPuzzlePlayers(puzzle, "&e&l✦ TIMED SWITCHES ✦");
        broadcastToPuzzlePlayers(puzzle, "&7Flip ALL " + switchPositions.length + " levers within 15 seconds!");
        broadcastToPuzzlePlayers(puzzle, "&c3... 2... 1... GO!");

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            puzzle.setAwaitingInput(true);
            puzzle.startTimer();
            startTimedSwitchCountdown(puzzle);
        }, 60L);
    }

    private void startTimedSwitchCountdown(ActivePuzzle puzzle) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (puzzle.isSolved() || !puzzle.getSession().isActive()) {
                    cancel();
                    return;
                }

                puzzle.decrementTimeLimit();

                if (puzzle.getTimeLimit() <= 5 && puzzle.getTimeLimit() > 0) {
                    broadcastToPuzzlePlayers(puzzle, "&c" + puzzle.getTimeLimit() + " seconds left!");
                }

                if (puzzle.getTimeLimit() <= 0) {
                    failPuzzle(puzzle);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    // ==================== COLOR MATCHING ====================
    private void startColorMatchingPuzzle(ActivePuzzle puzzle) {
        Location center = puzzle.getCenter();

        Material[] woolColors = {
                Material.RED_WOOL, Material.BLUE_WOOL, Material.GREEN_WOOL,
                Material.YELLOW_WOOL, Material.PURPLE_WOOL, Material.ORANGE_WOOL
        };

        // Create source colors (what to match)
        Location sourceArea = center.clone().add(-4, 0, 0);
        List<Material> targetColors = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Material color = woolColors[random.nextInt(woolColors.length)];
            targetColors.add(color);
            sourceArea.clone().add(0, 0, i).getBlock().setType(color);
        }
        puzzle.setTargetColors(targetColors);

        // Create matching slots (empty)
        Location matchArea = center.clone().add(4, 0, 0);
        for (int i = 0; i < 4; i++) {
            Location slot = matchArea.clone().add(0, 0, i);
            slot.getBlock().setType(Material.WHITE_WOOL);
            puzzle.addMatchingSlot(slot);
        }

        // Create color selector
        Location selector = center.clone().add(0, 0, -3);
        for (int i = 0; i < woolColors.length; i++) {
            Location colorLoc = selector.clone().add(i - 3, 0, 0);
            colorLoc.getBlock().setType(woolColors[i]);
            puzzle.addColorOption(colorLoc, woolColors[i]);
        }

        broadcastToPuzzlePlayers(puzzle, "&d&l✦ COLOR MATCHING ✦");
        broadcastToPuzzlePlayers(puzzle, "&7Match the pattern on the left side!");
        broadcastToPuzzlePlayers(puzzle, "&7Right-click colors to select, then the slot to place.");
        puzzle.setAwaitingInput(true);
    }

    // ==================== WAVE SURVIVAL ====================
    private void startWaveSurvivalPuzzle(ActivePuzzle puzzle) {
        int totalWaves = 3 + puzzle.getSession().getParty().getDifficulty().ordinal();
        puzzle.setTotalWaves(totalWaves);
        puzzle.setCurrentWave(0);

        broadcastToPuzzlePlayers(puzzle, "&4&l✦ WAVE SURVIVAL ✦");
        broadcastToPuzzlePlayers(puzzle, "&7Survive " + totalWaves + " waves of enemies!");
        broadcastToPuzzlePlayers(puzzle, "&eWave 1 starting in 5 seconds...");

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            spawnWave(puzzle);
        }, 100L);
    }

    private void spawnWave(ActivePuzzle puzzle) {
        if (puzzle.isSolved() || !puzzle.getSession().isActive())
            return;

        puzzle.incrementWave();
        int wave = puzzle.getCurrentWave();

        broadcastToPuzzlePlayers(puzzle, "&c&l⚔ WAVE " + wave + "/" + puzzle.getTotalWaves() + " ⚔");
        playPuzzleSound(puzzle, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f);

        Location center = puzzle.getCenter();
        int mobCount = 2 + wave * 2;

        org.bukkit.entity.EntityType[] mobTypes = {
                org.bukkit.entity.EntityType.ZOMBIE,
                org.bukkit.entity.EntityType.SKELETON,
                org.bukkit.entity.EntityType.SPIDER
        };

        for (int i = 0; i < mobCount; i++) {
            Location spawnLoc = center.clone().add(
                    random.nextInt(8) - 4,
                    1,
                    random.nextInt(8) - 4);

            org.bukkit.entity.Entity mob = center.getWorld().spawnEntity(spawnLoc,
                    mobTypes[random.nextInt(mobTypes.length)]);
            if (mob instanceof org.bukkit.entity.LivingEntity living) {
                living.setCustomName(AquaDungeons.colorize("&c&lWave " + wave + " Enemy"));
                living.setCustomNameVisible(true);
                living.addScoreboardTag("puzzle_mob_" + puzzle.getPuzzleId());
                puzzle.addWaveMob(living);
            }
        }
    }

    // ==================== PUZZLE COMPLETION ====================
    public void checkPuzzleProgress(Player player, Location location) {
        for (ActivePuzzle puzzle : activePuzzles.values()) {
            if (!puzzle.isAwaitingInput() || puzzle.isSolved())
                continue;
            if (!puzzle.getSession().getParty().getOnlineMembers().contains(player))
                continue;

            // Check based on puzzle type
            switch (puzzle.getType()) {
                case MEMORY_SEQUENCE -> checkMemoryInput(puzzle, player, location);
                case PARKOUR_CHALLENGE, FLOOR_IS_LAVA -> checkGoalReached(puzzle, player, location);
            }
        }
    }

    private void checkMemoryInput(ActivePuzzle puzzle, Player player, Location location) {
        Integer colorIndex = puzzle.getBlockColorIndex(location);
        if (colorIndex == null)
            return;

        int expectedIndex = puzzle.getSequence().get(puzzle.getCurrentInputIndex());

        if (colorIndex.equals(expectedIndex)) {
            puzzle.incrementInputIndex();
            playPuzzleSound(puzzle, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f);

            if (puzzle.getCurrentInputIndex() >= puzzle.getSequence().size()) {
                solvePuzzle(puzzle);
            }
        } else {
            failPuzzle(puzzle);
        }
    }

    private void checkGoalReached(ActivePuzzle puzzle, Player player, Location location) {
        if (puzzle.getGoalLocation() != null) {
            if (location.getBlockX() == puzzle.getGoalLocation().getBlockX() &&
                    location.getBlockY() == puzzle.getGoalLocation().getBlockY() &&
                    location.getBlockZ() == puzzle.getGoalLocation().getBlockZ()) {
                solvePuzzle(puzzle);
            }
        }
    }

    public void solvePuzzle(ActivePuzzle puzzle) {
        puzzle.setSolved(true);

        broadcastToPuzzlePlayers(puzzle, "&a&l✦ PUZZLE SOLVED! ✦");
        playPuzzleSound(puzzle, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f);

        // Victory effects
        Location center = puzzle.getCenter();
        center.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, center.clone().add(0, 2, 0), 100, 2, 2, 2, 0.1);

        // Give rewards
        for (Player player : puzzle.getSession().getParty().getOnlineMembers()) {
            plugin.getProgressionManager().addExperience(player, 50);
            plugin.getProgressionManager().addCoins(player, 25);
        }

        // Open door / clear room marker
        puzzle.getSession().incrementClearedRooms();
    }

    public void failPuzzle(ActivePuzzle puzzle) {
        broadcastToPuzzlePlayers(puzzle, "&c&l✦ PUZZLE FAILED! ✦");
        broadcastToPuzzlePlayers(puzzle, "&7The puzzle resets in 5 seconds...");
        playPuzzleSound(puzzle, Sound.ENTITY_VILLAGER_NO, 0.8f);

        // Reset puzzle after delay
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            puzzle.reset();
            createPuzzle(puzzle.getSession(), puzzle.getCenter(), puzzle.getType());
        }, 100L);
    }

    // ==================== UTILITY METHODS ====================
    private void broadcastToPuzzlePlayers(ActivePuzzle puzzle, String message) {
        for (Player player : puzzle.getSession().getParty().getOnlineMembers()) {
            player.sendMessage(AquaDungeons.colorize(message));
        }
    }

    private void playPuzzleSound(ActivePuzzle puzzle, Sound sound, float pitch) {
        for (Player player : puzzle.getSession().getParty().getOnlineMembers()) {
            player.playSound(player.getLocation(), sound, 1.0f, pitch);
        }
    }

    private String locationKey(Location loc) {
        return loc.getBlockX() + "_" + loc.getBlockY() + "_" + loc.getBlockZ();
    }

    public void cleanup(String worldName) {
        activePuzzles.entrySet().removeIf(e -> e.getKey().startsWith(worldName));
    }
}
