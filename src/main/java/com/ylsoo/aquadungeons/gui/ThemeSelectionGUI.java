package com.ylsoo.aquadungeons.gui;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.progression.ProgressionManager;
import com.ylsoo.aquadungeons.theme.DungeonTheme;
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
 * Premium theme selection GUI with visual polish.
 * A sophisticated Ylsoo GUI component.
 */
public class ThemeSelectionGUI {

    private final AquaDungeons plugin;

    public ThemeSelectionGUI(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, AquaDungeons.colorize("&6&l✦ SELECT DUNGEON THEME ✦"));

        // Glass pane border
        ItemStack border = createItem(Material.BLACK_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 9; i++)
            gui.setItem(i, border);
        for (int i = 45; i < 54; i++)
            gui.setItem(i, border);
        for (int i = 9; i < 45; i += 9)
            gui.setItem(i, border);
        for (int i = 17; i < 45; i += 9)
            gui.setItem(i, border);

        // Theme slots
        int[] themeSlots = { 20, 21, 22, 23, 24, 29, 30, 31, 32, 33 };
        List<DungeonTheme> themes = DungeonTheme.getAllThemes();

        for (int i = 0; i < themes.size() && i < themeSlots.length; i++) {
            DungeonTheme theme = themes.get(i);
            gui.setItem(themeSlots[i], createThemeItem(theme, player));
        }

        // Random theme option
        gui.setItem(40, createItem(Material.ENDER_EYE, "&d&l✧ RANDOM THEME ✧",
                "&7Let fate decide your adventure!",
                "",
                "&eClick to select random theme"));

        // Close button
        gui.setItem(49, createItem(Material.BARRIER, "&c&lClose",
                "&7Return to party menu"));

        player.openInventory(gui);
        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.0f);
    }

    private ItemStack createThemeItem(DungeonTheme theme, Player player) {
        ItemStack item = new ItemStack(theme.getIcon());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize(theme.getDisplayName()));

            List<String> lore = new ArrayList<>();
            lore.add(AquaDungeons.colorize(theme.getDescription()));
            lore.add("");
            lore.add(AquaDungeons.colorize("&7━━━━━━━━━━━━━━━━━━━━━"));
            lore.add(AquaDungeons.colorize("&6✦ Loot Multiplier: &f" + theme.getLootMultiplier() + "x"));
            lore.add(AquaDungeons.colorize("&c⚔ Boss: &f" + formatMobName(theme.getBossType().name())));
            lore.add(AquaDungeons.colorize("&7━━━━━━━━━━━━━━━━━━━━━"));
            lore.add("");
            lore.add(AquaDungeons.colorize("&eClick to select this theme!"));

            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public void handleClick(InventoryClickEvent event, Player player) {
        event.setCancelled(true);

        int slot = event.getSlot();
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR)
            return;

        // Close button
        if (slot == 49) {
            player.closeInventory();
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0f, 1.0f);
            return;
        }

        // Random theme
        if (slot == 40) {
            List<DungeonTheme> themes = DungeonTheme.getAllThemes();
            DungeonTheme random = themes.get(new Random().nextInt(themes.size()));
            selectTheme(player, random);
            return;
        }

        // Theme selection
        int[] themeSlots = { 20, 21, 22, 23, 24, 29, 30, 31, 32, 33 };
        List<DungeonTheme> themes = DungeonTheme.getAllThemes();

        for (int i = 0; i < themes.size() && i < themeSlots.length; i++) {
            if (slot == themeSlots[i]) {
                selectTheme(player, themes.get(i));
                return;
            }
        }
    }

    private void selectTheme(Player player, DungeonTheme theme) {
        var party = plugin.getPartyManager().getParty(player);
        if (party != null) {
            party.setSelectedTheme(theme);

            player.sendMessage(AquaDungeons.colorize("&a&l✓ Selected theme: " + theme.getDisplayName()));
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
            player.closeInventory();

            // Notify party
            for (Player member : party.getOnlineMembers()) {
                if (!member.equals(player)) {
                    member.sendMessage(AquaDungeons
                            .colorize("&e" + player.getName() + " &7selected theme: " + theme.getDisplayName()));
                }
            }
        }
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

    private String formatMobName(String name) {
        return Arrays.stream(name.split("_"))
                .map(s -> s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase())
                .reduce((a, b) -> a + " " + b)
                .orElse(name);
    }
}
