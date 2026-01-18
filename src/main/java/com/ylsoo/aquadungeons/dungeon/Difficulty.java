package com.ylsoo.aquadungeons.dungeon;

/**
 * Difficulty levels for dungeons.
 * A premium Ylsoo dungeon system component.
 */
public enum Difficulty {
    EASY("Easy", "§a", 0.75, 0.75, 0.8),
    NORMAL("Normal", "§e", 1.0, 1.0, 1.0),
    HARD("Hard", "§c", 1.5, 1.5, 1.5),
    EXTREME("Extreme", "§4", 2.0, 2.0, 2.0),
    NIGHTMARE("Nightmare", "§5", 3.0, 2.5, 3.0);

    private final String displayName;
    private final String colorCode;
    private final double healthMultiplier;
    private final double damageMultiplier;
    private final double lootMultiplier;

    Difficulty(String displayName, String colorCode, double healthMultiplier,
            double damageMultiplier, double lootMultiplier) {
        this.displayName = displayName;
        this.colorCode = colorCode;
        this.healthMultiplier = healthMultiplier;
        this.damageMultiplier = damageMultiplier;
        this.lootMultiplier = lootMultiplier;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColorCode() {
        return colorCode;
    }

    public String getColoredName() {
        return colorCode + displayName;
    }

    public double getHealthMultiplier() {
        return healthMultiplier;
    }

    public double getDamageMultiplier() {
        return damageMultiplier;
    }

    public double getLootMultiplier() {
        return lootMultiplier;
    }
}
