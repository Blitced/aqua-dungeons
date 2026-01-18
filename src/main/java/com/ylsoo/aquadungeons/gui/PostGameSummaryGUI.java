package com.ylsoo.aquadungeons.gui;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.*;

/**
 * Premium post-game summary screen showing dungeon statistics.
 * A sophisticated Ylsoo results display.
 */
public class PostGameSummaryGUI {

    private final AquaDungeons plugin;

    public PostGameSummaryGUI(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    public void show(Player player, DungeonSession session, boolean victory) {
        String title = victory ? AquaDungeons.colorize("&6&l✦ VICTORY! ✦") : AquaDungeons.colorize("&c&l✦ DEFEAT ✦");

        Inventory gui = Bukkit.createInventory(null, 54, title);

        // Border based on result
        Material borderMaterial = victory ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE;
        ItemStack border = createItem(borderMaterial, " ");
        for (int i = 0; i < 9; i++)
            gui.setItem(i, border);
        for (int i = 45; i < 54; i++)
            gui.setItem(i, border);
        for (int i = 9; i < 45; i += 9)
            gui.setItem(i, border);
        for (int i = 17; i < 45; i += 9)
            gui.setItem(i, border);

        // Result trophy
        Material trophyMaterial = victory ? Material.GOLDEN_APPLE : Material.BARRIER;
        String trophyName = victory ? "&6&l✦ DUNGEON CONQUERED! ✦" : "&c&l✦ DUNGEON FAILED ✦";
        gui.setItem(4, createItem(trophyMaterial, trophyName,
                victory ? "&aYour party has claimed the treasure!" : "&7Better luck next time..."));

        // Time taken
        int elapsedSeconds = session.getTimeRemaining();
        String timeFormatted = formatTime(elapsedSeconds);
        gui.setItem(20, createItem(Material.CLOCK, "&e&l⏱ Time Elapsed",
                "",
                "&7Duration: &f" + timeFormatted,
                "",
                elapsedSeconds < 300 ? "&a⚡ Speed bonus!" : "&7Try to beat 5 minutes!"));

        // Total kills
        int totalKills = session.getTotalKills();
        gui.setItem(21, createItem(Material.DIAMOND_SWORD, "&c&l☠ Party Kills",
                "",
                "&7Total Kills: &f" + totalKills,
                "",
                "&7Mobs vanquished by your party"));

        // Rooms cleared
        int roomsCleared = session.getClearedRooms();
        int totalRooms = session.getRooms() != null ? session.getRooms().size() : 0;
        gui.setItem(22, createItem(Material.MAP, "&9&l✓ Rooms Cleared",
                "",
                "&7Cleared: &f" + roomsCleared + "&7/&f" + totalRooms,
                "",
                roomsCleared == totalRooms ? "&a✓ All rooms cleared!" : "&7Some rooms remain unexplored"));

        // Deaths
        int totalDeaths = session.getTotalDeaths();
        Material deathIcon = totalDeaths == 0 ? Material.TOTEM_OF_UNDYING : Material.SKELETON_SKULL;
        String deathTitle = totalDeaths == 0 ? "&a&l✓ Deathless Run!" : "&c&l💀 Deaths";
        gui.setItem(23, createItem(deathIcon, deathTitle,
                "",
                "&7Total Deaths: &f" + totalDeaths,
                "",
                totalDeaths == 0 ? "&d✧ Perfect run!" : "&7Keep improving!"));

        // Difficulty
        String difficulty = session.getParty().getDifficulty().name();
        Material diffMaterial = switch (difficulty.toLowerCase()) {
            case "easy" -> Material.LIME_WOOL;
            case "normal" -> Material.YELLOW_WOOL;
            case "hard" -> Material.ORANGE_WOOL;
            case "nightmare" -> Material.RED_WOOL;
            default -> Material.WHITE_WOOL;
        };
        gui.setItem(24, createItem(diffMaterial, "&6&l⚔ Difficulty",
                "",
                "&7Mode: &f" + difficulty,
                "",
                "&7Higher difficulty = better rewards"));

        // Individual player stats (show party members)
        int playerSlot = 29;
        for (Player member : session.getParty().getOnlineMembers()) {
            if (playerSlot > 33)
                break;
            gui.setItem(playerSlot, createPlayerStatsItem(member, session));
            playerSlot++;
        }

        // Rewards section
        gui.setItem(38, createItem(Material.EXPERIENCE_BOTTLE, "&a&l+ XP Earned",
                "",
                "&7Base XP: &f" + (victory ? "200" : "50"),
                "&7Kill Bonus: &f+" + (session.getKills(player) * 10),
                "&7Room Bonus: &f+" + (roomsCleared * 25),
                "",
                "&aTotal: &f" + calculateTotalXP(player, session, victory) + " XP"));

        gui.setItem(39, createItem(Material.GOLD_INGOT, "&6&l+ Coins Earned",
                "",
                "&7Base Coins: &f" + (victory ? "100" : "25"),
                "&7Kill Bonus: &f+" + (session.getKills(player) * 5),
                "&7Room Bonus: &f+" + (roomsCleared * 15),
                "",
                "&6Total: &f" + calculateTotalCoins(player, session, victory) + " Coins"));

        // Achievements unlocked (if any)
        gui.setItem(41, createItem(Material.GOLD_BLOCK, "&e&l✦ Achievements",
                "",
                "&7Check your profile for",
                "&7any new unlocks!",
                "",
                "&eRun &f/dungeon profile"));

        // Close button
        gui.setItem(49, createItem(Material.DARK_OAK_DOOR, "&7&lReturn to Lobby",
                "&7Click to close this menu"));

        // Open with fanfare
        player.openInventory(gui);
        if (victory) {
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        } else {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 0.8f);
        }
    }

    private ItemStack createPlayerStatsItem(Player member, DungeonSession session) {
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(member);
            meta.setDisplayName(AquaDungeons.colorize("&6" + member.getName()));

            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add(AquaDungeons.colorize("&7━━━━━━━━━━━━━━━"));
            lore.add(AquaDungeons.colorize("&c☠ Kills: &f" + session.getKills(member)));
            lore.add(AquaDungeons.colorize("&c💀 Deaths: &f" + (session.isDead(member) ? "1" : "0")));
            lore.add(AquaDungeons.colorize("&7━━━━━━━━━━━━━━━"));

            // MVP check
            int highestKills = 0;
            Player mvp = null;
            for (Player p : session.getParty().getOnlineMembers()) {
                if (session.getKills(p) > highestKills) {
                    highestKills = session.getKills(p);
                    mvp = p;
                }
            }

            if (member.equals(mvp) && highestKills > 0) {
                lore.add("");
                lore.add(AquaDungeons.colorize("&6&l⭐ MVP ⭐"));
            }

            meta.setLore(lore);
            skull.setItemMeta(meta);
        }
        return skull;
    }

    private int calculateTotalXP(Player player, DungeonSession session, boolean victory) {
        int baseXP = victory ? 200 : 50;
        int killBonus = session.getKills(player) * 10;
        int roomBonus = session.getClearedRooms() * 25;
        return baseXP + killBonus + roomBonus;
    }

    private int calculateTotalCoins(Player player, DungeonSession session, boolean victory) {
        int baseCoins = victory ? 100 : 25;
        int killBonus = session.getKills(player) * 5;
        int roomBonus = session.getClearedRooms() * 15;
        return baseCoins + killBonus + roomBonus;
    }

    private String formatTime(int seconds) {
        int mins = seconds / 60;
        int secs = seconds % 60;
        return String.format("%d:%02d", mins, secs);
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
