package com.ylsoo.aquadungeons.gui;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.manager.StatsManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Arrays;

/**
 * Statistics display GUI.
 * A premium Ylsoo GUI system.
 */
public class StatsGUI implements Listener {

    private final AquaDungeons plugin;
    private final Player viewer;
    private final Player target;
    private final Inventory inventory;

    public StatsGUI(AquaDungeons plugin, Player viewer, Player target) {
        this.plugin = plugin;
        this.viewer = viewer;
        this.target = target;
        this.inventory = Bukkit.createInventory(null, 27,
                AquaDungeons.colorize("&6&l⚔ " + target.getName() + "'s Stats ⚔"));

        setupInventory();
    }

    private void setupInventory() {
        StatsManager.PlayerStats stats = plugin.getStatsManager().getStats(target);

        // Fill background
        ItemStack glass = createItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, glass);
        }

        // Player head
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta skullMeta = (SkullMeta) head.getItemMeta();
        if (skullMeta != null) {
            skullMeta.setOwningPlayer(target);
            skullMeta.setDisplayName(AquaDungeons.colorize("&e&l" + target.getName()));
            skullMeta.setLore(Arrays.asList(
                    "",
                    AquaDungeons.colorize("&7Dungeon statistics")));
            head.setItemMeta(skullMeta);
        }
        inventory.setItem(4, head);

        // Dungeons completed
        inventory.setItem(10, createStatItem(Material.DIAMOND, "&a&lDungeons Completed",
                "&7Total: &e" + stats.getDungeonsCompleted()));

        // Dungeons failed
        inventory.setItem(11, createStatItem(Material.COAL, "&c&lDungeons Failed",
                "&7Total: &e" + stats.getDungeonsFailed()));

        // Total kills
        inventory.setItem(12, createStatItem(Material.IRON_SWORD, "&6&lTotal Kills",
                "&7Mobs killed: &e" + stats.getTotalKills()));

        // Total deaths
        inventory.setItem(14, createStatItem(Material.SKELETON_SKULL, "&4&lTotal Deaths",
                "&7Deaths: &e" + stats.getTotalDeaths()));

        // Bosses killed
        inventory.setItem(15, createStatItem(Material.WITHER_SKELETON_SKULL, "&5&lBosses Killed",
                "&7Bosses defeated: &e" + stats.getBossesKilled()));

        // Treasures found
        inventory.setItem(16, createStatItem(Material.CHEST, "&e&lTreasures Found",
                "&7Treasures: &e" + stats.getTreasuresFound()));

        // Fastest time
        String fastestTime = stats.getFastestTime() > 0 ? formatTime(stats.getFastestTime()) : "N/A";
        inventory.setItem(22, createStatItem(Material.CLOCK, "&b&lFastest Time",
                "&7Best run: &e" + fastestTime));
    }

    private ItemStack createStatItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize(name));
            meta.setLore(Arrays.stream(lore).map(AquaDungeons::colorize).toList());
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

    private String formatTime(long millis) {
        long seconds = millis / 1000;
        long mins = seconds / 60;
        long secs = seconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    public void open() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        viewer.openInventory(inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!event.getInventory().equals(inventory))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory().equals(inventory) && event.getPlayer().equals(viewer)) {
            HandlerList.unregisterAll(this);
        }
    }
}
