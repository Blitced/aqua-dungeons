package com.ylsoo.aquadungeons.features;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

/**
 * Manages secret rooms and hidden treasures in dungeons.
 * A premium Ylsoo feature for exploration rewards.
 */
public class SecretRoomManager {

    private final AquaDungeons plugin;
    private final Map<String, Set<Location>> secretRooms; // worldName -> secret locations
    private final Random random = new Random();

    public SecretRoomManager(AquaDungeons plugin) {
        this.plugin = plugin;
        this.secretRooms = new HashMap<>();
    }

    /**
     * Registers secret room locations for a dungeon session
     */
    public void registerSecretRooms(DungeonSession session, List<Location> locations) {
        secretRooms.put(session.getWorld().getName(), new HashSet<>(locations));
    }

    /**
     * Checks if player has found a secret room
     */
    public boolean checkForSecretRoom(Player player, Location location) {
        String worldName = location.getWorld().getName();
        if (!secretRooms.containsKey(worldName))
            return false;

        for (Location secretLoc : secretRooms.get(worldName)) {
            if (location.distance(secretLoc) < 3) {
                revealSecretRoom(player, secretLoc);
                secretRooms.get(worldName).remove(secretLoc);
                return true;
            }
        }
        return false;
    }

    private void revealSecretRoom(Player player, Location location) {
        // Notify the player
        player.sendMessage(AquaDungeons.colorize("&6&l★ SECRET ROOM FOUND! ★"));
        player.sendMessage(AquaDungeons.colorize("&eYou discovered a hidden chamber!"));
        player.playSound(location, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);

        // Spawn particles
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, location.add(0, 1, 0), 100, 2, 2, 2, 0.1);

        // Give special rewards
        giveSecretRewards(player);
    }

    private void giveSecretRewards(Player player) {
        List<ItemStack> rewards = new ArrayList<>();

        // Guaranteed rewards
        rewards.add(new ItemStack(Material.DIAMOND, 2 + random.nextInt(4)));
        rewards.add(new ItemStack(Material.GOLDEN_APPLE, 1 + random.nextInt(2)));
        rewards.add(new ItemStack(Material.EXPERIENCE_BOTTLE, 5 + random.nextInt(10)));

        // Rare chance for special items
        if (random.nextInt(100) < 10) {
            rewards.add(new ItemStack(Material.ENCHANTED_GOLDEN_APPLE));
            player.sendMessage(AquaDungeons.colorize("&d&lRARE FIND! &dYou found an Enchanted Golden Apple!"));
        }

        if (random.nextInt(100) < 5) {
            rewards.add(new ItemStack(Material.TOTEM_OF_UNDYING));
            player.sendMessage(AquaDungeons.colorize("&6&lLEGENDARY FIND! &6You found a Totem of Undying!"));
        }

        for (ItemStack reward : rewards) {
            player.getInventory().addItem(reward);
        }
    }

    public void cleanup(String worldName) {
        secretRooms.remove(worldName);
    }
}
