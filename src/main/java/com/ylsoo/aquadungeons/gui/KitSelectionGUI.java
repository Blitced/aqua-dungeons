package com.ylsoo.aquadungeons.gui;

import com.ylsoo.aquadungeons.AquaDungeons;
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
 * Kit selection GUI.
 * A premium Ylsoo interface.
 */
public class KitSelectionGUI {

    private final AquaDungeons plugin;
    private final Player player;

    public KitSelectionGUI(AquaDungeons plugin) {
        this.plugin = plugin;
        this.player = null;
    }

    public KitSelectionGUI(AquaDungeons plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    public void open() {
        if (player != null) {
            open(player);
        }
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, AquaDungeons.colorize("&b&l🛡 SELECT YOUR KIT 🛡"));

        // Border
        ItemStack border = createItem(Material.CYAN_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 9; i++)
            gui.setItem(i, border);
        for (int i = 18; i < 27; i++)
            gui.setItem(i, border);
        gui.setItem(9, border);
        gui.setItem(17, border);

        // Warrior Kit
        gui.setItem(11, createKitItem("warrior",
                Material.IRON_SWORD,
                "&c&l⚔ WARRIOR",
                "&7A fearless melee fighter",
                "",
                "&7Equipment:",
                "&8• &fIron Sword",
                "&8• &fIron Armor Set",
                "&8• &fShield",
                "&8• &f5 Cooked Beef",
                "",
                "&eClick to select!"));

        // Archer Kit
        gui.setItem(12, createKitItem("archer",
                Material.BOW,
                "&a&l🏹 ARCHER",
                "&7A skilled ranged combatant",
                "",
                "&7Equipment:",
                "&8• &fBow (Power I)",
                "&8• &f64 Arrows",
                "&8• &fLeather Armor Set",
                "&8• &fStone Sword",
                "",
                "&eClick to select!"));

        // Mage Kit
        gui.setItem(13, createKitItem("mage",
                Material.BLAZE_ROD,
                "&d&l✧ MAGE",
                "&7A wielder of arcane power",
                "",
                "&7Equipment:",
                "&8• &fFire Aspect Sword",
                "&8• &fSplash Potions",
                "&8• &fEnder Pearls x3",
                "&8• &fGolden Armor Set",
                "",
                "&eClick to select!"));

        // Tank Kit
        gui.setItem(14, createKitItem("tank",
                Material.DIAMOND_CHESTPLATE,
                "&9&l🛡 TANK",
                "&7An unstoppable defender",
                "",
                "&7Equipment:",
                "&8• &fDiamond Armor Set",
                "&8• &fShield",
                "&8• &fIron Sword",
                "&8• &f3 Golden Apples",
                "",
                "&eClick to select!"));

        // Assassin Kit
        gui.setItem(15, createKitItem("assassin",
                Material.DIAMOND_SWORD,
                "&8&l🗡 ASSASSIN",
                "&7A deadly shadow striker",
                "",
                "&7Equipment:",
                "&8• &fDiamond Sword (Sharp II)",
                "&8• &fSpeed Potion",
                "&8• &fInvisibility Potion",
                "&8• &fChainmail Armor",
                "",
                "&eClick to select!"));

        player.openInventory(gui);
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_IRON, 1.0f, 1.0f);
    }

    public void handleClick(InventoryClickEvent event, Player player) {
        event.setCancelled(true);

        int slot = event.getSlot();
        PartyManager.DungeonParty party = plugin.getPartyManager().getParty(player);

        if (party == null) {
            player.sendMessage(AquaDungeons.colorize("&cYou must be in a party to select a kit!"));
            return;
        }

        String kitName = switch (slot) {
            case 11 -> "warrior";
            case 12 -> "archer";
            case 13 -> "mage";
            case 14 -> "tank";
            case 15 -> "assassin";
            default -> null;
        };

        if (kitName != null) {
            party.setKit(player, kitName);
            player.closeInventory();
            player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_DIAMOND, 1.0f, 1.2f);
            player.sendMessage(AquaDungeons.colorize("&aKit selected: &f" + kitName.toUpperCase()));
        }
    }

    private ItemStack createKitItem(String kitId, Material material, String name, String... lore) {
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
