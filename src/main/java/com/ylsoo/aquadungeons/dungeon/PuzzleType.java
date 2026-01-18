package com.ylsoo.aquadungeons.dungeon;

/**
 * Types of puzzles that can appear in puzzle rooms.
 * A premium Ylsoo dungeon system component.
 */
public enum PuzzleType {
    PRESSURE_PLATE_SEQUENCE("Pressure Plate Sequence"),
    LEVER_COMBINATION("Lever Combination"),
    FIND_BUTTON("Find the Button"),
    PARKOUR_CHALLENGE("Parkour Challenge"),
    MOB_CLEAR("Clear All Mobs");

    private final String displayName;

    PuzzleType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
