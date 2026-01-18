package com.ylsoo.aquadungeons.puzzle;

import com.ylsoo.aquadungeons.manager.DungeonSession;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;

import java.util.*;

/**
 * Represents an active puzzle instance with all state data.
 * A premium Ylsoo puzzle state container.
 */
public class ActivePuzzle {

    private final String puzzleId;
    private final DungeonSession session;
    private final Location center;
    private final PuzzleManager.AdvancedPuzzleType type;

    // State
    private boolean solved;
    private boolean awaitingInput;
    private int currentInputIndex;

    // Puzzle data
    private List<Integer> sequence;
    private List<Material> targetColors;
    private final Map<Location, Material> puzzleBlocks;
    private final Map<Location, Integer> blockColorIndex;
    private final Set<Location> dangerBlocks;
    private final List<Location> matchingSlots;
    private final Map<Location, Material> colorOptions;
    private final List<LivingEntity> waveMobs;

    private Location goalLocation;
    private int timeLimit;
    private int switchCount;
    private int flippedSwitches;
    private int totalWaves;
    private int currentWave;
    private boolean timerStarted;

    public ActivePuzzle(DungeonSession session, Location center, PuzzleManager.AdvancedPuzzleType type) {
        this.puzzleId = UUID.randomUUID().toString().substring(0, 8);
        this.session = session;
        this.center = center;
        this.type = type;
        this.solved = false;
        this.awaitingInput = false;
        this.currentInputIndex = 0;

        this.puzzleBlocks = new HashMap<>();
        this.blockColorIndex = new HashMap<>();
        this.dangerBlocks = new HashSet<>();
        this.matchingSlots = new ArrayList<>();
        this.colorOptions = new HashMap<>();
        this.waveMobs = new ArrayList<>();
    }

    // Getters
    public String getPuzzleId() {
        return puzzleId;
    }

    public DungeonSession getSession() {
        return session;
    }

    public Location getCenter() {
        return center;
    }

    public PuzzleManager.AdvancedPuzzleType getType() {
        return type;
    }

    public boolean isSolved() {
        return solved;
    }

    public boolean isAwaitingInput() {
        return awaitingInput;
    }

    public List<Integer> getSequence() {
        return sequence;
    }

    public int getCurrentInputIndex() {
        return currentInputIndex;
    }

    public Location getGoalLocation() {
        return goalLocation;
    }

    public int getTimeLimit() {
        return timeLimit;
    }

    public int getSwitchCount() {
        return switchCount;
    }

    public int getTotalWaves() {
        return totalWaves;
    }

    public int getCurrentWave() {
        return currentWave;
    }

    // Setters
    public void setSolved(boolean solved) {
        this.solved = solved;
    }

    public void setAwaitingInput(boolean awaitingInput) {
        this.awaitingInput = awaitingInput;
    }

    public void setSequence(List<Integer> sequence) {
        this.sequence = sequence;
    }

    public void setGoalLocation(Location goalLocation) {
        this.goalLocation = goalLocation;
    }

    public void setTimeLimit(int timeLimit) {
        this.timeLimit = timeLimit;
    }

    public void setSwitchCount(int switchCount) {
        this.switchCount = switchCount;
    }

    public void setTargetColors(List<Material> colors) {
        this.targetColors = colors;
    }

    public void setTotalWaves(int totalWaves) {
        this.totalWaves = totalWaves;
    }

    public void setCurrentWave(int currentWave) {
        this.currentWave = currentWave;
    }

    // Methods
    public void incrementInputIndex() {
        currentInputIndex++;
    }

    public void decrementTimeLimit() {
        timeLimit--;
    }

    public void incrementWave() {
        currentWave++;
    }

    public void addPuzzleBlock(Location loc, Material type) {
        puzzleBlocks.put(normalizeLocation(loc), type);
    }

    public void addPuzzleBlock(Location loc, Material type, int colorIndex) {
        Location normalized = normalizeLocation(loc);
        puzzleBlocks.put(normalized, type);
        blockColorIndex.put(normalized, colorIndex);
    }

    public Integer getBlockColorIndex(Location loc) {
        return blockColorIndex.get(normalizeLocation(loc));
    }

    public void addDangerBlock(Location loc) {
        dangerBlocks.add(normalizeLocation(loc));
    }

    public boolean isDangerBlock(Location loc) {
        return dangerBlocks.contains(normalizeLocation(loc));
    }

    public void addMatchingSlot(Location loc) {
        matchingSlots.add(normalizeLocation(loc));
    }

    public void addColorOption(Location loc, Material color) {
        colorOptions.put(normalizeLocation(loc), color);
    }

    public void addWaveMob(LivingEntity mob) {
        waveMobs.add(mob);
    }

    public void removeWaveMob(LivingEntity mob) {
        waveMobs.remove(mob);
    }

    public List<LivingEntity> getWaveMobs() {
        return waveMobs;
    }

    public void startTimer() {
        timerStarted = true;
    }

    public void reset() {
        solved = false;
        awaitingInput = false;
        currentInputIndex = 0;
        flippedSwitches = 0;
        currentWave = 0;
        waveMobs.clear();
        puzzleBlocks.clear();
        dangerBlocks.clear();
        matchingSlots.clear();
        colorOptions.clear();
    }

    private Location normalizeLocation(Location loc) {
        return new Location(loc.getWorld(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
    }
}
