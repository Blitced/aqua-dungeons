package com.ylsoo.aquadungeons.gui;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import com.ylsoo.aquadungeons.manager.PartyManager;
import com.ylsoo.aquadungeons.theme.DungeonTheme;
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
 * Main dungeon menu GUI for managing all dungeon features.
 * A premium Ylsoo interface.
 */
public class MainMenuGUI {

    private final AquaDungeons plugin;

    public MainMenuGUI(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        String title = AquaDungeons.colorize("&6&l✦ AQUADUNGEONS ✦");
        Inventory gui = Bukkit.createInventory(null, 54, title);

        // Decorative border
        ItemStack orangePane = createItem(Material.ORANGE_STAINED_GLASS_PANE, " ");
        ItemStack blackPane = createItem(Material.BLACK_STAINED_GLASS_PANE, " ");

        // Top and bottom borders
        for (int i = 0; i < 9; i++) {
            gui.setItem(i, i % 2 == 0 ? orangePane : blackPane);
            gui.setItem(45 + i, i % 2 == 0 ? orangePane : blackPane);
        }
        // Side borders
        for (int i = 9; i < 45; i += 9) {
            gui.setItem(i, blackPane);
            gui.setItem(i + 8, blackPane);
        }

        // === MAIN OPTIONS ===

        // Create/Join Party (slot 20)
        PartyManager.DungeonParty party = plugin.getPartyManager().getParty(player);
        if (party == null) {
            gui.setItem(20, createItem(Material.NETHER_STAR, "&a&l⚔ CREATE PARTY",
                    "",
                    "&7Start a new dungeon party",
                    "&7and invite your friends!",
                    "",
                    "&eClick to create a party!"));
        } else {
            gui.setItem(20, createPartyInfoItem(player, party));
        }

        // Select Theme (slot 21)
        DungeonTheme selectedTheme = party != null ? party.getSelectedTheme() : DungeonTheme.ANCIENT_RUINS;
        gui.setItem(21, createItem(selectedTheme.getIcon(), "&d&l🗺 SELECT THEME",
                "",
                "&7Current: " + selectedTheme.getDisplayName(),
                "",
                "&7Choose from 7 unique",
                "&7dungeon environments!",
                "",
                "&eClick to select theme!"));

        // Select Kit (slot 22)
        String currentKit = party != null && party.getKit(player) != null ? party.getKit(player) : "None";
        gui.setItem(22, createItem(Material.IRON_CHESTPLATE, "&b&l🛡 SELECT KIT",
                "",
                "&7Current: &f" + currentKit,
                "",
                "&7Choose your combat class:",
                "&8• &cWarrior &7- Melee combat",
                "&8• &aArcher &7- Ranged attacks",
                "&8• &dMage &7- Magic abilities",
                "",
                "&eClick to select kit!"));

        // Select Difficulty (slot 23)
        String difficulty = party != null ? party.getDifficulty().getColoredName() : "&eNormal";
        gui.setItem(23, createItem(Material.IRON_SWORD, "&c&l⚔ DIFFICULTY",
                "",
                "&7Current: " + difficulty,
                "",
                "&7Harder = Better rewards!",
                "",
                "&eClick to change difficulty!"));

        // Start Dungeon (slot 24)
        boolean canStart = party != null && party.getHost().equals(player) && !party.isStarted();
        Material startMaterial = canStart ? Material.LIME_DYE : Material.GRAY_DYE;
        String startName = canStart ? "&a&l▶ START DUNGEON" : "&7&l▶ START DUNGEON";
        gui.setItem(24, createItem(startMaterial, startName,
                "",
                canStart ? "&aReady to begin!" : "&cOnly the host can start",
                canStart ? "&eClick to start!" : "&7Join or create a party first"));

        // === BOTTOM ROW OPTIONS ===

        // Invite Player (slot 29)
        gui.setItem(29, createItem(Material.PLAYER_HEAD, "&e&l👤 INVITE PLAYER",
                "",
                "&7Invite friends to your",
                "&7dungeon party!",
                "",
                party != null ? "&eClick to invite!" : "&cCreate a party first"));

        // Leave Party (slot 30)
        gui.setItem(30, createItem(Material.BARRIER, "&c&l✗ LEAVE PARTY",
                "",
                party != null ? "&7Leave your current party" : "&7You're not in a party",
                "",
                party != null ? "&eClick to leave" : ""));

        // View Profile (slot 32)
        int level = plugin.getProgressionManager().getLevel(player);
        int coins = plugin.getProgressionManager().getCoins(player);
        gui.setItem(32, createItem(Material.BOOK, "&6&l📊 YOUR PROFILE",
                "",
                "&7Level: &f" + level,
                "&7Coins: &6" + coins,
                "",
                "&eClick to view stats!"));

        // Leaderboards (slot 33)
        gui.setItem(33, createItem(Material.GOLD_BLOCK, "&e&l🏆 LEADERBOARDS",
                "",
                "&7See the top dungeon",
                "&7players on the server!",
                "",
                "&eClick to view!"));

        // Quick Join (slot 31)
        gui.setItem(31, createItem(Material.ENDER_PEARL, "&5&l⚡ QUICK PLAY",
                "",
                "&7Instantly start a solo",
                "&7dungeon adventure!",
                "",
                "&eClick to start!"));

        // === CENTER INFO ===
        gui.setItem(13, createPlayerHead(player));

        // Active dungeon status
        DungeonSession activeSession = plugin.getDungeonManager().getSession(player);
        if (activeSession != null) {
            gui.setItem(40, createItem(Material.REDSTONE_TORCH, "&c&l⚠ IN ACTIVE DUNGEON",
                    "",
                    "&7You are currently in a dungeon!",
                    "&7Rooms: &f" + activeSession.getClearedRooms() + "/" + activeSession.getRooms().size(),
                    "&7Kills: &f" + activeSession.getKills(player),
                    "",
                    "&eClick to teleport back"));
        } else {
            gui.setItem(40, createItem(Material.SOUL_TORCH, "&a&l✓ READY TO EXPLORE",
                    "",
                    "&7You're not in a dungeon",
                    "&7Create or join a party to begin!"));
        }

        // Help button
        gui.setItem(49, createItem(Material.OAK_SIGN, "&7&lHELP",
                "",
                "&7Need help? Commands:",
                "&f/dungeon host &7- Create party",
                "&f/dungeon invite <player>",
                "&f/dungeon start &7- Begin dungeon",
                "&f/dungeon quit &7- Leave dungeon"));

        player.openInventory(gui);
        player.playSound(player.getLocation(), Sound.BLOCK_ENDER_CHEST_OPEN, 1.0f, 1.2f);
    }

