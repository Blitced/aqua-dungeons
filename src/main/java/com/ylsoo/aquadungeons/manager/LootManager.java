package com.ylsoo.aquadungeons.manager;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.dungeon.DungeonRoom;
import com.ylsoo.aquadungeons.dungeon.RoomType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.*;

/**
 * Manages loot generation and chest filling for dungeons.
 * A premium Ylsoo loot system.
 */
public class LootManager {

    private final AquaDungeons plugin;
    private final Random random;

    public LootManager(AquaDungeons plugin) {
        this.plugin = plugin;
        this.random = new Random();
    }

    public void fillDungeonChests(DungeonSession session) {
        double lootMultiplier = session.getParty().getDifficulty().getLootMultiplier();

        for (DungeonRoom room : session.getRooms()) {
            for (Location chestLoc : room.getChestLocations()) {
                Block block = session.getWorld().getBlockAt(chestLoc);
                if (block.getState() instanceof Chest chest) {
                    fillChest(chest.getInventory(), room.getType(), lootMultiplier);
                }
            }
        }
    }

    private void fillChest(Inventory inventory, RoomType roomType, double multiplier) {
        inventory.clear();

        int itemCount = 3 + random.nextInt(5);
        itemCount = (int) (itemCount * multiplier);

        for (int i = 0; i < itemCount; i++) {
            ItemStack item = generateLootItem(roomType);
            if (item != null) {
                int slot = random.nextInt(inventory.getSize());
                inventory.setItem(slot, item);
            }
        }
    }

    private ItemStack generateLootItem(RoomType roomType) {
        int roll = random.nextInt(100);
        String tier;

        if (roomType == RoomType.TREASURE) {
            if (roll < 20)
                tier = "common";
            else if (roll < 50)
                tier = "rare";
            else
                tier = "legendary";
        } else if (roomType == RoomType.LOOT) {
            if (roll < 50)
                tier = "common";
            else if (roll < 85)
                tier = "rare";
            else
                tier = "legendary";
        } else {
            if (roll < 70)
                tier = "common";
            else if (roll < 95)
                tier = "rare";
            else
                tier = "legendary";
        }

        return generateItemFromTier(tier);
    }

    private ItemStack generateItemFromTier(String tier) {
        List<ItemStack> possibleItems = new ArrayList<>();

        switch (tier) {
            case "common" -> {
                possibleItems.add(new ItemStack(Material.IRON_INGOT, 1 + random.nextInt(5)));
                possibleItems.add(new ItemStack(Material.GOLD_INGOT, 1 + random.nextInt(3)));
                possibleItems.add(new ItemStack(Material.COAL, 5 + random.nextInt(15)));
                possibleItems.add(new ItemStack(Material.BREAD, 3 + random.nextInt(8)));
                possibleItems.add(new ItemStack(Material.ARROW, 8 + random.nextInt(16)));
                possibleItems.add(new ItemStack(Material.TORCH, 8 + random.nextInt(16)));
                possibleItems.add(new ItemStack(Material.COOKED_BEEF, 2 + random.nextInt(5)));
            }
            case "rare" -> {
                possibleItems.add(new ItemStack(Material.DIAMOND, 1 + random.nextInt(3)));
                possibleItems.add(new ItemStack(Material.EMERALD, 1 + random.nextInt(5)));
                possibleItems.add(new ItemStack(Material.GOLDEN_APPLE, 1 + random.nextInt(2)));
                possibleItems.add(new ItemStack(Material.IRON_SWORD, 1));
                possibleItems.add(new ItemStack(Material.IRON_CHESTPLATE, 1));
                possibleItems.add(new ItemStack(Material.ENDER_PEARL, 1 + random.nextInt(3)));
            }
            case "legendary" -> {
                possibleItems.add(new ItemStack(Material.DIAMOND_SWORD, 1));
                possibleItems.add(new ItemStack(Material.DIAMOND_CHESTPLATE, 1));
                possibleItems.add(new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 1));
                possibleItems.add(new ItemStack(Material.TOTEM_OF_UNDYING, 1));
                possibleItems.add(new ItemStack(Material.NETHERITE_INGOT, 1));
                possibleItems.add(new ItemStack(Material.ELYTRA, 1));
            }
        }

        if (possibleItems.isEmpty())
            return null;
        return possibleItems.get(random.nextInt(possibleItems.size()));
    }
}
