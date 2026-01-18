package com.ylsoo.aquadungeons.progression;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import org.bukkit.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * Premium progression system with levels, XP, coins, and achievements.
 * A sophisticated Ylsoo progression engine.
 */
public class ProgressionManager {

    private final AquaDungeons plugin;
    private final File dataFile;
    private FileConfiguration data;

    // XP requirements per level
    private final int[] xpPerLevel = {
            0, 100, 250, 500, 800, 1200, 1700, 2300, 3000, 4000, // 1-10
            5000, 6500, 8000, 10000, 12500, 15000, 18000, 21500, 25500, 30000 // 11-20
    };

    // Level titles
    private final String[] levelTitles = {
            "&7Novice", "&7Apprentice", "&aExplorer", "&aAdventurer", "&bPathfinder",
            "&bWayfarer", "&dRaider", "&dConqueror", "&6Champion", "&6Legend",
            "&c&lMythic", "&c&lImmortal", "&5&lDivine", "&5&lAscended", "&4&lSupreme",
            "&4&lGodlike", "&e&lCelestial", "&e&lEternal", "&6&l✦ Dungeon Master", "&d&l✧ Ylsoo Elite"
    };

    public ProgressionManager(AquaDungeons plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "progression.yml");
        loadData();
    }

    // ==================== DATA MANAGEMENT ====================

    private void loadData() {
        if (!dataFile.exists()) {
            try {
                dataFile.getParentFile().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        data = YamlConfiguration.loadConfiguration(dataFile);
    }

    public void saveData() {
        try {
            data.save(dataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ==================== EXPERIENCE & LEVELS ====================

    public void addExperience(Player player, int amount) {
        UUID uuid = player.getUniqueId();
        String path = "players." + uuid;

        int currentXP = data.getInt(path + ".experience", 0);
        int currentLevel = data.getInt(path + ".level", 1);
        int newXP = currentXP + amount;

        // Check for level up
        while (currentLevel < 20 && newXP >= getXPForLevel(currentLevel + 1)) {
            currentLevel++;
            levelUp(player, currentLevel);
        }

        data.set(path + ".experience", newXP);
        data.set(path + ".level", currentLevel);

        // Show XP gain
        player.sendMessage(AquaDungeons.colorize("&a&l+ " + amount + " XP"));
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.2f);
    }

    private void levelUp(Player player, int newLevel) {
        String title = getLevelTitle(newLevel);

        // Effects
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1, 0), 100, 2, 2, 2,
                0.1);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);

        // Messages
        player.sendMessage("");
        player.sendMessage(AquaDungeons.colorize("&6&l╔════════════════════════════╗"));
        player.sendMessage(AquaDungeons.colorize("&6&l║    &e&l✦ LEVEL UP! ✦"));
        player.sendMessage(AquaDungeons.colorize("&6&l║"));
        player.sendMessage(AquaDungeons.colorize("&6&l║  &fYou are now &6Level " + newLevel));
        player.sendMessage(AquaDungeons.colorize("&6&l║  &fTitle: " + title));
        player.sendMessage(AquaDungeons.colorize("&6&l║"));
        player.sendMessage(AquaDungeons.colorize("&6&l╚════════════════════════════╝"));
        player.sendMessage("");

        // Grant level rewards
        grantLevelRewards(player, newLevel);

        // Record achievement
        if (newLevel == 10)
            unlockAchievement(player, Achievement.REACH_LEVEL_10);
        if (newLevel == 20)
            unlockAchievement(player, Achievement.REACH_LEVEL_20);
    }

    private void grantLevelRewards(Player player, int level) {
        // Bonus coins per level
        int bonusCoins = level * 50;
        addCoins(player, bonusCoins);
        player.sendMessage(AquaDungeons.colorize("&6&l+ " + bonusCoins + " Coins &7(Level bonus)"));

        // Special rewards at milestone levels
        if (level == 5 || level == 10 || level == 15 || level == 20) {
            ItemStack reward = createMilestoneReward(level);
            player.getInventory().addItem(reward);
            player.sendMessage(AquaDungeons.colorize("&d&l✧ Special milestone reward unlocked!"));
        }
    }

    private ItemStack createMilestoneReward(int level) {
        Material material;
        String name;

        switch (level) {
            case 5 -> {
                material = Material.DIAMOND;
                name = "&b&l✧ Explorer's Diamond";
            }
            case 10 -> {
                material = Material.ENCHANTED_GOLDEN_APPLE;
                name = "&6&l✧ Champion's Apple";
            }
            case 15 -> {
                material = Material.NETHERITE_INGOT;
                name = "&8&l✧ Master's Ingot";
            }
            case 20 -> {
                material = Material.NETHER_STAR;
                name = "&d&l✧ Ylsoo's Blessing";
            }
            default -> {
                material = Material.GOLD_INGOT;
                name = "&e&l✧ Reward";
            }
        }

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize(name));
            List<String> lore = new ArrayList<>();
            lore.add(AquaDungeons.colorize("&7Level " + level + " Milestone Reward"));
            lore.add("");
            lore.add(AquaDungeons.colorize("&7Earned through dedication"));
            lore.add(AquaDungeons.colorize("&7in AquaDungeons"));
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public int getLevel(Player player) {
        return data.getInt("players." + player.getUniqueId() + ".level", 1);
    }

    public int getExperience(Player player) {
        return data.getInt("players." + player.getUniqueId() + ".experience", 0);
    }

    public int getXPForLevel(int level) {
        if (level <= 0 || level > 20)
            return Integer.MAX_VALUE;
        return xpPerLevel[level - 1];
    }

    public String getLevelTitle(int level) {
        if (level <= 0 || level > 20)
            return levelTitles[0];
        return levelTitles[level - 1];
    }

    public double getProgressToNextLevel(Player player) {
        int level = getLevel(player);
        if (level >= 20)
            return 1.0;

        int currentXP = getExperience(player);
        int thisLevelXP = getXPForLevel(level);
        int nextLevelXP = getXPForLevel(level + 1);

        return (double) (currentXP - thisLevelXP) / (nextLevelXP - thisLevelXP);
    }

    // ==================== COINS ====================

    public void addCoins(Player player, int amount) {
        UUID uuid = player.getUniqueId();
        int current = data.getInt("players." + uuid + ".coins", 0);
        data.set("players." + uuid + ".coins", current + amount);

        player.sendMessage(AquaDungeons.colorize("&6&l+ " + amount + " &eCoins"));
    }

    public boolean spendCoins(Player player, int amount) {
        int current = getCoins(player);
        if (current < amount)
            return false;

        data.set("players." + player.getUniqueId() + ".coins", current - amount);
        return true;
    }

    public int getCoins(Player player) {
        return data.getInt("players." + player.getUniqueId() + ".coins", 0);
    }

    // ==================== ACHIEVEMENTS ====================

    public enum Achievement {
        FIRST_DUNGEON("&a✓ First Steps", "&7Complete your first dungeon", Material.LEATHER_BOOTS, 50),
        SPEED_DEMON("&b✓ Speed Demon", "&7Complete a dungeon in under 10 minutes", Material.SUGAR, 100),
        DEATHLESS("&d✓ Immortal", "&7Complete a dungeon without dying", Material.TOTEM_OF_UNDYING, 200),
        BOSS_SLAYER("&c✓ Boss Slayer", "&7Defeat 10 dungeon bosses", Material.WITHER_SKELETON_SKULL, 150),
        ELITE_HUNTER("&6✓ Elite Hunter", "&7Kill 50 elite mobs", Material.DIAMOND_SWORD, 175),
        COMBO_MASTER("&e✓ Combo Master", "&7Achieve a 10x combo", Material.BLAZE_POWDER, 100),
        TREASURE_HUNTER("&6✓ Treasure Hunter", "&7Find 10 secret rooms", Material.CHEST, 125),
        PUZZLE_SOLVER("&9✓ Puzzle Master", "&7Solve 25 puzzles", Material.REDSTONE, 150),
        REVIVE_HERO("&a✓ Guardian Angel", "&7Revive teammates 10 times", Material.GOLDEN_APPLE, 100),
        REACH_LEVEL_10("&e✓ Rising Star", "&7Reach Level 10", Material.GOLD_BLOCK, 200),
        REACH_LEVEL_20("&d✓ Legendary", "&7Reach Level 20", Material.DIAMOND_BLOCK, 500),
        DUNGEON_MASTER("&6&l✓ Dungeon Master", "&7Complete 100 dungeons", Material.NETHER_STAR, 1000);

        private final String displayName;
        private final String description;
        private final Material icon;
        private final int coinReward;

        Achievement(String displayName, String description, Material icon, int coinReward) {
            this.displayName = displayName;
            this.description = description;
            this.icon = icon;
            this.coinReward = coinReward;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getDescription() {
            return description;
        }

        public Material getIcon() {
            return icon;
        }

        public int getCoinReward() {
            return coinReward;
        }
    }

    public void unlockAchievement(Player player, Achievement achievement) {
        UUID uuid = player.getUniqueId();
        String path = "players." + uuid + ".achievements";
        List<String> unlocked = data.getStringList(path);

        if (unlocked.contains(achievement.name()))
            return; // Already unlocked

        unlocked.add(achievement.name());
        data.set(path, unlocked);

        // Effects
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 2, 0), 50, 1, 1, 1, 0.1);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.2f);

        // Message
        player.sendMessage("");
        player.sendMessage(AquaDungeons.colorize("&6&l╔═══════════════════════════════╗"));
        player.sendMessage(AquaDungeons.colorize("&6&l║   &e&l✦ ACHIEVEMENT UNLOCKED ✦"));
        player.sendMessage(AquaDungeons.colorize("&6&l║"));
        player.sendMessage(AquaDungeons.colorize("&6&l║   " + achievement.getDisplayName()));
        player.sendMessage(AquaDungeons.colorize("&6&l║   " + achievement.getDescription()));
        player.sendMessage(AquaDungeons.colorize("&6&l║"));
        player.sendMessage(AquaDungeons.colorize("&6&l║   &6+" + achievement.getCoinReward() + " Coins"));
        player.sendMessage(AquaDungeons.colorize("&6&l╚═══════════════════════════════╝"));
        player.sendMessage("");

        // Reward
        addCoins(player, achievement.getCoinReward());
    }

    public boolean hasAchievement(Player player, Achievement achievement) {
        List<String> unlocked = data.getStringList("players." + player.getUniqueId() + ".achievements");
        return unlocked.contains(achievement.name());
    }

    public Set<Achievement> getUnlockedAchievements(Player player) {
        List<String> unlocked = data.getStringList("players." + player.getUniqueId() + ".achievements");
        Set<Achievement> achievements = new HashSet<>();
        for (String name : unlocked) {
            try {
                achievements.add(Achievement.valueOf(name));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return achievements;
    }

    // ==================== LEADERBOARDS ====================

    public void recordDungeonCompletion(Player player, DungeonSession session, boolean victory) {
        UUID uuid = player.getUniqueId();
        String path = "players." + uuid + ".stats";

        int completions = data.getInt(path + ".completions", 0);
        int victories = data.getInt(path + ".victories", 0);
        int totalKills = data.getInt(path + ".total_kills", 0);

        data.set(path + ".completions", completions + 1);
        if (victory)
            data.set(path + ".victories", victories + 1);
        data.set(path + ".total_kills", totalKills + session.getKills(player));

        // Track best time
        if (victory) {
            long timeSeconds = session.getTimeRemaining();
            long bestTime = data.getLong(path + ".best_time", Long.MAX_VALUE);
            if (timeSeconds < bestTime) {
                data.set(path + ".best_time", timeSeconds);
                player.sendMessage(AquaDungeons.colorize("&a&l✦ NEW PERSONAL BEST! ✦"));
            }
        }

        // Check achievements
        if (completions + 1 == 1)
            unlockAchievement(player, Achievement.FIRST_DUNGEON);
        if (completions + 1 >= 100)
            unlockAchievement(player, Achievement.DUNGEON_MASTER);
        if (victory && session.getTotalDeaths() == 0)
            unlockAchievement(player, Achievement.DEATHLESS);
    }

    public Map<String, Integer> getTopPlayers(String stat, int limit) {
        Map<String, Integer> leaderboard = new LinkedHashMap<>();

        if (data.contains("players")) {
            List<Map.Entry<String, Integer>> entries = new ArrayList<>();

            for (String key : data.getConfigurationSection("players").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(key);
                    int value = data.getInt("players." + key + ".stats." + stat, 0);
                    String name = Bukkit.getOfflinePlayer(uuid).getName();
                    if (name != null) {
                        entries.add(Map.entry(name, value));
                    }
                } catch (Exception ignored) {
                }
            }

            entries.sort((a, b) -> b.getValue().compareTo(a.getValue()));

            int count = 0;
            for (Map.Entry<String, Integer> entry : entries) {
                if (count++ >= limit)
                    break;
                leaderboard.put(entry.getKey(), entry.getValue());
            }
        }

        return leaderboard;
    }

    // ==================== INCREMENT STATS ====================

    public void incrementStat(Player player, String stat) {
        UUID uuid = player.getUniqueId();
        String path = "players." + uuid + ".stats." + stat;
        int current = data.getInt(path, 0);
        data.set(path, current + 1);
    }

    public int getStat(Player player, String stat) {
        return data.getInt("players." + player.getUniqueId() + ".stats." + stat, 0);
    }
}
