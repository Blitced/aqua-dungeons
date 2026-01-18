package com.ylsoo.aquadungeons.dungeon;

/**
 * Types of rooms that can be generated in a dungeon.
 * A premium Ylsoo dungeon system component.
 */
public enum RoomType {
    ENTRANCE("Entrance"),
    COMBAT("Combat Arena"),
    PUZZLE("Puzzle Room"),
    LOOT("Treasure Cache"),
    TRAP("Trap Room"),
    BOSS("Boss Arena"),
    TREASURE("Grand Treasure Room");

    private final String displayName;

    RoomType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
