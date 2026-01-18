package com.ylsoo.aquadungeons.commands;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.dungeon.Difficulty;
import com.ylsoo.aquadungeons.gui.DifficultyGUI;
import com.ylsoo.aquadungeons.gui.KitSelectionGUI;
import com.ylsoo.aquadungeons.gui.MainMenuGUI;
import com.ylsoo.aquadungeons.gui.ProfileGUI;
import com.ylsoo.aquadungeons.gui.StatsGUI;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import com.ylsoo.aquadungeons.manager.PartyManager;
import com.ylsoo.aquadungeons.manager.StatsManager;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Main command handler for all dungeon commands.
 * A premium Ylsoo command system.
 */
public class DungeonCommand implements CommandExecutor {

    private final AquaDungeons plugin;

    public DungeonCommand(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command!");
            return true;
        }

        if (args.length == 0) {
            // Open main menu GUI
            new MainMenuGUI(plugin).open(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "host" -> handleHost(player);
            case "invite" -> handleInvite(player, args);
            case "accept" -> handleAccept(player);
            case "decline" -> handleDecline(player);
            case "start" -> handleStart(player);
            case "leave" -> handleLeave(player);
            case "kick" -> handleKick(player, args);
            case "kit" -> handleKit(player, args);
            case "difficulty" -> handleDifficulty(player, args);
            case "stats" -> handleStats(player, args);
            case "party" -> handlePartyInfo(player);
            case "profile" -> new ProfileGUI(plugin).open(player);
            case "menu" -> new MainMenuGUI(plugin).open(player);
            case "help" -> sendHelp(player);
            default -> new MainMenuGUI(plugin).open(player);
        }

        return true;
    }

