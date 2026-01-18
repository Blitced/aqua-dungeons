package com.ylsoo.aquadungeons.combat;

import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * Represents a player in the downed state awaiting revive.
 * A premium Ylsoo revive system component.
 */
public class DownedPlayer {

    private final Player player;
    private final Location deathLocation;
    private boolean revived;
    private boolean bledOut;
    private int timeRemaining;

    public DownedPlayer(Player player, Location deathLocation) {
        this.player = player;
        this.deathLocation = deathLocation.clone();
        this.revived = false;
        this.bledOut = false;
        this.timeRemaining = 30;
    }

    public Player getPlayer() {
        return player;
    }

    public Location getDeathLocation() {
        return deathLocation;
    }

    public boolean isRevived() {
        return revived;
    }

    public boolean isBledOut() {
        return bledOut;
    }

    public int getTimeRemaining() {
        return timeRemaining;
    }

    public void setRevived(boolean revived) {
        this.revived = revived;
    }

    public void setBledOut(boolean bledOut) {
        this.bledOut = bledOut;
    }

    public void setTimeRemaining(int time) {
        this.timeRemaining = time;
    }
}
