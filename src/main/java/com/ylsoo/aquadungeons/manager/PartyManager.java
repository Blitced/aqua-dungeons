package com.ylsoo.aquadungeons.manager;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.dungeon.Difficulty;
import com.ylsoo.aquadungeons.theme.DungeonTheme;
import org.bukkit.entity.Player;

import java.util.*;

/**
 * Manages dungeon parties including invitations and player groups.
 * A premium Ylsoo party system.
 */
public class PartyManager {

    private final AquaDungeons plugin;
    private final Map<UUID, DungeonParty> parties; // hostUUID -> party
    private final Map<UUID, UUID> playerToParty; // playerUUID -> hostUUID
    private final Map<UUID, PartyInvite> pendingInvites; // invitedPlayer -> invite

    public PartyManager(AquaDungeons plugin) {
        this.plugin = plugin;
        this.parties = new HashMap<>();
        this.playerToParty = new HashMap<>();
        this.pendingInvites = new HashMap<>();
    }

    public DungeonParty createParty(Player host) {
        if (isInParty(host)) {
            return null;
        }

        DungeonParty party = new DungeonParty(host);
        parties.put(host.getUniqueId(), party);
        playerToParty.put(host.getUniqueId(), host.getUniqueId());
        return party;
    }

    public boolean invitePlayer(Player host, Player invitee) {
        DungeonParty party = getPartyByHost(host);
        if (party == null) {
            return false;
        }

        if (isInParty(invitee)) {
            host.sendMessage(plugin.getMessage("already-in-party").replace("%player%", invitee.getName()));
            return false;
        }

        int maxSize = plugin.getConfig().getInt("settings.max-party-size", 4);
        if (party.getMembers().size() >= maxSize) {
            host.sendMessage(plugin.getMessage("party-full"));
            return false;
        }

        // Remove any existing invite for this player
        pendingInvites.remove(invitee.getUniqueId());

        PartyInvite invite = new PartyInvite(host, invitee, party);
        pendingInvites.put(invitee.getUniqueId(), invite);

        // Schedule invite expiration (60 seconds)
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            PartyInvite pending = pendingInvites.get(invitee.getUniqueId());
            if (pending != null && pending.equals(invite)) {
                pendingInvites.remove(invitee.getUniqueId());
                if (host.isOnline()) {
                    host.sendMessage(plugin.getMessage("invite-expired").replace("%player%", invitee.getName()));
                }
            }
        }, 1200L); // 60 seconds

        return true;
    }

    public boolean acceptInvite(Player player) {
        PartyInvite invite = pendingInvites.remove(player.getUniqueId());
        if (invite == null) {
            return false;
        }

        DungeonParty party = invite.getParty();
        int maxSize = plugin.getConfig().getInt("settings.max-party-size", 4);

        if (party.getMembers().size() >= maxSize) {
            player.sendMessage(plugin.getMessage("party-full"));
            return false;
        }

        party.addMember(player);
        playerToParty.put(player.getUniqueId(), party.getHost().getUniqueId());

        // Notify party members
        for (Player member : party.getOnlineMembers()) {
            member.sendMessage(plugin.getMessage("invite-accepted").replace("%player%", player.getName()));
        }

        return true;
    }

    public boolean declineInvite(Player player) {
        PartyInvite invite = pendingInvites.remove(player.getUniqueId());
        if (invite == null) {
            return false;
        }

        Player host = invite.getHost();
        if (host.isOnline()) {
            host.sendMessage(plugin.getMessage("invite-declined").replace("%player%", player.getName()));
        }

        return true;
    }

    public void leaveParty(Player player) {
        UUID hostUUID = playerToParty.remove(player.getUniqueId());
        if (hostUUID == null) {
            return;
        }

        DungeonParty party = parties.get(hostUUID);
        if (party == null) {
            return;
        }

        if (party.getHost().getUniqueId().equals(player.getUniqueId())) {
            // Host is leaving, disband party
            disbandParty(party);
        } else {
            party.removeMember(player);
            for (Player member : party.getOnlineMembers()) {
                member.sendMessage(AquaDungeons.colorize("&e" + player.getName() + " &7left the party."));
            }
        }
    }

    public void kickPlayer(Player host, Player target) {
        DungeonParty party = getPartyByHost(host);
        if (party == null || !party.isMember(target)) {
            return;
        }

        playerToParty.remove(target.getUniqueId());
        party.removeMember(target);

        target.sendMessage(AquaDungeons.colorize("&cYou have been kicked from the dungeon party!"));
        for (Player member : party.getOnlineMembers()) {
            member.sendMessage(AquaDungeons.colorize("&e" + target.getName() + " &7was kicked from the party."));
        }
    }

    public void disbandParty(DungeonParty party) {
        for (Player member : party.getOnlineMembers()) {
            playerToParty.remove(member.getUniqueId());
            member.sendMessage(AquaDungeons.colorize("&cThe dungeon party has been disbanded."));
        }
        parties.remove(party.getHost().getUniqueId());
    }

    public boolean isInParty(Player player) {
        return playerToParty.containsKey(player.getUniqueId());
    }

    public DungeonParty getParty(Player player) {
        UUID hostUUID = playerToParty.get(player.getUniqueId());
        if (hostUUID == null) {
            return null;
        }
        return parties.get(hostUUID);
    }

    public DungeonParty getPartyByHost(Player host) {
        return parties.get(host.getUniqueId());
    }

    public boolean hasPendingInvite(Player player) {
        return pendingInvites.containsKey(player.getUniqueId());
    }

    public PartyInvite getPendingInvite(Player player) {
        return pendingInvites.get(player.getUniqueId());
    }

    public void removeParty(DungeonParty party) {
        for (Player member : party.getOnlineMembers()) {
            playerToParty.remove(member.getUniqueId());
        }
        parties.remove(party.getHost().getUniqueId());
    }

    // Inner class for party invites
    public static class PartyInvite {
        private final Player host;
        private final Player invitee;
        private final DungeonParty party;
        private final long timestamp;

        public PartyInvite(Player host, Player invitee, DungeonParty party) {
            this.host = host;
            this.invitee = invitee;
            this.party = party;
            this.timestamp = System.currentTimeMillis();
        }

        public Player getHost() {
            return host;
        }

        public Player getInvitee() {
            return invitee;
        }

        public DungeonParty getParty() {
            return party;
        }

        public long getTimestamp() {
            return timestamp;
        }
    }

    // Inner class for dungeon party
    public static class DungeonParty {
        private final Player host;
        private final List<UUID> members;
        private final Map<UUID, String> selectedKits;
        private Difficulty difficulty;
        private DungeonTheme selectedTheme;
        private boolean started;

        public DungeonParty(Player host) {
            this.host = host;
            this.members = new ArrayList<>();
            this.members.add(host.getUniqueId());
            this.selectedKits = new HashMap<>();
            this.difficulty = Difficulty.NORMAL;
            this.selectedTheme = DungeonTheme.ANCIENT_RUINS; // Default theme
            this.started = false;
        }

        public Player getHost() {
            return host;
        }

        public List<UUID> getMembers() {
            return members;
        }

        public void addMember(Player player) {
            if (!members.contains(player.getUniqueId())) {
                members.add(player.getUniqueId());
            }
        }

        public void removeMember(Player player) {
            members.remove(player.getUniqueId());
        }

        public boolean isMember(Player player) {
            return members.contains(player.getUniqueId());
        }

        public List<Player> getOnlineMembers() {
            List<Player> online = new ArrayList<>();
            for (UUID uuid : members) {
                Player player = org.bukkit.Bukkit.getPlayer(uuid);
                if (player != null && player.isOnline()) {
                    online.add(player);
                }
            }
            return online;
        }

        public void setKit(Player player, String kit) {
            selectedKits.put(player.getUniqueId(), kit);
        }

        public String getKit(Player player) {
            return selectedKits.get(player.getUniqueId());
        }

        public Map<UUID, String> getSelectedKits() {
            return selectedKits;
        }

        public Difficulty getDifficulty() {
            return difficulty;
        }

        public void setDifficulty(Difficulty difficulty) {
            this.difficulty = difficulty;
        }

        public boolean isStarted() {
            return started;
        }

        public void setStarted(boolean started) {
            this.started = started;
        }

        public DungeonTheme getSelectedTheme() {
            return selectedTheme;
        }

        public void setSelectedTheme(DungeonTheme theme) {
            this.selectedTheme = theme;
        }
    }
}
