package com.ylsoo.aquadungeons.gui;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.dungeon.Difficulty;
import com.ylsoo.aquadungeons.manager.PartyManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

/**
 * Difficulty selection GUI.
 * A premium Ylsoo interface.
 */
public class DifficultyGUI {

    private final AquaDungeons plugin;

    public DifficultyGUI(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    // Standard constructor for use from MainMenuGUI
    public DifficultyGUI(AquaDungeons plugin, Player player) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, AquaDungeons.colorize("&c&l⚔ SELECT DIFFICULTY ⚔"));

        // Border
        ItemStack border = createItem(Material.RED_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 9; i++)
            gui.setItem(i, border);
        for (int i = 18; i < 27; i++)
            gui.setItem(i, border);
        gui.setItem(9, border);
        gui.setItem(17, border);

        // Easy
        gui.setItem(11, createDifficultyItem(Difficulty.EASY,
                Material.LIME_WOOL,
                "&a&lEASY",
                "&7A relaxed dungeon experience",
                "",
                "&7• &fMob Health: &a-25%",
                "&7• &fMob Damage: &a-25%",
                "&7• &fLoot: &c-20%",
                "",
                "&eClick to select!"));

        // Normal
        gui.setItem(12, createDifficultyItem(Difficulty.NORMAL,
                Material.YELLOW_WOOL,
                "&e&lNORMAL",
                "&7The standard experience",
                "",
                "&7• &fMob Health: &fNormal",
                "&7• &fMob Damage: &fNormal",
                "&7• &fLoot: &fNormal",
                "",
                "&eClick to select!"));

        // Hard
        gui.setItem(13, createDifficultyItem(Difficulty.HARD,
                Material.ORANGE_WOOL,
                "&6&lHARD",
                "&7A challenging adventure",
                "",
                "&7• &fMob Health: &c+50%",
                "&7• &fMob Damage: &c+50%",
                "&7• &fLoot: &a+50%",
                "",
                "&eClick to select!"));

        // Extreme
        gui.setItem(14, createDifficultyItem(Difficulty.EXTREME,
                Material.RED_WOOL,
                "&c&lEXTREME",
                "&7For veteran dungeon explorers",
                "",
                "&7• &fMob Health: &c+100%",
                "&7• &fMob Damage: &c+100%",
                "&7• &fLoot: &a+100%",
                "",
                "&eClick to select!"));

        // Nightmare
        gui.setItem(15, createDifficultyItem(Difficulty.NIGHTMARE,
                Material.PURPLE_WOOL,
                "&5&lNIGHTMARE",
                "&7&oOnly the bravest survive...",
                "",
                "&7• &fMob Health: &4+200%",
                "&7• &fMob Damage: &4+150%",
                "&7• &fLoot: &a+200%",
                "",
                "&5⚠ Extreme challenge!",
                "",
                "&eClick to select!"));

        player.openInventory(gui);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
    }

    public void handleClick(InventoryClickEvent event, Player player) {
        event.setCancelled(true);

        int slot = event.getSlot();
        PartyManager.DungeonParty party = plugin.getPartyManager().getParty(player);

        if (party == null || !party.getHost().equals(player)) {
            player.sendMessage(AquaDungeons.colorize("&cOnly the party host can change difficulty!"));
            return;
        }

        Difficulty selected = switch (slot) {
            case 11 -> Difficulty.EASY;
            case 12 -> Difficulty.NORMAL;
            case 13 -> Difficulty.HARD;
            case 14 -> Difficulty.EXTREME;
            case 15 -> Difficulty.NIGHTMARE;
            default -> null;
        };

        if (selected != null) {
            party.setDifficulty(selected);
            player.closeInventory();
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);

            for (Player member : party.getOnlineMembers()) {
                member.sendMessage(AquaDungeons.colorize("&7Difficulty set to " + selected.getColoredName()));
            }
        }
    }

    private ItemStack createDifficultyItem(Difficulty diff, Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize(name));
            List<String> loreList = new ArrayList<>();
            for (String line : lore) {
                loreList.add(AquaDungeons.colorize(line));
            }
            meta.setLore(loreList);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize(name));
            item.setItemMeta(meta);
        }
        return item;
    }
}
