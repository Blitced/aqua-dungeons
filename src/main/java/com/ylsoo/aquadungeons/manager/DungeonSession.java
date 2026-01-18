package com.ylsoo.aquadungeons.manager;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.dungeon.DungeonGenerator;
import com.ylsoo.aquadungeons.dungeon.DungeonRoom;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

/**
 * Represents an active dungeon session with all state data.
 * A premium Ylsoo session management component.
 */
public class DungeonSession {

    private final AquaDungeons plugin;
    private final String sessionId;
    private final PartyManager.DungeonParty party;
    private final World world;
    private final long startTime;

    private boolean active;
    private DungeonGenerator generator;
    private List<DungeonRoom> rooms;
    private Location spawnPoint;
    private Location treasureLocation;

    // Player data
    private final Map<UUID, Location> originalLocations;
    private final Map<UUID, ItemStack[]> savedInventories;
    private final Map<UUID, ItemStack[]> savedArmor;
    private final Map<UUID, ItemStack> savedOffhand;
    private final Map<UUID, Integer> playerKills;
    private final Set<UUID> deadPlayers;

    // Mob data
    private final List<LivingEntity> mobs;
    private LivingEntity boss;
    private boolean bossDefeated;

    // Game state
    private int timeRemaining;
    private int totalDeaths;
    private int clearedRooms;
    private BukkitTask timerTask;
    private BossBar bossBar;

    public DungeonSession(AquaDungeons plugin, PartyManager.DungeonParty party, World world) {
        this.plugin = plugin;
        this.sessionId = UUID.randomUUID().toString().substring(0, 8);
        this.party = party;
        this.world = world;
        this.startTime = System.currentTimeMillis();
        this.active = true;

        this.originalLocations = new HashMap<>();
        this.savedInventories = new HashMap<>();
        this.savedArmor = new HashMap<>();
        this.savedOffhand = new HashMap<>();
        this.playerKills = new HashMap<>();
        this.deadPlayers = new HashSet<>();
        this.mobs = new ArrayList<>();
        this.bossDefeated = false;
        this.totalDeaths = 0;
        this.clearedRooms = 0;
    }

    // Player methods
    public void savePlayerData(Player player) {
        originalLocations.put(player.getUniqueId(), player.getLocation().clone());
        savedInventories.put(player.getUniqueId(), player.getInventory().getContents().clone());
        savedArmor.put(player.getUniqueId(), player.getInventory().getArmorContents().clone());
        savedOffhand.put(player.getUniqueId(), player.getInventory().getItemInOffHand().clone());
    }

    public void savePlayerLocation(Player player) {
        originalLocations.put(player.getUniqueId(), player.getLocation().clone());
    }

    public void restorePlayerData(Player player) {
        UUID uuid = player.getUniqueId();
        if (savedInventories.containsKey(uuid)) {
            player.getInventory().setContents(savedInventories.get(uuid));
        }
        if (savedArmor.containsKey(uuid)) {
            player.getInventory().setArmorContents(savedArmor.get(uuid));
        }
        if (savedOffhand.containsKey(uuid)) {
            player.getInventory().setItemInOffHand(savedOffhand.get(uuid));
        }
    }

    public Location getOriginalLocation(Player player) {
        return originalLocations.get(player.getUniqueId());
    }

    public void addKill(Player player) {
        playerKills.merge(player.getUniqueId(), 1, Integer::sum);
    }

    public int getKills(Player player) {
        return playerKills.getOrDefault(player.getUniqueId(), 0);
    }

    public int getTotalKills() {
        return playerKills.values().stream().mapToInt(Integer::intValue).sum();
    }

    public void addDeath(Player player) {
        deadPlayers.add(player.getUniqueId());
    }

    public boolean isDead(Player player) {
        return deadPlayers.contains(player.getUniqueId());
    }

    public Set<UUID> getDeadPlayers() {
        return deadPlayers;
    }

    public void incrementDeaths() {
        totalDeaths++;
    }

    public int getTotalDeaths() {
        return totalDeaths;
    }

    // Mob methods
    public void addMob(LivingEntity mob) {
        mobs.add(mob);
    }

    public void removeMob(LivingEntity mob) {
        mobs.remove(mob);
    }

    public List<LivingEntity> getMobs() {
        return mobs;
    }

    public void setBoss(LivingEntity boss) {
        this.boss = boss;
    }

    public LivingEntity getBoss() {
        return boss;
    }

    public void setBossDefeated(boolean defeated) {
        this.bossDefeated = defeated;
    }

    public boolean isBossDefeated() {
        return bossDefeated;
    }

    // Time methods
    public void setTimeRemaining(int seconds) {
        this.timeRemaining = seconds;
    }

    public int getTimeRemaining() {
        return timeRemaining;
    }

    public void decrementTime() {
        timeRemaining--;
    }

    public void incrementElapsedTime() {
        timeRemaining++;
    }

    public long getElapsedTime() {
        return System.currentTimeMillis() - startTime;
    }

    public String getFormattedElapsedTime() {
        long elapsed = getElapsedTime() / 1000;
        int mins = (int) (elapsed / 60);
        int secs = (int) (elapsed % 60);
        return String.format("%02d:%02d", mins, secs);
    }

    // Room methods
    public void setRooms(List<DungeonRoom> rooms) {
        this.rooms = rooms;
    }

    public List<DungeonRoom> getRooms() {
        return rooms;
    }

    public int getClearedRooms() {
        return clearedRooms;
    }

    public void incrementClearedRooms() {
        clearedRooms++;
    }

    // Generator & locations
    public void setGenerator(DungeonGenerator generator) {
        this.generator = generator;
    }

    public DungeonGenerator getGenerator() {
        return generator;
    }

    public void setSpawnPoint(Location spawnPoint) {
        this.spawnPoint = spawnPoint;
    }

    public Location getSpawnPoint() {
        return spawnPoint;
    }

    public void setTreasureLocation(Location treasureLocation) {
        this.treasureLocation = treasureLocation;
    }

    public Location getTreasureLocation() {
        return treasureLocation;
    }

    // Task management
    public void setTimerTask(BukkitTask task) {
        this.timerTask = task;
    }

    public BukkitTask getTimerTask() {
        return timerTask;
    }

    public void setBossBar(BossBar bossBar) {
        this.bossBar = bossBar;
    }

    public BossBar getBossBar() {
        return bossBar;
    }

    // Basic getters
    public String getSessionId() {
        return sessionId;
    }

    public PartyManager.DungeonParty getParty() {
        return party;
    }

    public World getWorld() {
        return world;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public long getStartTime() {
        return startTime;
    }
}
