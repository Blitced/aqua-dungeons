package com.ylsoo.aquadungeons.manager;

import com.ylsoo.aquadungeons.AquaDungeons;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Manages player statistics for dungeons.
 * A premium Ylsoo stats system.
 */
public class StatsManager {

    private final AquaDungeons plugin;
    private final File statsFile;
    private FileConfiguration statsConfig;
    private final Map<UUID, PlayerStats> statsCache;

    public StatsManager(AquaDungeons plugin) {
        this.plugin = plugin;
        this.statsFile = new File(plugin.getDataFolder(), "stats.yml");
        this.statsCache = new HashMap<>();
        loadStats();
    }

    private void loadStats() {
        if (!statsFile.exists()) {
            try {
                statsFile.getParentFile().mkdirs();
                statsFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("Failed to create stats file: " + e.getMessage());
            }
        }
        statsConfig = YamlConfiguration.loadConfiguration(statsFile);
    }

    public PlayerStats getStats(Player player) {
        return getStats(player.getUniqueId());
    }

    public PlayerStats getStats(UUID uuid) {
        if (statsCache.containsKey(uuid)) {
            return statsCache.get(uuid);
        }

        PlayerStats stats = new PlayerStats(uuid);
        String path = "players." + uuid.toString();

        if (statsConfig.contains(path)) {
            stats.setDungeonsCompleted(statsConfig.getInt(path + ".completed", 0));
            stats.setDungeonsFailed(statsConfig.getInt(path + ".failed", 0));
            stats.setTotalKills(statsConfig.getInt(path + ".kills", 0));
            stats.setTotalDeaths(statsConfig.getInt(path + ".deaths", 0));
            stats.setBossesKilled(statsConfig.getInt(path + ".bosses", 0));
            stats.setTreasuresFound(statsConfig.getInt(path + ".treasures", 0));
            stats.setFastestTime(statsConfig.getLong(path + ".fastest", 0));
        }

        statsCache.put(uuid, stats);
        return stats;
    }

    public void recordVictory(Player player, DungeonSession session) {
        PlayerStats stats = getStats(player);
        stats.incrementCompleted();
        stats.addKills(session.getKills(player));
        stats.incrementTreasures();

        long time = session.getElapsedTime();
        if (stats.getFastestTime() == 0 || time < stats.getFastestTime()) {
            stats.setFastestTime(time);
        }

        if (session.isBossDefeated()) {
            stats.incrementBosses();
        }

        saveStats(stats);
    }

    public void recordDefeat(Player player, DungeonSession session) {
        PlayerStats stats = getStats(player);
        stats.incrementFailed();
        stats.addKills(session.getKills(player));

        if (session.getDeadPlayers().contains(player.getUniqueId())) {
            stats.incrementDeaths();
        }

        saveStats(stats);
    }

    public void saveStats(PlayerStats stats) {
        String path = "players." + stats.getUuid().toString();
        statsConfig.set(path + ".completed", stats.getDungeonsCompleted());
        statsConfig.set(path + ".failed", stats.getDungeonsFailed());
        statsConfig.set(path + ".kills", stats.getTotalKills());
        statsConfig.set(path + ".deaths", stats.getTotalDeaths());
        statsConfig.set(path + ".bosses", stats.getBossesKilled());
        statsConfig.set(path + ".treasures", stats.getTreasuresFound());
        statsConfig.set(path + ".fastest", stats.getFastestTime());

        saveFile();
    }

    public void saveAllStats() {
        for (PlayerStats stats : statsCache.values()) {
            saveStats(stats);
        }
    }

    private void saveFile() {
        try {
            statsConfig.save(statsFile);
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to save stats: " + e.getMessage());
        }
    }

    public static class PlayerStats {
        private final UUID uuid;
        private int dungeonsCompleted;
        private int dungeonsFailed;
        private int totalKills;
        private int totalDeaths;
        private int bossesKilled;
        private int treasuresFound;
        private long fastestTime;

        public PlayerStats(UUID uuid) {
            this.uuid = uuid;
        }

        public UUID getUuid() {
            return uuid;
        }

        public int getDungeonsCompleted() {
            return dungeonsCompleted;
        }

        public void setDungeonsCompleted(int val) {
            this.dungeonsCompleted = val;
        }

        public void incrementCompleted() {
            this.dungeonsCompleted++;
        }

        public int getDungeonsFailed() {
            return dungeonsFailed;
        }

        public void setDungeonsFailed(int val) {
            this.dungeonsFailed = val;
        }

        public void incrementFailed() {
            this.dungeonsFailed++;
        }

        public int getTotalKills() {
            return totalKills;
        }

        public void setTotalKills(int val) {
            this.totalKills = val;
        }

        public void addKills(int kills) {
            this.totalKills += kills;
        }

        public int getTotalDeaths() {
            return totalDeaths;
        }

        public void setTotalDeaths(int val) {
            this.totalDeaths = val;
        }

        public void incrementDeaths() {
            this.totalDeaths++;
        }

        public int getBossesKilled() {
            return bossesKilled;
        }

        public void setBossesKilled(int val) {
            this.bossesKilled = val;
        }

        public void incrementBosses() {
            this.bossesKilled++;
        }

        public int getTreasuresFound() {
            return treasuresFound;
        }

        public void setTreasuresFound(int val) {
            this.treasuresFound = val;
        }

        public void incrementTreasures() {
            this.treasuresFound++;
        }

        public long getFastestTime() {
            return fastestTime;
        }

        public void setFastestTime(long val) {
            this.fastestTime = val;
        }
    }
}
