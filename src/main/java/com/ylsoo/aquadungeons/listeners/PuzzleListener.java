package com.ylsoo.aquadungeons.listeners;

import com.ylsoo.aquadungeons.AquaDungeons;
import com.ylsoo.aquadungeons.dungeon.DungeonRoom;
import com.ylsoo.aquadungeons.dungeon.PuzzleType;
import com.ylsoo.aquadungeons.dungeon.RoomType;
import com.ylsoo.aquadungeons.manager.DungeonSession;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;

/**
 * Handles puzzle interactions in dungeons.
 * A premium Ylsoo puzzle system.
 */
public class PuzzleListener implements Listener {

    private final AquaDungeons plugin;

    public PuzzleListener(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        DungeonSession session = plugin.getDungeonManager().getSession(player);

        if (session == null || !session.isActive()) {
            return;
        }

        Block block = event.getClickedBlock();
        if (block == null)
            return;

        Location blockLoc = block.getLocation();

        // Find the room this block is in
        DungeonRoom room = findRoomForLocation(session, blockLoc);
        if (room == null || room.getType() != RoomType.PUZZLE) {
            return;
        }

        if (room.isPuzzleSolved()) {
            return;
        }

        Material blockType = block.getType();
        PuzzleType puzzleType = room.getPuzzleType();

        // Handle different puzzle types
        switch (puzzleType) {
            case LEVER_COMBINATION -> handleLeverPuzzle(player, block, room, session);
            case FIND_BUTTON -> handleButtonPuzzle(player, block, room, session);
            default -> {
            }
        }
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onPlayerMove(PlayerMoveEvent event) {
        // Only check if block position changed
        if (event.getFrom().getBlockX() == event.getTo().getBlockX() &&
                event.getFrom().getBlockY() == event.getTo().getBlockY() &&
                event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }

        Player player = event.getPlayer();
        DungeonSession session = plugin.getDungeonManager().getSession(player);

        if (session == null || !session.isActive()) {
            return;
        }

        Location playerLoc = event.getTo();
        Block below = playerLoc.clone().subtract(0, 1, 0).getBlock();

        // Check for pressure plates (for puzzles)
        if (below.getType() == Material.STONE_PRESSURE_PLATE ||
                below.getType() == Material.LIGHT_WEIGHTED_PRESSURE_PLATE) {

            handlePressurePlate(player, below, session);
        }

        // Check for treasure trigger
        Location treasureLoc = session.getTreasureLocation();
        if (treasureLoc != null) {
            double distance = playerLoc.distance(treasureLoc);
            if (distance < 2.0) {
                // Check room treasure trigger
                for (DungeonRoom room : session.getRooms()) {
                    if (room.getType() == RoomType.TREASURE && room.getTreasureTrigger() != null) {
                        if (playerLoc.distance(room.getTreasureTrigger()) < 1.5) {
                            plugin.getDungeonManager().handleTreasureFound(player, session);
                            return;
                        }
                    }
                }
            }
        }
    }

    private void handlePressurePlate(Player player, Block plate, DungeonSession session) {
        Location plateLoc = plate.getLocation();
        DungeonRoom room = findRoomForLocation(session, plateLoc);

        if (room == null)
            return;

        // Puzzle room pressure plate sequence
        if (room.getType() == RoomType.PUZZLE &&
                room.getPuzzleType() == PuzzleType.PRESSURE_PLATE_SEQUENCE &&
                !room.isPuzzleSolved()) {

            handleSequencePuzzle(player, plate, room, session);
        }

        // Parkour puzzle completion
        if (room.getType() == RoomType.PUZZLE &&
                room.getPuzzleType() == PuzzleType.PARKOUR_CHALLENGE &&
                !room.isPuzzleSolved()) {

            // Check if on goal platform (diamond block below pressure plate)
            Block belowPlate = plate.getRelative(0, -1, 0);
            if (belowPlate.getType() == Material.DIAMOND_BLOCK) {
                solvePuzzle(player, room, session);
            }
        }

        // Treasure room trigger
        if (room.getType() == RoomType.TREASURE && plate.getType() == Material.LIGHT_WEIGHTED_PRESSURE_PLATE) {
            plugin.getDungeonManager().handleTreasureFound(player, session);
        }
    }

    private void handleSequencePuzzle(Player player, Block plate, DungeonRoom room, DungeonSession session) {
        // Calculate plate index based on position
        int plateX = plate.getX() - room.getX();
        int expectedIndex = room.getCurrentSequenceIndex();
        int[] sequence = room.getPuzzleSequence();

        if (sequence == null || expectedIndex >= sequence.length) {
            return;
        }

        // Simple sequence check - plates are in order
        if (plateX == sequence[expectedIndex] + room.getX() + room.getWidth() / 2 - 2 + expectedIndex * 2) {
            room.incrementSequenceIndex();
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 1.0f, 1.0f + expectedIndex * 0.2f);

            if (room.getCurrentSequenceIndex() >= sequence.length) {
                solvePuzzle(player, room, session);
            }
        } else {
            // Wrong plate - reset
            room.resetSequenceIndex();
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendMessage(AquaDungeons.colorize("&cWrong sequence! Try again."));
        }
    }

    private void handleLeverPuzzle(Player player, Block block, DungeonRoom room, DungeonSession session) {
        if (block.getType() != Material.LEVER) {
            return;
        }

        // Check lever combination after a delay
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (checkLeverCombination(room, session)) {
                solvePuzzle(player, room, session);
            }
        }, 2L);
    }

    private boolean checkLeverCombination(DungeonRoom room, DungeonSession session) {
        // Simple implementation - check if correct levers are activated
        // In a real implementation, you'd track lever states
        return false; // Placeholder - would need to track lever states
    }

    private void handleButtonPuzzle(Player player, Block block, DungeonRoom room, DungeonSession session) {
        if (block.getType() != Material.STONE_BUTTON) {
            return;
        }

        Location buttonLoc = room.getHiddenButtonLocation();
        if (buttonLoc != null && block.getLocation().equals(buttonLoc)) {
            solvePuzzle(player, room, session);
        }
    }

    private void solvePuzzle(Player player, DungeonRoom room, DungeonSession session) {
        room.setPuzzleSolved(true);
        room.setCleared(true);
        session.incrementClearedRooms();

        // Notify all players
        for (Player member : session.getParty().getOnlineMembers()) {
            member.sendMessage(AquaDungeons.colorize("&a&l✓ PUZZLE SOLVED!"));
            member.playSound(member.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.5f);
        }

        // Open doors (if any iron doors exist)
        // In full implementation, would track and open specific doors
    }

    private DungeonRoom findRoomForLocation(DungeonSession session, Location location) {
        for (DungeonRoom room : session.getRooms()) {
            if (room.containsLocation(location)) {
                return room;
            }
        }
        return null;
    }
}
