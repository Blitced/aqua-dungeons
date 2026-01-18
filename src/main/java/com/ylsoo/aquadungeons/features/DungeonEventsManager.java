package com.ylsoo.aquadungeons.features;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

/**
 * Manages special dungeon events that occur randomly during gameplay.
 * A premium Ylsoo feature for enhanced dungeon experiences.
 */
public class DungeonEventsManager {

    private final AquaDungeons plugin;
    private final Random random = new Random();

    public DungeonEventsManager(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    /**
     * Starts random event scheduler for the session
     */
    public void startEventScheduler(DungeonSession session) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!session.isActive()) {
                    cancel();
                    return;
                }

                // Random chance for event
                if (random.nextInt(100) < 25) { // 25% chance every 30 seconds
                    triggerRandomEvent(session);
                }
            }
        }.runTaskTimer(plugin, 600L, 600L); // Every 30 seconds
    }

    private void triggerRandomEvent(DungeonSession session) {
        int eventType = random.nextInt(6);

        switch (eventType) {
            case 0 -> treasureRain(session);
            case 1 -> darknessFalls(session);
            case 2 -> mobSurge(session);
            case 3 -> healingAura(session);
            case 4 -> speedBoost(session);
            case 5 -> mysteryChest(session);
        }
    }

    /**
     * Random items fall from the sky!
     */
    private void treasureRain(DungeonSession session) {
        for (Player member : session.getParty().getOnlineMembers()) {
            member.sendMessage(AquaDungeons.colorize("&6&l✦ TREASURE RAIN! &eItems are falling from the sky!"));
            member.playSound(member.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
        }

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ >= 10 || !session.isActive()) {
                    cancel();
                    return;
                }

                for (Player member : session.getParty().getOnlineMembers()) {
                    Location dropLoc = member.getLocation().add(
                            random.nextInt(10) - 5,
                            15,
                            random.nextInt(10) - 5);

                    ItemStack item = getRandomTreasure();
                    member.getWorld().dropItemNaturally(dropLoc, item);
                    member.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, dropLoc, 10, 0.5, 0.5, 0.5, 0.1);
                }
            }
        }.runTaskTimer(plugin, 0L, 10L);
    }

    private ItemStack getRandomTreasure() {
        Material[] treasures = {
                Material.GOLDEN_APPLE, Material.ENDER_PEARL, Material.DIAMOND,
                Material.EMERALD, Material.IRON_INGOT, Material.GOLD_INGOT,
                Material.ARROW, Material.COOKED_BEEF, Material.BREAD
        };
        return new ItemStack(treasures[random.nextInt(treasures.length)], 1 + random.nextInt(3));
    }

    /**
     * Darkness engulfs the dungeon temporarily
     */
    private void darknessFalls(DungeonSession session) {
        for (Player member : session.getParty().getOnlineMembers()) {
            member.sendMessage(AquaDungeons.colorize("&8&l⚫ DARKNESS FALLS! &7The dungeon grows dark..."));
            member.playSound(member.getLocation(), Sound.AMBIENT_CAVE, 1.0f, 0.5f);
            member.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 200, 0));
        }
    }

    /**
     * A wave of extra mobs spawns!
     */
    private void mobSurge(DungeonSession session) {
        for (Player member : session.getParty().getOnlineMembers()) {
            member.sendMessage(AquaDungeons.colorize("&c&l⚠ MOB SURGE! &eA wave of enemies is approaching!"));
            member.playSound(member.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.5f, 1.0f);
        }

        // Spawn extra mobs near players
        for (Player member : session.getParty().getOnlineMembers()) {
            for (int i = 0; i < 3; i++) {
                Location spawnLoc = member.getLocation().add(
                        random.nextInt(10) - 5,
                        0,
                        random.nextInt(10) - 5);
                session.getWorld().spawnEntity(spawnLoc, org.bukkit.entity.EntityType.ZOMBIE);
            }
        }
    }

    /**
     * All players receive healing
     */
    private void healingAura(DungeonSession session) {
        for (Player member : session.getParty().getOnlineMembers()) {
            member.sendMessage(AquaDungeons.colorize("&a&l❤ HEALING AURA! &aA warm light restores your health!"));
            member.playSound(member.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 2.0f);
            member.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 100, 2));
            member.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, 60, 1));
            member.getWorld().spawnParticle(Particle.HEART, member.getLocation().add(0, 2, 0), 20, 1, 1, 1, 0.1);
        }
    }

    /**
     * All players get speed boost
     */
    private void speedBoost(DungeonSession session) {
        for (Player member : session.getParty().getOnlineMembers()) {
            member.sendMessage(AquaDungeons.colorize("&b&l⚡ SPEED BOOST! &bYou feel a surge of energy!"));
            member.playSound(member.getLocation(), Sound.ENTITY_BREEZE_LAND, 1.0f, 1.5f);
            member.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 200, 1));
            member.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 200, 1));
        }
    }

    /**
     * A mystery chest appears with special loot
     */
    private void mysteryChest(DungeonSession session) {
        for (Player member : session.getParty().getOnlineMembers()) {
            member.sendMessage(AquaDungeons.colorize("&d&l✧ MYSTERY CHEST! &dA magical chest has appeared nearby!"));
            member.playSound(member.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0f, 1.0f);

            // Give player a special mystery item
            ItemStack mysteryItem = createMysteryItem();
            member.getInventory().addItem(mysteryItem);
        }
    }

    private ItemStack createMysteryItem() {
        Material[] specialItems = {
                Material.ENCHANTED_GOLDEN_APPLE, Material.TOTEM_OF_UNDYING,
                Material.ELYTRA, Material.TRIDENT, Material.NETHERITE_SWORD
        };

        ItemStack item = new ItemStack(specialItems[random.nextInt(specialItems.length)]);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize("&d&l✧ Mystery Reward ✧"));
            List<String> lore = new ArrayList<>();
            lore.add(AquaDungeons.colorize("&7A gift from the dungeon gods"));
            lore.add(AquaDungeons.colorize("&7Obtained during a Mystery Chest event"));
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }
}
