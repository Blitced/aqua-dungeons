package com.ylsoo.aquadungeons.features;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

/**
 * Manages dungeon traps that add challenge and danger.
 * A premium Ylsoo feature for immersive dungeon gameplay.
 */
public class TrapManager {

    private final AquaDungeons plugin;
    private final Map<String, Set<Location>> activeTrapLocations; // worldName -> trap locations
    private final Random random = new Random();

    public TrapManager(AquaDungeons plugin) {
        this.plugin = plugin;
        this.activeTrapLocations = new HashMap<>();
    }

    public enum TrapType {
        SPIKE_PIT, // Deals damage when stepped on
        ARROW_TRAP, // Shoots arrows at player
        POISON_GAS, // Applies poison effect
        FALLING_BLOCKS, // Blocks fall from ceiling
        FIRE_TRAP, // Sets player on fire
        TELEPORT_TRAP // Teleports player to random location
    }

    /**
     * Registers traps for a dungeon session
     */
    public void registerTraps(DungeonSession session, Map<Location, TrapType> traps) {
        activeTrapLocations.put(session.getWorld().getName(), traps.keySet());
    }

    /**
     * Checks if player triggered a trap
     */
    public void checkTrapTrigger(Player player, Location location) {
        String worldName = location.getWorld().getName();
        if (!activeTrapLocations.containsKey(worldName))
            return;
        if (!location.getWorld().getName().startsWith("dungeon_"))
            return;

        // Check nearby pressure plates
        Block block = location.getBlock();
        if (block.getType() == Material.STONE_PRESSURE_PLATE ||
                block.getType() == Material.HEAVY_WEIGHTED_PRESSURE_PLATE) {
            triggerRandomTrap(player, location);
        }
    }

    private void triggerRandomTrap(Player player, Location location) {
        TrapType trapType = TrapType.values()[random.nextInt(TrapType.values().length)];

        player.sendMessage(AquaDungeons.colorize("&c&l⚠ TRAP TRIGGERED!"));
        player.playSound(location, Sound.BLOCK_TRIPWIRE_CLICK_ON, 1.0f, 0.5f);

        switch (trapType) {
            case SPIKE_PIT -> triggerSpikePit(player, location);
            case ARROW_TRAP -> triggerArrowTrap(player, location);
            case POISON_GAS -> triggerPoisonGas(player, location);
            case FALLING_BLOCKS -> triggerFallingBlocks(player, location);
            case FIRE_TRAP -> triggerFireTrap(player, location);
            case TELEPORT_TRAP -> triggerTeleportTrap(player, location);
        }
    }

    private void triggerSpikePit(Player player, Location location) {
        player.sendMessage(AquaDungeons.colorize("&7Spikes emerge from the ground!"));
        player.damage(6.0); // 3 hearts
        player.getWorld().spawnParticle(Particle.CRIT, location, 30, 1, 0.5, 1, 0.1);
        player.playSound(location, Sound.ENTITY_PLAYER_HURT, 1.0f, 1.0f);
    }

    private void triggerArrowTrap(Player player, Location location) {
        player.sendMessage(AquaDungeons.colorize("&7Arrows fly from the walls!"));
        player.getWorld().spawnParticle(Particle.CRIT, location.add(0, 1, 0), 20, 2, 1, 2, 0.5);
        player.damage(4.0); // 2 hearts
        player.playSound(location, Sound.ENTITY_ARROW_SHOOT, 1.0f, 1.0f);
    }

    private void triggerPoisonGas(Player player, Location location) {
        player.sendMessage(AquaDungeons.colorize("&2Poison gas fills the room!"));
        player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                org.bukkit.potion.PotionEffectType.POISON, 100, 1));
        player.getWorld().spawnParticle(Particle.SMOKE, location.add(0, 1, 0), 50, 2, 1, 2, 0.1);
        player.playSound(location, Sound.BLOCK_FIRE_EXTINGUISH, 1.0f, 0.5f);
    }

    private void triggerFallingBlocks(Player player, Location location) {
        player.sendMessage(AquaDungeons.colorize("&8The ceiling is collapsing!"));
        player.playSound(location, Sound.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, 1.0f, 0.5f);

        new BukkitRunnable() {
            int count = 0;

            @Override
            public void run() {
                if (count++ >= 5) {
                    cancel();
                    return;
                }

                Location dropLoc = player.getLocation().add(
                        random.nextInt(4) - 2,
                        5,
                        random.nextInt(4) - 2);

                player.getWorld().spawnFallingBlock(dropLoc, Material.COBBLESTONE.createBlockData());
            }
        }.runTaskTimer(plugin, 0L, 5L);
    }

    private void triggerFireTrap(Player player, Location location) {
        player.sendMessage(AquaDungeons.colorize("&6Flames erupt around you!"));
        player.setFireTicks(60); // 3 seconds
        player.getWorld().spawnParticle(Particle.FLAME, location.add(0, 0.5, 0), 50, 1, 0.5, 1, 0.1);
        player.playSound(location, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.0f);
    }

    private void triggerTeleportTrap(Player player, Location location) {
        player.sendMessage(AquaDungeons.colorize("&5Magic teleports you away!"));

        // Find a random safe location nearby
        Location newLoc = location.clone().add(
                random.nextInt(20) - 10,
                0,
                random.nextInt(20) - 10);

        // Ensure ground beneath
        newLoc.setY(newLoc.getWorld().getHighestBlockYAt(newLoc) + 1);

        player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation(), 50, 0.5, 1, 0.5, 0.5);
        player.teleport(newLoc);
        player.getWorld().spawnParticle(Particle.PORTAL, newLoc, 50, 0.5, 1, 0.5, 0.5);
        player.playSound(newLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
    }

    public void cleanup(String worldName) {
        activeTrapLocations.remove(worldName);
    }
}
