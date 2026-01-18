package com.ylsoo.aquadungeons.listeners;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;

/**
 * Handles dungeon-specific events like mob kills and damage.
 * A premium Ylsoo dungeon event system.
 */
public class DungeonListener implements Listener {

    private final AquaDungeons plugin;

    public DungeonListener(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();

        // Check if it's a dungeon mob
        if (!entity.getScoreboardTags().contains("dungeon_mob") &&
                !entity.getScoreboardTags().contains("dungeon_boss")) {
            return;
        }

        // Find the session
        String worldName = entity.getWorld().getName();
        DungeonSession session = plugin.getDungeonManager().getSessionByWorld(worldName);
        if (session == null || !session.isActive()) {
            return;
        }

        // Find the killer
        Player killer = entity.getKiller();
        if (killer == null) {
            // Check for indirect damage
            if (entity.getLastDamageCause() instanceof EntityDamageByEntityEvent damageEvent) {
                Entity damager = damageEvent.getDamager();
                if (damager instanceof Player p) {
                    killer = p;
                }
            }
        }

        if (killer != null && session.getParty().isMember(killer)) {
            plugin.getDungeonManager().handleMobKill(killer, entity, session);
        }

        // Clear drops for dungeon mobs to prevent clutter
        event.getDrops().clear();
        event.setDroppedExp(0);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        // Apply difficulty damage multiplier
        Entity damager = event.getDamager();
        Entity victim = event.getEntity();

        // Check if attacker is dungeon mob
        if (damager instanceof LivingEntity livingDamager) {
            if (livingDamager.getScoreboardTags().contains("dungeon_mob") ||
                    livingDamager.getScoreboardTags().contains("dungeon_boss")) {

                // Find session from tag
                for (String tag : livingDamager.getScoreboardTags()) {
                    if (tag.startsWith("session_")) {
                        String sessionId = tag.substring(8);
                        for (DungeonSession session : plugin.getDungeonManager().getActiveSessions()) {
                            if (session.getSessionId().equals(sessionId)) {
                                double multiplier = session.getParty().getDifficulty().getDamageMultiplier();
                                event.setDamage(event.getDamage() * multiplier);
                                break;
                            }
                        }
                        break;
                    }
                }
            }
        }

        // Prevent friendly fire in dungeons
        if (damager instanceof Player attacker && victim instanceof Player target) {
            DungeonSession attackerSession = plugin.getDungeonManager().getSession(attacker);
            DungeonSession targetSession = plugin.getDungeonManager().getSession(target);

            if (attackerSession != null && attackerSession.equals(targetSession)) {
                event.setCancelled(true);
            }
        }
    }
}
