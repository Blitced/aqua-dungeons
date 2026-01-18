package com.ylsoo.aquadungeons.manager;

import com.ylsoo.aquadungeons.AquaDungeons;
import org.bukkit.*;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

import java.io.File;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Manages dungeon world creation and deletion using Bukkit's WorldCreator.
 * A premium Ylsoo world management component - no external dependencies
 * required.
 */
public class WorldManager {

    private final AquaDungeons plugin;

    public WorldManager(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    public void createDungeonWorld(String worldName, Consumer<World> callback) {
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            try {
                // Create world with void generator
                WorldCreator creator = new WorldCreator(worldName);
                creator.environment(World.Environment.NORMAL);
                creator.type(WorldType.FLAT);
                creator.generateStructures(false);
                creator.generator(new VoidChunkGenerator());

                World world = creator.createWorld();

                if (world != null) {
                    // Configure world settings
                    world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
                    world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
                    world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
                    world.setGameRule(GameRule.KEEP_INVENTORY, false);
                    world.setGameRule(GameRule.NATURAL_REGENERATION, true);
                    world.setGameRule(GameRule.DO_FIRE_TICK, false);
                    world.setGameRule(GameRule.MOB_GRIEFING, false);
                    world.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
                    world.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);
                    world.setGameRule(GameRule.SHOW_DEATH_MESSAGES, false);

                    world.setTime(6000); // Noon
                    world.setStorm(false);
                    world.setThundering(false);
                    world.setDifficulty(Difficulty.NORMAL);

                    // Set world border
                    WorldBorder border = world.getWorldBorder();
                    border.setCenter(0, 0);
                    border.setSize(500);

                    plugin.getLogger().info("Created dungeon world: " + worldName);
                    callback.accept(world);
                } else {
                    plugin.getLogger().warning("Failed to create dungeon world: " + worldName);
                    callback.accept(null);
                }
            } catch (Exception e) {
                plugin.getLogger().severe("Error creating dungeon world: " + e.getMessage());
                e.printStackTrace();
                callback.accept(null);
            }
        });
    }

    public void deleteDungeonWorld(String worldName) {
        World world = plugin.getServer().getWorld(worldName);

        if (world != null) {
            // Teleport any remaining players out
            World defaultWorld = plugin.getServer().getWorlds().get(0);
            Location spawn = defaultWorld.getSpawnLocation();

            for (org.bukkit.entity.Player player : world.getPlayers()) {
                player.teleport(spawn);
            }

            // Unload the world
            plugin.getServer().unloadWorld(world, false);
        }

        // Delete world folder asynchronously
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            File worldFolder = new File(plugin.getServer().getWorldContainer(), worldName);
            if (worldFolder.exists()) {
                deleteFolder(worldFolder);
                plugin.getLogger().info("Deleted dungeon world: " + worldName);
            }
        });
    }

    private void deleteFolder(File folder) {
        if (folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteFolder(file);
                }
            }
        }
        folder.delete();
    }

    public boolean isDungeonWorld(String worldName) {
        return worldName != null && worldName.startsWith("dungeon_");
    }

    /**
     * Custom chunk generator that creates completely empty/void chunks.
     * This gives us a clean slate for dungeon generation.
     */
    public static class VoidChunkGenerator extends ChunkGenerator {

        @Override
        public void generateSurface(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
            // Don't generate anything - leave it as void
        }

        @Override
        public void generateBedrock(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
            // Don't generate bedrock
        }

        @Override
        public void generateCaves(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
            // Don't generate caves
        }

        @Override
        public void generateNoise(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
            // Don't generate terrain noise
        }

        @Override
        public boolean shouldGenerateNoise() {
            return false;
        }

        @Override
        public boolean shouldGenerateSurface() {
            return false;
        }

        @Override
        public boolean shouldGenerateBedrock() {
            return false;
        }

        @Override
        public boolean shouldGenerateCaves() {
            return false;
        }

        @Override
        public boolean shouldGenerateDecorations() {
            return false;
        }

        @Override
        public boolean shouldGenerateMobs() {
            return false;
        }

        @Override
        public boolean shouldGenerateStructures() {
            return false;
        }
    }
}
