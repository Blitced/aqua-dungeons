package com.ylsoo.aquadungeons.gui;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.progression.ProgressionManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.*;

/**
 * Premium profile and progression GUI.
 * A sophisticated Ylsoo stats display.
 */
public class ProfileGUI {

    private final AquaDungeons plugin;

    public ProfileGUI(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, AquaDungeons.colorize("&6&l✦ YOUR PROFILE ✦"));
        ProgressionManager pm = plugin.getProgressionManager();

        // Glass pane border
        ItemStack border = createItem(Material.ORANGE_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 9; i++)
            gui.setItem(i, border);
        for (int i = 45; i < 54; i++)
            gui.setItem(i, border);
        for (int i = 9; i < 45; i += 9)
            gui.setItem(i, border);
        for (int i = 17; i < 45; i += 9)
            gui.setItem(i, border);

        // Player head with overview
        gui.setItem(13, createPlayerHead(player, pm));

        // Level progress bar
        gui.setItem(22, createLevelProgressItem(player, pm));

        // Stats
        gui.setItem(28, createStatsItem(player, pm, "completions", "&a&l✓ Dungeons Completed", Material.EMERALD));
        gui.setItem(29, createStatsItem(player, pm, "victories", "&6&l⚔ Victories", Material.GOLDEN_SWORD));
        gui.setItem(30, createStatsItem(player, pm, "total_kills", "&c&l☠ Total Kills", Material.DIAMOND_SWORD));

        // Coins display
        gui.setItem(32, createCoinsItem(player, pm));

        // Achievements button
        gui.setItem(33, createItem(Material.GOLD_BLOCK, "&e&l✦ Achievements",
                "&7View your unlocked achievements",
                "",
                "&7Unlocked: &a" + pm.getUnlockedAchievements(player).size() + "&7/&f"
                        + ProgressionManager.Achievement.values().length,
                "",
                "&eClick to view!"));

        // Leaderboard button
        gui.setItem(34, createItem(Material.DIAMOND_BLOCK, "&b&l⏶ Leaderboards",
                "&7See top dungeon players",
                "",
                "&eClick to view!"));

        // Close button
        gui.setItem(49, createItem(Material.BARRIER, "&c&lClose"));

