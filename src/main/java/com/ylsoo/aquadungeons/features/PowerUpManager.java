package com.ylsoo.aquadungeons.features;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;

/**
 * Manages dungeon power-ups and special abilities.
 * A premium Ylsoo feature for tactical gameplay.
 */
public class PowerUpManager {

    private final AquaDungeons plugin;
    private final NamespacedKey powerUpKey;

    public PowerUpManager(AquaDungeons plugin) {
        this.plugin = plugin;
        this.powerUpKey = new NamespacedKey(plugin, "dungeon_powerup");
    }

    public enum PowerUpType {
        BERSERKER("&c⚔ Berserker", "&7Deal 2x damage for 30 seconds", Material.BLAZE_POWDER),
        IRON_SKIN("&7🛡 Iron Skin", "&7Take 50% less damage for 30 seconds", Material.IRON_INGOT),
        SWIFT_FEET("&b⚡ Swift Feet", "&7Move 50% faster for 45 seconds", Material.FEATHER),
        NIGHT_VISION("&e👁 Night Vision", "&7See in complete darkness for 60 seconds", Material.SPIDER_EYE),
        LIFE_STEAL("&d❤ Life Steal", "&7Heal on every hit for 30 seconds", Material.REDSTONE),
        TREASURE_FINDER("&6✦ Treasure Finder", "&7Increased loot drops for 60 seconds", Material.COMPASS);

        private final String displayName;
        private final String description;
        private final Material material;

        PowerUpType(String displayName, String description, Material material) {
            this.displayName = displayName;
            this.description = description;
            this.material = material;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getDescription() {
            return description;
        }

        public Material getMaterial() {
            return material;
        }
    }

    /**
     * Creates a power-up item
     */
    public ItemStack createPowerUpItem(PowerUpType type) {
        ItemStack item = new ItemStack(type.getMaterial());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize(type.getDisplayName()));
            List<String> lore = new ArrayList<>();
            lore.add(AquaDungeons.colorize(type.getDescription()));
            lore.add("");
            lore.add(AquaDungeons.colorize("&eRight-click to activate!"));
            meta.setLore(lore);
            meta.getPersistentDataContainer().set(powerUpKey, PersistentDataType.STRING, type.name());
            item.setItemMeta(meta);
        }
        return item;
    }

    /**
     * Activates a power-up for the player
     */
    public boolean activatePowerUp(Player player, ItemStack item) {
        if (item == null || item.getItemMeta() == null)
            return false;

        String powerUpName = item.getItemMeta().getPersistentDataContainer()
                .get(powerUpKey, PersistentDataType.STRING);

        if (powerUpName == null)
            return false;

        PowerUpType type;
        try {
            type = PowerUpType.valueOf(powerUpName);
        } catch (IllegalArgumentException e) {
            return false;
        }

        // Apply power-up effect
        applyPowerUp(player, type);

        // Remove one item from stack
        item.setAmount(item.getAmount() - 1);

        return true;
    }

    private void applyPowerUp(Player player, PowerUpType type) {
        player.sendMessage(AquaDungeons.colorize("&a&l✓ Power-Up Activated: " + type.getDisplayName()));
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
        player.getWorld().spawnParticle(Particle.ENCHANT, player.getLocation().add(0, 1, 0), 50, 1, 1, 1, 0.5);

        switch (type) {
            case BERSERKER -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 600, 1)); // 30 sec
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 600, 0));
            }
            case IRON_SKIN -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 600, 1)); // 30 sec
                player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 600, 0));
            }
            case SWIFT_FEET -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 900, 1)); // 45 sec
                player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 900, 1));
            }
            case NIGHT_VISION -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 1200, 0)); // 60 sec
            }
            case LIFE_STEAL -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 600, 0)); // 30 sec
                player.addScoreboardTag("dungeon_lifesteal");
                // Remove tag after duration
                plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                    player.removeScoreboardTag("dungeon_lifesteal");
                }, 600L);
            }
            case TREASURE_FINDER -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.LUCK, 1200, 2)); // 60 sec
                player.addScoreboardTag("dungeon_treasure_finder");
                plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                    player.removeScoreboardTag("dungeon_treasure_finder");
                }, 1200L);
            }
        }
    }

    /**
     * Check if item is a power-up
     */
    public boolean isPowerUp(ItemStack item) {
        if (item == null || item.getItemMeta() == null)
            return false;
        return item.getItemMeta().getPersistentDataContainer().has(powerUpKey, PersistentDataType.STRING);
    }

    /**
     * Gets a random power-up item
     */
    public ItemStack getRandomPowerUp() {
        PowerUpType[] types = PowerUpType.values();
        return createPowerUpItem(types[new Random().nextInt(types.length)]);
    }
}