    private ItemStack createPartyInfoItem(Player player, PartyManager.DungeonParty party) {
        ItemStack item = new ItemStack(Material.BEACON);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize("&a&l✓ YOUR PARTY"));

            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add(AquaDungeons.colorize("&7Host: &f" + party.getHost().getName()));
            lore.add(AquaDungeons.colorize("&7Members: &f" + party.getOnlineMembers().size() + "/4"));
            lore.add("");

            for (Player member : party.getOnlineMembers()) {
                String kit = party.getKit(member) != null ? party.getKit(member) : "None";
                String icon = member.equals(party.getHost()) ? "👑" : "•";
                lore.add(AquaDungeons.colorize("&8" + icon + " &f" + member.getName() + " &7[" + kit + "]"));
            }

            lore.add("");
            lore.add(AquaDungeons.colorize("&7Theme: " + party.getSelectedTheme().getDisplayName()));
            lore.add(AquaDungeons.colorize("&7Difficulty: " + party.getDifficulty().getColoredName()));

            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createPlayerHead(Player player) {
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(player);
            meta.setDisplayName(AquaDungeons.colorize("&6&l⚔ " + player.getName() + " ⚔"));

            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add(AquaDungeons.colorize("&7━━━━━━━━━━━━━━━━━━━━━"));
            lore.add(AquaDungeons.colorize("&e✦ Level: &f" + plugin.getProgressionManager().getLevel(player)));
            lore.add(AquaDungeons.colorize("&e✦ Title: " + plugin.getProgressionManager().getLevelTitle(
                    plugin.getProgressionManager().getLevel(player))));
            lore.add(AquaDungeons.colorize("&e✦ Coins: &6" + plugin.getProgressionManager().getCoins(player)));
            lore.add(AquaDungeons.colorize("&7━━━━━━━━━━━━━━━━━━━━━"));
            lore.add("");
            lore.add(AquaDungeons.colorize("&7Welcome to &6AquaDungeons&7!"));
            lore.add(AquaDungeons.colorize("&7A premium plugin by &6Ylsoo"));

            meta.setLore(lore);
            skull.setItemMeta(meta);
        }
        return skull;
    }

    public void handleClick(InventoryClickEvent event, Player player) {
        event.setCancelled(true);

        int slot = event.getSlot();
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR)
            return;

        PartyManager.DungeonParty party = plugin.getPartyManager().getParty(player);

        switch (slot) {
            case 20 -> { // Create/View Party
                if (party == null) {
                    player.closeInventory();
                    plugin.getPartyManager().createParty(player);
                    player.sendMessage(plugin.getMessage("party-created"));
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
                    // Reopen menu
                    plugin.getServer().getScheduler().runTaskLater(plugin, () -> open(player), 5L);
                }
            }
            case 21 -> { // Select Theme
                player.closeInventory();
                new ThemeSelectionGUI(plugin).open(player);
            }
            case 22 -> { // Select Kit
                player.closeInventory();
                new KitSelectionGUI(plugin).open(player);
            }
            case 23 -> { // Difficulty
                player.closeInventory();
                new DifficultyGUI(plugin).open(player);
            }
            case 24 -> { // Start Dungeon
                if (party != null && party.getHost().equals(player) && !party.isStarted()) {
                    player.closeInventory();
                    plugin.getDungeonManager().startDungeon(party);
                }
            }
            case 29 -> { // Invite Player
                if (party != null) {
                    player.closeInventory();
                    player.sendMessage(AquaDungeons.colorize("&eType the player name to invite in chat:"));
                    player.sendMessage(AquaDungeons.colorize("&7Usage: &f/dungeon invite <player>"));
                }
            }
            case 30 -> { // Leave Party
                if (party != null) {
                    player.closeInventory();
                    plugin.getPartyManager().leaveParty(player);
                    player.sendMessage(AquaDungeons.colorize("&cYou left the party."));
                }
            }
            case 31 -> { // Quick Play
                player.closeInventory();
                // Create solo party and start
                if (party == null) {
                    party = plugin.getPartyManager().createParty(player);
                }
                if (party != null && party.getHost().equals(player)) {
                    plugin.getDungeonManager().startDungeon(party);
                }
            }
            case 32 -> { // Profile
                player.closeInventory();
                new ProfileGUI(plugin).open(player);
            }
            case 33 -> { // Leaderboards
                player.closeInventory();
                new ProfileGUI(plugin).openLeaderboard(player);
            }
            case 40 -> { // Active dungeon
                DungeonSession session = plugin.getDungeonManager().getSession(player);
                if (session != null) {
                    player.closeInventory();
                    player.teleport(session.getSpawnPoint());
                    player.sendMessage(AquaDungeons.colorize("&aTeleported back to dungeon!"));
                }
            }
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