        player.openInventory(gui);
        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.2f);
    }

    private ItemStack createPlayerHead(Player player, ProgressionManager pm) {
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(player);
            meta.setDisplayName(AquaDungeons.colorize("&6&l" + player.getName()));

            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add(AquaDungeons.colorize("&7━━━━━━━━━━━━━━━━━━━━━"));
            lore.add(AquaDungeons.colorize("&e✦ Level: &f" + pm.getLevel(player)));
            lore.add(AquaDungeons.colorize("&e✦ Title: " + pm.getLevelTitle(pm.getLevel(player))));
            lore.add(AquaDungeons.colorize("&e✦ Total XP: &f" + pm.getExperience(player)));
            lore.add(AquaDungeons.colorize("&7━━━━━━━━━━━━━━━━━━━━━"));
            lore.add("");
            lore.add(AquaDungeons.colorize("&7A premium Ylsoo adventurer"));

            meta.setLore(lore);
            skull.setItemMeta(meta);
        }
        return skull;
    }

    private ItemStack createLevelProgressItem(Player player, ProgressionManager pm) {
        int level = pm.getLevel(player);
        double progress = pm.getProgressToNextLevel(player);
        int bars = (int) (progress * 20);

        ItemStack item = new ItemStack(Material.EXPERIENCE_BOTTLE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize("&a&lLevel Progress"));

            List<String> lore = new ArrayList<>();
            lore.add("");

            StringBuilder progressBar = new StringBuilder("&a");
            for (int i = 0; i < 20; i++) {
                if (i == bars)
                    progressBar.append("&7");
                progressBar.append("▌");
            }
            lore.add(AquaDungeons.colorize(progressBar.toString()));
            lore.add("");

            if (level < 20) {
                int currentXP = pm.getExperience(player);
                int nextXP = pm.getXPForLevel(level + 1);
                lore.add(AquaDungeons.colorize("&7XP: &f" + currentXP + " &7/ &f" + nextXP));
                lore.add(AquaDungeons.colorize("&7Next Level: &f" + (nextXP - currentXP) + " XP needed"));
            } else {
                lore.add(AquaDungeons.colorize("&d&l✧ MAX LEVEL REACHED! ✧"));
            }

            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createStatsItem(Player player, ProgressionManager pm, String stat, String name,
            Material material) {
        int value = pm.getStat(player, stat);

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize(name));

            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add(AquaDungeons.colorize("&7Total: &f" + value));

            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createCoinsItem(Player player, ProgressionManager pm) {
        int coins = pm.getCoins(player);

        ItemStack item = new ItemStack(Material.GOLD_INGOT);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize("&6&l✦ Dungeon Coins"));

            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add(AquaDungeons.colorize("&7Balance: &6" + coins + " &eCoins"));
            lore.add("");
            lore.add(AquaDungeons.colorize("&7Earn coins by:"));
            lore.add(AquaDungeons.colorize("&8• &7Completing dungeons"));
            lore.add(AquaDungeons.colorize("&8• &7Killing mobs"));
            lore.add(AquaDungeons.colorize("&8• &7Solving puzzles"));
            lore.add(AquaDungeons.colorize("&8• &7Unlocking achievements"));

            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public void openAchievements(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, AquaDungeons.colorize("&e&l✦ ACHIEVEMENTS ✦"));
        ProgressionManager pm = plugin.getProgressionManager();
        Set<ProgressionManager.Achievement> unlocked = pm.getUnlockedAchievements(player);

        // Border
        ItemStack border = createItem(Material.YELLOW_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 9; i++)
            gui.setItem(i, border);
        for (int i = 45; i < 54; i++)
            gui.setItem(i, border);

        // Achievements
        ProgressionManager.Achievement[] achievements = ProgressionManager.Achievement.values();
        int slot = 10;
        for (ProgressionManager.Achievement achievement : achievements) {
            if (slot == 17 || slot == 26 || slot == 35)
                slot += 2;
            if (slot >= 44)
                break;

            boolean isUnlocked = unlocked.contains(achievement);
            gui.setItem(slot, createAchievementItem(achievement, isUnlocked));
            slot++;
        }

        // Back button
        gui.setItem(49, createItem(Material.ARROW, "&7&lBack to Profile"));

        player.openInventory(gui);
    }

    private ItemStack createAchievementItem(ProgressionManager.Achievement achievement, boolean unlocked) {
        Material material = unlocked ? achievement.getIcon() : Material.GRAY_DYE;

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String name = unlocked ? achievement.getDisplayName()
                    : "&8" + achievement.getDisplayName().replaceAll("§.", "");
            meta.setDisplayName(AquaDungeons.colorize(name));

            List<String> lore = new ArrayList<>();
            lore.add(AquaDungeons.colorize(unlocked ? achievement.getDescription()
                    : "&8" + achievement.getDescription().replaceAll("§.", "")));
            lore.add("");

            if (unlocked) {
                lore.add(AquaDungeons.colorize("&a✓ UNLOCKED"));
                lore.add(AquaDungeons.colorize("&6+" + achievement.getCoinReward() + " Coins claimed"));
            } else {
                lore.add(AquaDungeons.colorize("&c✗ LOCKED"));
                lore.add(AquaDungeons.colorize("&7Reward: &6" + achievement.getCoinReward() + " Coins"));
            }

            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public void openLeaderboard(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, AquaDungeons.colorize("&b&l✦ LEADERBOARDS ✦"));
        ProgressionManager pm = plugin.getProgressionManager();

        // Border
        ItemStack border = createItem(Material.LIGHT_BLUE_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 9; i++)
            gui.setItem(i, border);
        for (int i = 45; i < 54; i++)
            gui.setItem(i, border);

        // Completions leaderboard
        gui.setItem(11, createLeaderboardCategory("&a&lMost Completions", "completions", pm, Material.EMERALD));
        gui.setItem(13, createLeaderboardCategory("&6&lMost Victories", "victories", pm, Material.GOLDEN_SWORD));
        gui.setItem(15, createLeaderboardCategory("&c&lMost Kills", "total_kills", pm, Material.DIAMOND_SWORD));

        // Top 5 for each
        Map<String, Integer> completions = pm.getTopPlayers("completions", 5);
        Map<String, Integer> victories = pm.getTopPlayers("victories", 5);
        Map<String, Integer> kills = pm.getTopPlayers("total_kills", 5);

        displayLeaderboard(gui, completions, 20, "&a");
        displayLeaderboard(gui, victories, 22, "&6");
        displayLeaderboard(gui, kills, 24, "&c");

        // Back button
        gui.setItem(49, createItem(Material.ARROW, "&7&lBack to Profile"));

        player.openInventory(gui);
    }

    private ItemStack createLeaderboardCategory(String name, String stat, ProgressionManager pm, Material material) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize(name));
            item.setItemMeta(meta);
        }
        return item;
    }

    private void displayLeaderboard(Inventory gui, Map<String, Integer> data, int startSlot, String color) {
        int rank = 1;
        int slot = startSlot;
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            String medal = switch (rank) {
                case 1 -> "&6&l🥇";
                case 2 -> "&7&l🥈";
                case 3 -> "&6🥉";
                default -> "&7#" + rank;
            };

            gui.setItem(slot, createItem(Material.PLAYER_HEAD,
                    color + entry.getKey(),
                    medal + " &f" + entry.getValue()));

            slot += 9;
            rank++;
            if (rank > 5)
                break;
        }
    }

    public void handleClick(InventoryClickEvent event, Player player, String title) {
        event.setCancelled(true);

        int slot = event.getSlot();

        if (title.contains("PROFILE")) {
            if (slot == 49)
                player.closeInventory();
            else if (slot == 33)
                openAchievements(player);
            else if (slot == 34)
                openLeaderboard(player);
        } else if (title.contains("ACHIEVEMENTS") || title.contains("LEADERBOARDS")) {
            if (slot == 49)
                open(player);
        }

        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0f, 1.0f);
    }

    private ItemStack createItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize(name));
            if (lore.length > 0) {
                List<String> loreList = new ArrayList<>();
                for (String line : lore) {
                    loreList.add(AquaDungeons.colorize(line));
                }
                meta.setLore(loreList);
            }
            item.setItemMeta(meta);
        }
        return item;
    }
}
