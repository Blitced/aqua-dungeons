package com.ylsoo.aquadungeons.listeners;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Listener for dungeon feature interactions.
 * A premium Ylsoo feature handler.
 */
public class FeatureListener implements Listener {

    private final AquaDungeons plugin;

    public FeatureListener(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.getFrom().getBlockX() == event.getTo().getBlockX() &&
                event.getFrom().getBlockY() == event.getTo().getBlockY() &&
                event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }

        Player player = event.getPlayer();
        DungeonSession session = plugin.getDungeonManager().getSession(player);
        if (session == null || !session.isActive())
            return;

        // Check for secret rooms
        plugin.getSecretRoomManager().checkForSecretRoom(player, event.getTo());

        // Check for traps
        plugin.getTrapManager().checkTrapTrigger(player, event.getTo());
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        DungeonSession session = plugin.getDungeonManager().getSession(player);
        if (session == null || !session.isActive())
            return;

        ItemStack item = event.getItem();
        if (item == null)
            return;

        // Check for power-up activation
        if (plugin.getPowerUpManager().isPowerUp(item)) {
            if (plugin.getPowerUpManager().activatePowerUp(player, item)) {
                event.setCancelled(true);
            }
        }
    }
}
