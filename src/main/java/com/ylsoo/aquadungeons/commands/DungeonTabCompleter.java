package com.ylsoo.aquadungeons.commands;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.dungeon.Difficulty;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tab completer for dungeon commands.
 */
public class DungeonTabCompleter implements TabCompleter {

    private final AquaDungeons plugin;

    public DungeonTabCompleter(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(Arrays.asList(
                    "host", "invite", "accept", "decline", "start",
                    "leave", "kick", "kit", "difficulty", "stats", "party"));
        } else if (args.length == 2) {
            switch (args[0].toLowerCase()) {
                case "invite", "kick", "stats" -> {
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        completions.add(player.getName());
                    }
                }
                case "kit" -> completions.addAll(plugin.getKitManager().getKitNames());
                case "difficulty" -> {
                    for (Difficulty diff : Difficulty.values()) {
                        completions.add(diff.name().toLowerCase());
                    }
                }
            }
        }

        String input = args[args.length - 1].toLowerCase();
        return completions.stream()
                .filter(s -> s.toLowerCase().startsWith(input))
                .collect(Collectors.toList());
    }
}
