package com.ylsoo.aquadungeons.manager;

import com.ylsoo.aquadungeons.AquaDungeons;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Manages per-player scoreboards for dungeon sessions.
 * A premium Ylsoo scoreboard system.
 */
public class ScoreboardManager {

    private final AquaDungeons plugin;
    private final Map<UUID, Scoreboard> playerScoreboards;
    private final Map<UUID, Scoreboard> originalScoreboards;

    public ScoreboardManager(AquaDungeons plugin) {
        this.plugin = plugin;
        this.playerScoreboards = new HashMap<>();
        this.originalScoreboards = new HashMap<>();
    }

    public void createDungeonScoreboard(Player player, DungeonSession session) {
        originalScoreboards.put(player.getUniqueId(), player.getScoreboard());

        Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective objective = scoreboard.registerNewObjective("dungeon", "dummy",
                AquaDungeons.colorize("&6&l⚔ AQUADUNGEONS &6&l⚔"));
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        updateScoreboardContent(objective, session, player);
        player.setScoreboard(scoreboard);
        playerScoreboards.put(player.getUniqueId(), scoreboard);
    }

    public void updateDungeonScoreboard(Player player, DungeonSession session) {
        Scoreboard scoreboard = playerScoreboards.get(player.getUniqueId());
        if (scoreboard == null)
            return;

        Objective objective = scoreboard.getObjective("dungeon");
        if (objective == null)
            return;

        for (String entry : scoreboard.getEntries()) {
            scoreboard.resetScores(entry);
        }
        updateScoreboardContent(objective, session, player);
    }

    private void updateScoreboardContent(Objective obj, DungeonSession session, Player player) {
        int line = 12;
        setLine(obj, line--, AquaDungeons.colorize("&7&m----------------"));

        int time = session.getTimeRemaining();
        String tc = time > 60 ? "&a" : (time > 30 ? "&e" : "&c");
        setLine(obj, line--, AquaDungeons.colorize("&f⏱ Time: " + tc + formatTime(time)));
        setLine(obj, line--, " ");

        setLine(obj, line--,
                AquaDungeons.colorize("&f🗺 Rooms: &e" + session.getClearedRooms() + "/" + session.getRooms().size()));
        setLine(obj, line--, AquaDungeons.colorize("&f⚔ Kills: &c" + session.getKills(player)));
        setLine(obj, line--, AquaDungeons.colorize("&f💀 Deaths: &4" + session.getTotalDeaths()));
        setLine(obj, line--, "  ");

        setLine(obj, line--, AquaDungeons.colorize("&f⚙ " + session.getParty().getDifficulty().getColoredName()));
        if (session.getBoss() != null) {
            String bs = session.isBossDefeated() ? "&a✓" : "&c✗";
            setLine(obj, line--, AquaDungeons.colorize("&f👹 Boss: " + bs));
        }

        setLine(obj, line--, AquaDungeons.colorize("&7&m----------------"));
        setLine(obj, line--, AquaDungeons.colorize("&eylsoo.com"));
    }

    private void setLine(Objective obj, int score, String text) {
        while (obj.getScoreboard().getEntries().contains(text))
            text += " ";
        obj.getScore(text).setScore(score);
    }

    private String formatTime(int s) {
        return String.format("%02d:%02d", s / 60, s % 60);
    }

    public void removeDungeonScoreboard(Player player) {
        playerScoreboards.remove(player.getUniqueId());
        Scoreboard orig = originalScoreboards.remove(player.getUniqueId());
        player.setScoreboard(orig != null ? orig : Bukkit.getScoreboardManager().getMainScoreboard());
    }

    public boolean hasDungeonScoreboard(Player player) {
        return playerScoreboards.containsKey(player.getUniqueId());
    }
}
