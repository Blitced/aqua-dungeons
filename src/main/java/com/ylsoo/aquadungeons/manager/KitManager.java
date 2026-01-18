package com.ylsoo.aquadungeons.manager;

import com.ylsoo.aquadungeons.AquaDungeons;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;

import java.util.*;

/**
 * Manages kit selection and application for dungeon players.
 * A premium Ylsoo kit system.
 */
public class KitManager {

    private final AquaDungeons plugin;
    private final Map<String, Kit> kits;

    public KitManager(AquaDungeons plugin) {
        this.plugin = plugin;
        this.kits = new HashMap<>();
        loadKits();
    }

    private void loadKits() {
        ConfigurationSection kitsSection = plugin.getConfig().getConfigurationSection("kits");
        if (kitsSection == null) {
            plugin.getLogger().warning("No kits configured!");
            return;
        }

        for (String kitId : kitsSection.getKeys(false)) {
            ConfigurationSection kitSection = kitsSection.getConfigurationSection(kitId);
            if (kitSection == null)
                continue;

            String displayName = AquaDungeons.colorize(kitSection.getString("display-name", kitId));
            Material icon = Material.valueOf(kitSection.getString("icon", "IRON_SWORD"));
            List<String> description = new ArrayList<>();
            for (String line : kitSection.getStringList("description")) {
                description.add(AquaDungeons.colorize(line));
            }

            List<ItemStack> items = new ArrayList<>();
            List<?> itemsList = kitSection.getList("items");
            if (itemsList != null) {
                for (Object itemObj : itemsList) {
                    if (itemObj instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> itemMap = (Map<String, Object>) itemObj;
                        ItemStack item = parseItem(itemMap);
                        if (item != null) {
                            items.add(item);
                        }
                    }
                }
            }

            Kit kit = new Kit(kitId, displayName, icon, description, items);
            kits.put(kitId.toLowerCase(), kit);
            plugin.getLogger().info("Loaded kit: " + kitId);
        }
    }

    private ItemStack parseItem(Map<String, Object> itemMap) {
        try {
            Material material = Material.valueOf((String) itemMap.get("material"));
            int amount = itemMap.containsKey("amount") ? ((Number) itemMap.get("amount")).intValue() : 1;

            ItemStack item = new ItemStack(material, amount);
            ItemMeta meta = item.getItemMeta();

            if (meta != null) {
                // Handle enchantments
                if (itemMap.containsKey("enchantments")) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> enchants = (Map<String, Object>) itemMap.get("enchantments");
                    for (Map.Entry<String, Object> entry : enchants.entrySet()) {
                        try {
                            Enchantment ench = Enchantment.getByName(entry.getKey());
                            if (ench != null) {
                                int level = ((Number) entry.getValue()).intValue();
                                meta.addEnchant(ench, level, true);
                            }
                        } catch (Exception e) {
                            plugin.getLogger().warning("Invalid enchantment: " + entry.getKey());
                        }
                    }
                }

                // Handle potions
                if (meta instanceof PotionMeta potionMeta && itemMap.containsKey("potion-type")) {
                    try {
                        PotionType potionType = PotionType.valueOf((String) itemMap.get("potion-type"));
                        potionMeta.setBasePotionType(potionType);
                    } catch (Exception e) {
                        plugin.getLogger().warning("Invalid potion type: " + itemMap.get("potion-type"));
                    }
                }

                item.setItemMeta(meta);
            }

            return item;
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to parse item: " + itemMap);
            return null;
        }
    }

    public void giveKit(Player player, String kitId) {
        Kit kit = kits.get(kitId.toLowerCase());
        if (kit == null) {
            plugin.getLogger().warning("Kit not found: " + kitId);
            return;
        }

        // Clear inventory
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);

        // Give items
        for (ItemStack item : kit.getItems()) {
            ItemStack clone = item.clone();

            // Auto-equip armor
            if (isArmor(clone.getType())) {
                equipArmor(player, clone);
            } else {
                player.getInventory().addItem(clone);
            }
        }

        player.updateInventory();
    }

    private boolean isArmor(Material material) {
        String name = material.name();
        return name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE") ||
                name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS");
    }

    private void equipArmor(Player player, ItemStack armor) {
        String name = armor.getType().name();
        if (name.endsWith("_HELMET")) {
            player.getInventory().setHelmet(armor);
        } else if (name.endsWith("_CHESTPLATE")) {
            player.getInventory().setChestplate(armor);
        } else if (name.endsWith("_LEGGINGS")) {
            player.getInventory().setLeggings(armor);
        } else if (name.endsWith("_BOOTS")) {
            player.getInventory().setBoots(armor);
        }
    }

    public Kit getKit(String kitId) {
        return kits.get(kitId.toLowerCase());
    }

    public Collection<Kit> getAllKits() {
        return kits.values();
    }

    public Set<String> getKitNames() {
        return kits.keySet();
    }

    // Kit class
    public static class Kit {
        private final String id;
        private final String displayName;
        private final Material icon;
        private final List<String> description;
        private final List<ItemStack> items;

        public Kit(String id, String displayName, Material icon, List<String> description, List<ItemStack> items) {
            this.id = id;
            this.displayName = displayName;
            this.icon = icon;
            this.description = description;
            this.items = items;
        }

        public String getId() {
            return id;
        }

        public String getDisplayName() {
            return displayName;
        }

        public Material getIcon() {
            return icon;
        }

        public List<String> getDescription() {
            return description;
        }

        public List<ItemStack> getItems() {
            return items;
        }
    }
}
