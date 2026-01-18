package com.ylsoo.aquadungeons.listeners;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.gui.DifficultyGUI;
import com.ylsoo.aquadungeons.gui.KitSelectionGUI;
import com.ylsoo.aquadungeons.gui.MainMenuGUI;
import com.ylsoo.aquadungeons.gui.ProfileGUI;
import com.ylsoo.aquadungeons.gui.ThemeSelectionGUI;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

/**
 * Handles player events in dungeons.
 * A premium Ylsoo player event system.
 */
public class PlayerListener implements Listener {

    private final AquaDungeons plugin;

    public PlayerListener(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player))
            return;
        if (event.getClickedInventory() == null)
            return;

        String title = event.getView().getTitle();

        // Main Menu GUI
        if (title.contains("AQUADUNGEONS")) {
            new MainMenuGUI(plugin).handleClick(event, player);
            return;
        }

        // Theme Selection GUI
        if (title.contains("SELECT DUNGEON THEME")) {
            new ThemeSelectionGUI(plugin).handleClick(event, player);
            return;
        }

        // Profile GUIs
        if (title.contains("YOUR PROFILE") || title.contains("ACHIEVEMENTS") || title.contains("LEADERBOARDS")) {
            new ProfileGUI(plugin).handleClick(event, player, title);
            return;
        }

        // Kit Selection GUI
        if (title.contains("SELECT YOUR KIT")) {
            new KitSelectionGUI(plugin).handleClick(event, player);
            return;
        }

        // Difficulty Selection GUI
        if (title.contains("SELECT DIFFICULTY")) {
            new DifficultyGUI(plugin).handleClick(event, player);
            return;
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        DungeonSession session = plugin.getDungeonManager().getSession(player);

        if (session != null && session.isActive()) {
            // Clear death message (optional, or customize it)
            event.setDeathMessage(null);

            // Keep inventory in dungeon
            event.setKeepInventory(true);
            event.getDrops().clear();
            event.setDroppedExp(0);

            // Handle death in dungeon manager
            plugin.getDungeonManager().handlePlayerDeath(player, session);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        DungeonSession session = plugin.getDungeonManager().getSession(player);

        if (session != null && session.isActive()) {
            // Respawn at dungeon spawn
            event.setRespawnLocation(session.getSpawnPoint());
        }
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        // Check if player is in a party
        if (plugin.getPartyManager().isInParty(player)) {
            DungeonSession session = plugin.getDungeonManager().getSession(player);

            if (session != null && session.isActive()) {
                // Player left during dungeon - treat as death
                plugin.getDungeonManager().handlePlayerDeath(player, session);

                // Notify other players
                for (Player member : session.getParty().getOnlineMembers()) {
                    if (!member.equals(player)) {
                        member.sendMessage(
                                AquaDungeons.colorize("&c" + player.getName() + " &7disconnected from the dungeon!"));
                    }
                }
            } else {
                // Leave party if not in active dungeon
                plugin.getPartyManager().leaveParty(player);
            }
        }

        // Remove scoreboard
        plugin.getScoreboardManager().removeDungeonScoreboard(player);
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Check if player was in a dungeon (reconnect handling)
        if (plugin.getWorldManager().isDungeonWorld(player.getWorld().getName())) {
            // Teleport to spawn
            player.teleport(player.getWorld().getSpawnLocation());
        }
    }
}
