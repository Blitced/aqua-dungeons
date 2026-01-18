package com.ylsoo.aquadungeons.dungeon;

import org.bukkit.Location;
import org.bukkit.block.BlockFace;

import java.util.*;

/**
 * Represents a single room in a dungeon.
 * Part of the premium Ylsoo dungeon system.
 */
public class DungeonRoom {

    private final int x, y, z;
    private final int width, height, length;
    private RoomType type;

    private final Map<BlockFace, DungeonRoom> connections;
    private DungeonRoom connectedFrom;
    private BlockFace connectionDirection;

    // Combat room
    private int mobSpawnCount = 0;
    private final List<Location> mobSpawnLocations;
    private boolean requiresClear = false;
    private boolean isCleared = false;

    // Puzzle room
    private PuzzleType puzzleType;
    private int[] puzzleSequence;
    private int currentSequenceIndex = 0;
    private Location hiddenButtonLocation;
    private boolean puzzleSolved = false;

    // Loot room
    private final List<Location> chestLocations;
    private final List<Location> unfilledChests;

    // Trap room
    private final List<Location> trapLocations;

    // Boss room
    private Location bossSpawnLocation;
    private boolean bossDefeated = false;

    // Treasure room
    private Location treasureTrigger;
    private boolean treasureCollected = false;

    public DungeonRoom(int x, int y, int z, int width, int height, int length, RoomType type) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.width = width;
        this.height = height;
        this.length = length;
        this.type = type;

        this.connections = new HashMap<>();
        this.mobSpawnLocations = new ArrayList<>();
        this.chestLocations = new ArrayList<>();
        this.unfilledChests = new ArrayList<>();
        this.trapLocations = new ArrayList<>();
    }

    // Connection methods
    public void addConnection(DungeonRoom room, BlockFace direction) {
        connections.put(direction, room);
    }

    public void setConnectedFrom(DungeonRoom room, BlockFace direction) {
        this.connectedFrom = room;
        this.connectionDirection = direction.getOppositeFace();
        connections.put(direction.getOppositeFace(), room);
    }

    public boolean hasConnectionAt(BlockFace direction) {
        return connections.containsKey(direction);
    }

    public Map<BlockFace, DungeonRoom> getConnections() {
        return connections;
    }

    // Combat methods
    public void setMobSpawnCount(int count) {
        this.mobSpawnCount = count;
    }

    public int getMobSpawnCount() {
        return mobSpawnCount;
    }

    public void addMobSpawnLocation(Location location) {
        mobSpawnLocations.add(location);
    }

    public List<Location> getMobSpawnLocations() {
        return mobSpawnLocations;
    }

    public void setRequiresClear(boolean requiresClear) {
        this.requiresClear = requiresClear;
    }

    public boolean requiresClear() {
        return requiresClear;
    }

    public void setCleared(boolean cleared) {
        this.isCleared = cleared;
    }

    public boolean isCleared() {
        return isCleared;
    }

    // Puzzle methods
    public void setPuzzleType(PuzzleType type) {
        this.puzzleType = type;
    }

    public PuzzleType getPuzzleType() {
        return puzzleType;
    }

    public void setPuzzleSequence(int[] sequence) {
        this.puzzleSequence = sequence;
    }

    public int[] getPuzzleSequence() {
        return puzzleSequence;
    }

    public int getCurrentSequenceIndex() {
        return currentSequenceIndex;
    }

    public void incrementSequenceIndex() {
        currentSequenceIndex++;
    }

    public void resetSequenceIndex() {
        currentSequenceIndex = 0;
    }

    public void setHiddenButtonLocation(Location location) {
        this.hiddenButtonLocation = location;
    }

    public Location getHiddenButtonLocation() {
        return hiddenButtonLocation;
    }

    public void setPuzzleSolved(boolean solved) {
        this.puzzleSolved = solved;
    }

    public boolean isPuzzleSolved() {
        return puzzleSolved;
    }

    // Loot methods
    public void addChestLocation(Location location) {
        chestLocations.add(location);
    }

    public List<Location> getChestLocations() {
        return chestLocations;
    }

    public void addUnfilledChest(Location location) {
        unfilledChests.add(location);
    }

    public List<Location> getUnfilledChests() {
        return unfilledChests;
    }

    // Trap methods
    public void addTrapLocation(Location location) {
        trapLocations.add(location);
    }

    public List<Location> getTrapLocations() {
        return trapLocations;
    }

    // Boss methods
    public void setBossSpawnLocation(Location location) {
        this.bossSpawnLocation = location;
    }

    public Location getBossSpawnLocation() {
        return bossSpawnLocation;
    }

    public void setBossDefeated(boolean defeated) {
        this.bossDefeated = defeated;
    }

    public boolean isBossDefeated() {
        return bossDefeated;
    }

    // Treasure methods
    public void setTreasureTrigger(Location location) {
        this.treasureTrigger = location;
    }

    public Location getTreasureTrigger() {
        return treasureTrigger;
    }

    public void setTreasureCollected(boolean collected) {
        this.treasureCollected = collected;
    }

    public boolean isTreasureCollected() {
        return treasureCollected;
    }

    // Basic getters
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getLength() {
        return length;
    }

    public RoomType getType() {
        return type;
    }

    public void setType(RoomType type) {
        this.type = type;
    }

    public Location getCenter() {
        return new Location(null, x + width / 2.0, y + 1, z + length / 2.0);
    }

    public boolean containsLocation(Location loc) {
        return loc.getBlockX() >= x && loc.getBlockX() < x + width &&
                loc.getBlockY() >= y && loc.getBlockY() < y + height + 1 &&
                loc.getBlockZ() >= z && loc.getBlockZ() < z + length;
    }
}