    private void handleHost(Player player) {
        if (!player.hasPermission("aquadungeons.host")) {
            player.sendMessage(AquaDungeons.colorize("&cYou don't have permission to host dungeons!"));
            return;
        }

        if (plugin.getPartyManager().isInParty(player)) {
            player.sendMessage(plugin.getMessage("already-in-party"));
            return;
        }

        PartyManager.DungeonParty party = plugin.getPartyManager().createParty(player);
        if (party != null) {
            player.sendMessage(plugin.getMessage("dungeon-created"));
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);

            player.sendMessage(AquaDungeons.colorize("&7Use &e/dungeon invite <player> &7to invite friends!"));
            player.sendMessage(AquaDungeons.colorize("&7Use &e/dungeon kit &7to select your kit!"));
            player.sendMessage(AquaDungeons.colorize("&7Use &e/dungeon difficulty &7to set difficulty!"));
            player.sendMessage(AquaDungeons.colorize("&7Use &e/dungeon start &7when ready!"));
        }
    }

    private void handleInvite(Player player, String[] args) {
        PartyManager.DungeonParty party = plugin.getPartyManager().getPartyByHost(player);
        if (party == null) {
            player.sendMessage(plugin.getMessage("not-host"));
            return;
        }

        if (party.isStarted()) {
            player.sendMessage(AquaDungeons.colorize("&cCannot invite players after dungeon has started!"));
            return;
        }

        if (args.length < 2) {
            player.sendMessage(AquaDungeons.colorize("&cUsage: /dungeon invite <player>"));
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            player.sendMessage(plugin.getMessage("player-not-found"));
            return;
        }

        if (target.equals(player)) {
            player.sendMessage(AquaDungeons.colorize("&cYou cannot invite yourself!"));
            return;
        }

        if (plugin.getPartyManager().invitePlayer(player, target)) {
            player.sendMessage(plugin.getMessage("player-invited").replace("%player%", target.getName()));
            target.sendMessage(plugin.getMessage("invite-received").replace("%player%", player.getName()));
            target.playSound(target.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
        }
    }

    private void handleAccept(Player player) {
        if (!plugin.getPartyManager().hasPendingInvite(player)) {
            player.sendMessage(plugin.getMessage("no-pending-invite"));
            return;
        }

        if (plugin.getPartyManager().acceptInvite(player)) {
            player.sendMessage(AquaDungeons.colorize("&aYou joined the dungeon party!"));
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        }
    }

    private void handleDecline(Player player) {
        if (!plugin.getPartyManager().hasPendingInvite(player)) {
            player.sendMessage(plugin.getMessage("no-pending-invite"));
            return;
        }

        plugin.getPartyManager().declineInvite(player);
        player.sendMessage(AquaDungeons.colorize("&cYou declined the invitation."));
    }

    private void handleStart(Player player) {
        PartyManager.DungeonParty party = plugin.getPartyManager().getPartyByHost(player);
        if (party == null) {
            player.sendMessage(plugin.getMessage("not-host"));
            return;
        }

        if (party.isStarted()) {
            player.sendMessage(AquaDungeons.colorize("&cThe dungeon has already started!"));
            return;
        }

        // Check if all players have selected kits
        for (Player member : party.getOnlineMembers()) {
            if (party.getKit(member) == null) {
                party.setKit(member, "warrior"); // Default kit
            }
        }

        // Start countdown
        int countdown = plugin.getConfig().getInt("settings.countdown-seconds", 10);

        for (Player member : party.getOnlineMembers()) {
            member.sendMessage(AquaDungeons.colorize("&6&l⚔ DUNGEON STARTING! ⚔"));
        }

        startCountdown(party, countdown);
    }

    private void startCountdown(PartyManager.DungeonParty party, int seconds) {
        if (seconds <= 0) {
            plugin.getDungeonManager().startDungeon(party);
            return;
        }

        for (Player member : party.getOnlineMembers()) {
            String msg = plugin.getMessage("dungeon-starting").replace("%seconds%", String.valueOf(seconds));
            member.sendMessage(msg);
            member.playSound(member.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
        }

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!party.isStarted()) {
                startCountdown(party, seconds - 1);
            }
        }, 20L);
    }

    private void handleLeave(Player player) {
        if (!plugin.getPartyManager().isInParty(player)) {
            player.sendMessage(plugin.getMessage("not-in-party"));
            return;
        }

        DungeonSession session = plugin.getDungeonManager().getSession(player);
        if (session != null && session.isActive()) {
            player.sendMessage(AquaDungeons.colorize("&cYou cannot leave during an active dungeon!"));
            return;
        }

        plugin.getPartyManager().leaveParty(player);
        player.sendMessage(AquaDungeons.colorize("&cYou left the dungeon party."));
    }

    private void handleKick(Player player, String[] args) {
        PartyManager.DungeonParty party = plugin.getPartyManager().getPartyByHost(player);
        if (party == null) {
            player.sendMessage(plugin.getMessage("not-host"));
            return;
        }

        if (args.length < 2) {
            player.sendMessage(AquaDungeons.colorize("&cUsage: /dungeon kick <player>"));
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null || !party.isMember(target)) {
            player.sendMessage(AquaDungeons.colorize("&cThat player is not in your party!"));
            return;
        }

        plugin.getPartyManager().kickPlayer(player, target);
    }

    private void handleKit(Player player, String[] args) {
        PartyManager.DungeonParty party = plugin.getPartyManager().getParty(player);
        if (party == null) {
            player.sendMessage(plugin.getMessage("not-in-party"));
            return;
        }

        if (party.isStarted()) {
            player.sendMessage(AquaDungeons.colorize("&cCannot change kit after dungeon has started!"));
            return;
        }

        if (args.length < 2) {
            // Open kit GUI
            new KitSelectionGUI(plugin, player).open();
            return;
        }

        String kitName = args[1].toLowerCase();
        if (plugin.getKitManager().getKit(kitName) == null) {
            player.sendMessage(AquaDungeons.colorize("&cKit not found! Available: " +
                    String.join(", ", plugin.getKitManager().getKitNames())));
            return;
        }

        party.setKit(player, kitName);
        player.sendMessage(plugin.getMessage("kit-selected").replace("%kit%", kitName));
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_IRON, 1.0f, 1.0f);
    }

    private void handleDifficulty(Player player, String[] args) {
        PartyManager.DungeonParty party = plugin.getPartyManager().getPartyByHost(player);
        if (party == null) {
            player.sendMessage(plugin.getMessage("not-host"));
            return;
        }

        if (party.isStarted()) {
            player.sendMessage(AquaDungeons.colorize("&cCannot change difficulty after start!"));
            return;
        }

        if (args.length < 2) {
            new DifficultyGUI(plugin).open(player);
            return;
        }

        try {
            Difficulty diff = Difficulty.valueOf(args[1].toUpperCase());
            party.setDifficulty(diff);

            for (Player member : party.getOnlineMembers()) {
                member.sendMessage(AquaDungeons.colorize("&7Difficulty set to " + diff.getColoredName()));
            }
        } catch (IllegalArgumentException e) {
            player.sendMessage(AquaDungeons.colorize("&cInvalid difficulty! Use: EASY, NORMAL, HARD, EXTREME"));
        }
    }

    private void handleStats(Player player, String[] args) {
        Player target = player;
        if (args.length >= 2) {
            target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                player.sendMessage(plugin.getMessage("player-not-found"));
                return;
            }
        }

        new StatsGUI(plugin, player, target).open();
    }

    private void handlePartyInfo(Player player) {
        PartyManager.DungeonParty party = plugin.getPartyManager().getParty(player);
        if (party == null) {
            player.sendMessage(plugin.getMessage("not-in-party"));
            return;
        }

        player.sendMessage(AquaDungeons.colorize("&6&l⚔ Party Information ⚔"));
        player.sendMessage(AquaDungeons.colorize("&7Host: &e" + party.getHost().getName()));
        player.sendMessage(AquaDungeons.colorize("&7Difficulty: " + party.getDifficulty().getColoredName()));
        player.sendMessage(AquaDungeons.colorize("&7Members:"));

        for (Player member : party.getOnlineMembers()) {
            String kit = party.getKit(member);
            kit = kit != null ? kit : "Not selected";
            player.sendMessage(AquaDungeons.colorize("  &7- &e" + member.getName() + " &7[Kit: &a" + kit + "&7]"));
        }
    }

    private void sendHelp(Player player) {
        player.sendMessage(AquaDungeons.colorize("&6&l⚔ AquaDungeons Help ⚔"));
        player.sendMessage(AquaDungeons.colorize("&e/dungeon host &7- Create a dungeon party"));
        player.sendMessage(AquaDungeons.colorize("&e/dungeon invite <player> &7- Invite a player"));
        player.sendMessage(AquaDungeons.colorize("&e/dungeon accept &7- Accept an invitation"));
        player.sendMessage(AquaDungeons.colorize("&e/dungeon decline &7- Decline an invitation"));
        player.sendMessage(AquaDungeons.colorize("&e/dungeon kit [name] &7- Select your kit"));
        player.sendMessage(AquaDungeons.colorize("&e/dungeon difficulty [level] &7- Set difficulty"));
        player.sendMessage(AquaDungeons.colorize("&e/dungeon start &7- Start the dungeon"));
        player.sendMessage(AquaDungeons.colorize("&e/dungeon leave &7- Leave the party"));
        player.sendMessage(AquaDungeons.colorize("&e/dungeon kick <player> &7- Kick a player"));
        player.sendMessage(AquaDungeons.colorize("&e/dungeon party &7- View party info"));
        player.sendMessage(AquaDungeons.colorize("&e/dungeon stats [player] &7- View statistics"));
    }
}
