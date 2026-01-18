package com.ylsoo.aquadungeons.dungeon;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

import java.util.*;

/**
 * Procedural dungeon generator that creates rooms, corridors,
 * puzzles, mob spawners, and the treasure room.
 * A premium Ylsoo algorithm for dungeon generation.
 */
public class DungeonGenerator {

    private static final int ROOM_WIDTH = 15;
    private static final int ROOM_HEIGHT = 8;
    private static final int ROOM_LENGTH = 15;
    private static final int CORRIDOR_LENGTH = 5;

    private final World world;
    private final Random random;
    private final List<DungeonRoom> rooms;
    private final Map<Location, DungeonRoom> roomMap;
    private Location spawnPoint;
    private Location treasureLocation;
    private Location bossRoomLocation;

    public DungeonGenerator(World world) {
        this.world = world;
        this.random = new Random();
        this.rooms = new ArrayList<>();
        this.roomMap = new HashMap<>();
    }

    public void generate(int roomCount) {
        // Clear the spawn area first
        clearArea(0, 60, 0, 50, 30, 50);

        // Generate entrance room
        DungeonRoom entrance = createRoom(0, 64, 0, RoomType.ENTRANCE);
        rooms.add(entrance);
        spawnPoint = new Location(world, 7, 65, 7);

        // Generate connected rooms
        generateConnectedRooms(entrance, roomCount - 2); // -2 for entrance and treasure

        // Generate treasure room at the end
        DungeonRoom lastRoom = rooms.get(rooms.size() - 1);
        DungeonRoom treasureRoom = createAdjacentRoom(lastRoom, RoomType.TREASURE);
        if (treasureRoom != null) {
            rooms.add(treasureRoom);
            treasureLocation = new Location(world,
                    treasureRoom.getX() + ROOM_WIDTH / 2,
                    treasureRoom.getY() + 1,
                    treasureRoom.getZ() + ROOM_LENGTH / 2);
        }

        // Generate boss room before treasure
        if (rooms.size() >= 3) {
            DungeonRoom bossRoom = rooms.get(rooms.size() - 2);
            bossRoom.setType(RoomType.BOSS);
            buildRoom(bossRoom);
            bossRoomLocation = new Location(world,
                    bossRoom.getX() + ROOM_WIDTH / 2,
                    bossRoom.getY() + 1,
                    bossRoom.getZ() + ROOM_LENGTH / 2);
        }

        // Build all rooms
        for (DungeonRoom room : rooms) {
            buildRoom(room);
        }

        // Add decorations and features
        populateRooms();
    }

    private void generateConnectedRooms(DungeonRoom startRoom, int count) {
        Queue<DungeonRoom> queue = new LinkedList<>();
        queue.add(startRoom);

        int generated = 0;
        while (!queue.isEmpty() && generated < count) {
            DungeonRoom current = queue.poll();

            // Try to create 1-3 adjacent rooms
            int branches = random.nextInt(3) + 1;
            for (int i = 0; i < branches && generated < count; i++) {
                RoomType type = getRandomRoomType();
                DungeonRoom newRoom = createAdjacentRoom(current, type);
                if (newRoom != null) {
                    rooms.add(newRoom);
                    queue.add(newRoom);
                    generated++;
                }
            }
        }
    }

    private RoomType getRandomRoomType() {
        int roll = random.nextInt(100);
        if (roll < 40)
            return RoomType.COMBAT;
        if (roll < 65)
            return RoomType.PUZZLE;
        if (roll < 85)
            return RoomType.LOOT;
        return RoomType.TRAP;
    }

    private DungeonRoom createAdjacentRoom(DungeonRoom from, RoomType type) {
        List<BlockFace> directions = new ArrayList<>(Arrays.asList(
                BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST));
        Collections.shuffle(directions, random);

        for (BlockFace direction : directions) {
            int newX = from.getX();
            int newZ = from.getZ();

            switch (direction) {
                case NORTH -> newZ -= (ROOM_LENGTH + CORRIDOR_LENGTH);
                case SOUTH -> newZ += (ROOM_LENGTH + CORRIDOR_LENGTH);
                case EAST -> newX += (ROOM_WIDTH + CORRIDOR_LENGTH);
                case WEST -> newX -= (ROOM_WIDTH + CORRIDOR_LENGTH);
            }

            // Check if space is available
            Location checkLoc = new Location(world, newX, from.getY(), newZ);
            if (!isSpaceOccupied(checkLoc)) {
                DungeonRoom newRoom = createRoom(newX, from.getY(), newZ, type);
                newRoom.setConnectedFrom(from, direction);
                from.addConnection(newRoom, direction);

                // Build corridor
                buildCorridor(from, newRoom, direction);

                return newRoom;
            }
        }
        return null;
    }

    private boolean isSpaceOccupied(Location loc) {
        for (DungeonRoom room : rooms) {
            if (Math.abs(room.getX() - loc.getBlockX()) < ROOM_WIDTH + CORRIDOR_LENGTH &&
                    Math.abs(room.getZ() - loc.getBlockZ()) < ROOM_LENGTH + CORRIDOR_LENGTH) {
                return true;
            }
        }
        return false;
    }

    private DungeonRoom createRoom(int x, int y, int z, RoomType type) {
        return new DungeonRoom(x, y, z, ROOM_WIDTH, ROOM_HEIGHT, ROOM_LENGTH, type);
    }

    private void buildRoom(DungeonRoom room) {
        int x = room.getX();
        int y = room.getY();
        int z = room.getZ();
        int width = room.getWidth();
        int height = room.getHeight();
        int length = room.getLength();

        Material wall = getWallMaterial(room.getType());
        Material floor = getFloorMaterial(room.getType());
        Material ceiling = Material.STONE_BRICKS;

        // Build floor
        for (int dx = 0; dx < width; dx++) {
            for (int dz = 0; dz < length; dz++) {
                setBlock(x + dx, y, z + dz, floor);
            }
        }

        // Build walls
        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx < width; dx++) {
                // Front and back walls
                if (!room.hasConnectionAt(BlockFace.NORTH) || dx < 5 || dx > 9) {
                    setBlock(x + dx, y + dy, z, wall);
                }
                if (!room.hasConnectionAt(BlockFace.SOUTH) || dx < 5 || dx > 9) {
                    setBlock(x + dx, y + dy, z + length - 1, wall);
                }
            }
            for (int dz = 0; dz < length; dz++) {
                // Left and right walls
                if (!room.hasConnectionAt(BlockFace.WEST) || dz < 5 || dz > 9) {
                    setBlock(x, y + dy, z + dz, wall);
                }
                if (!room.hasConnectionAt(BlockFace.EAST) || dz < 5 || dz > 9) {
                    setBlock(x + width - 1, y + dy, z + dz, wall);
                }
            }
        }

        // Build ceiling
        for (int dx = 0; dx < width; dx++) {
            for (int dz = 0; dz < length; dz++) {
                setBlock(x + dx, y + height + 1, z + dz, ceiling);
            }
        }

        // Add room-specific features
        addRoomFeatures(room);
    }

    private void addRoomFeatures(DungeonRoom room) {
        switch (room.getType()) {
            case ENTRANCE -> buildEntranceRoom(room);
            case COMBAT -> buildCombatRoom(room);
            case PUZZLE -> buildPuzzleRoom(room);
            case LOOT -> buildLootRoom(room);
            case TRAP -> buildTrapRoom(room);
            case BOSS -> buildBossRoom(room);
            case TREASURE -> buildTreasureRoom(room);
        }

        // Add lighting
        addLighting(room);

        // Add universal decorations
        addRoomDecorations(room);
    }

    private void addRoomDecorations(DungeonRoom room) {
        int x = room.getX();
        int y = room.getY();
        int z = room.getZ();
        int width = ROOM_WIDTH;
        int length = ROOM_LENGTH;

        // Add corner pillars
        buildPillar(x + 2, y, z + 2, 5);
        buildPillar(x + width - 3, y, z + 2, 5);
        buildPillar(x + 2, y, z + length - 3, 5);
        buildPillar(x + width - 3, y, z + length - 3, 5);

        // Add cobwebs in random spots
        if (random.nextInt(100) < 40) {
            setBlock(x + 1, y + ROOM_HEIGHT - 1, z + 1, Material.COBWEB);
        }
        if (random.nextInt(100) < 40) {
            setBlock(x + width - 2, y + ROOM_HEIGHT - 1, z + length - 2, Material.COBWEB);
        }

        // Add wall decorations (chains, lanterns)
        if (room.getType() != RoomType.ENTRANCE) {
            // Wall chains
            for (int i = 0; i < 4; i++) {
                int wx = x + 3 + random.nextInt(9);
                int wz = z + 3 + random.nextInt(9);
                if (random.nextBoolean()) {
                    setBlock(x + 1, y + 3, wz, Material.CHAIN);
                } else {
                    setBlock(wx, y + 3, z + 1, Material.CHAIN);
                }
            }
        }

        // Add floor debris/variation
        for (int i = 0; i < 5; i++) {
            int dx = 3 + random.nextInt(9);
            int dz = 3 + random.nextInt(9);
            Material debris = switch (random.nextInt(5)) {
                case 0 -> Material.CRACKED_STONE_BRICKS;
                case 1 -> Material.MOSSY_STONE_BRICKS;
                case 2 -> Material.COBBLESTONE;
                default -> Material.STONE_BRICKS;
            };
            setBlock(x + dx, y, z + dz, debris);
        }

        // Add barrels/crates for atmosphere (not in all rooms)
        if (room.getType() == RoomType.COMBAT || room.getType() == RoomType.LOOT) {
            int barrelCount = 1 + random.nextInt(3);
            for (int i = 0; i < barrelCount; i++) {
                int bx = x + 2 + random.nextInt(11);
                int bz = z + 2 + random.nextInt(11);
                setBlock(bx, y + 1, bz, Material.BARREL);
            }
        }
    }

    private void buildPillar(int x, int y, int z, int height) {
        for (int h = 0; h < height; h++) {
            setBlock(x, y + h + 1, z, Material.STONE_BRICK_WALL);
        }
        setBlock(x, y + height + 1, z, Material.LANTERN);
    }

    private void buildEntranceRoom(DungeonRoom room) {
        int cx = room.getX() + ROOM_WIDTH / 2;
        int cy = room.getY() + 1;
        int cz = room.getZ() + ROOM_LENGTH / 2;

        // Add beacon-like structure
        setBlock(cx, cy, cz, Material.GLOWSTONE);
        setBlock(cx - 1, cy, cz, Material.GOLD_BLOCK);
        setBlock(cx + 1, cy, cz, Material.GOLD_BLOCK);
        setBlock(cx, cy, cz - 1, Material.GOLD_BLOCK);
        setBlock(cx, cy, cz + 1, Material.GOLD_BLOCK);
    }

    private void buildCombatRoom(DungeonRoom room) {
        int x = room.getX();
        int y = room.getY();
        int z = room.getZ();
        int cx = x + ROOM_WIDTH / 2;
        int cz = z + ROOM_LENGTH / 2;

        // Create cover positions (stone barriers)
        int[][] coverPositions = {
                { cx - 3, cz - 3 }, { cx + 3, cz - 3 },
                { cx - 3, cz + 3 }, { cx + 3, cz + 3 },
                { cx, cz - 4 }, { cx, cz + 4 }
        };

        for (int[] pos : coverPositions) {
            setBlock(pos[0], y + 1, pos[1], Material.COBBLESTONE_WALL);
            setBlock(pos[0], y + 2, pos[1], Material.COBBLESTONE_WALL);
        }

        // Weapon racks on walls
        setBlock(x + 2, y + 2, z + ROOM_LENGTH / 2, Material.ARMOR_STAND);
        setBlock(x + ROOM_WIDTH - 3, y + 2, z + ROOM_LENGTH / 2, Material.ARMOR_STAND);

        // Skull decorations
        if (random.nextBoolean()) {
            setBlock(x + 3, y + 1, z + 2, Material.SKELETON_SKULL);
        }
        if (random.nextBoolean()) {
            setBlock(x + ROOM_WIDTH - 4, y + 1, z + ROOM_LENGTH - 3, Material.SKELETON_SKULL);
        }

        // Blood-like red carpet patches
        for (int i = 0; i < 3; i++) {
            int rx = x + 3 + random.nextInt(9);
            int rz = z + 3 + random.nextInt(9);
            setBlock(rx, y + 1, rz, Material.RED_CARPET);
        }

        room.setMobSpawnCount(3 + random.nextInt(4));
    }

    private void buildPuzzleRoom(DungeonRoom room) {
        int x = room.getX();
        int y = room.getY();
        int z = room.getZ();
        int cx = x + ROOM_WIDTH / 2;
        int cz = z + ROOM_LENGTH / 2;

        PuzzleType puzzleType = PuzzleType.values()[random.nextInt(PuzzleType.values().length)];
        room.setPuzzleType(puzzleType);

        switch (puzzleType) {
            case PRESSURE_PLATE_SEQUENCE -> {
                // Create pressure plate puzzle
                int[] sequence = new int[4];
                for (int i = 0; i < 4; i++) {
                    sequence[i] = random.nextInt(4);
                    int px = cx - 2 + (i * 2);
                    setBlock(px, y + 1, cz, Material.STONE_PRESSURE_PLATE);

                    // Mark the correct sequence with subtle hints
                    if (i == 0) {
                        setBlock(px, y, cz, Material.GOLD_BLOCK);
                    }
                }
                room.setPuzzleSequence(sequence);
            }
            case LEVER_COMBINATION -> {
                // Create lever puzzle
                for (int i = 0; i < 4; i++) {
                    int lx = x + 3 + (i * 3);
                    setBlock(lx, y + 2, z + 1, Material.LEVER);
                }
                room.setPuzzleSequence(new int[] { 1, 0, 1, 0 }); // Correct combination
            }
            case FIND_BUTTON -> {
                // Hidden button puzzle
                int bx = x + 2 + random.nextInt(11);
                int bz = z + 2 + random.nextInt(11);
                int by = y + 1 + random.nextInt(3);
                setBlock(bx, by, bz, Material.STONE_BUTTON);
                room.setHiddenButtonLocation(new Location(world, bx, by, bz));
            }
            case PARKOUR_CHALLENGE -> {
                // Create parkour platforms
                for (int i = 0; i < 6; i++) {
                    int px = x + 2 + random.nextInt(11);
                    int pz = z + 2 + random.nextInt(11);
                    int py = y + 2 + i;
                    setBlock(px, py, pz, Material.QUARTZ_BLOCK);
                }
                // Goal platform
                setBlock(cx, y + 8, cz, Material.DIAMOND_BLOCK);
                setBlock(cx, y + 9, cz, Material.STONE_PRESSURE_PLATE);
            }
            case MOB_CLEAR -> {
                // Just spawn more mobs
                room.setMobSpawnCount(5 + random.nextInt(3));
                room.setRequiresClear(true);
            }
        }

        // Add iron door that opens when puzzle is solved
        setBlock(x + ROOM_WIDTH / 2, y + 1, z + ROOM_LENGTH - 1, Material.IRON_DOOR);
        setBlock(x + ROOM_WIDTH / 2, y + 2, z + ROOM_LENGTH - 1, Material.IRON_DOOR);
    }

    private void buildLootRoom(DungeonRoom room) {
        int x = room.getX();
        int y = room.getY();
        int z = room.getZ();
        int cx = x + ROOM_WIDTH / 2;
        int cz = z + ROOM_LENGTH / 2;

        // Central display pedestal
        setBlock(cx, y + 1, cz, Material.CHISELED_STONE_BRICKS);
        setBlock(cx, y + 2, cz, Material.BREWING_STAND);

        // Surrounding chests
        int[][] chestPositions = {
                { cx - 3, cz }, { cx + 3, cz },
                { cx, cz - 3 }, { cx, cz + 3 }
        };
        for (int[] pos : chestPositions) {
            setBlock(pos[0], y + 1, pos[1], Material.CHEST);
            room.addChestLocation(new Location(world, pos[0], y + 1, pos[1]));
        }

        // Bookshelves along walls
        for (int i = -2; i <= 2; i++) {
            setBlock(x + 2, y + 1, cz + i, Material.BOOKSHELF);
            setBlock(x + 2, y + 2, cz + i, Material.BOOKSHELF);
            setBlock(x + ROOM_WIDTH - 3, y + 1, cz + i, Material.BOOKSHELF);
            setBlock(x + ROOM_WIDTH - 3, y + 2, cz + i, Material.BOOKSHELF);
        }

        // Decorative items
        setBlock(x + 4, y + 1, z + 3, Material.FLOWER_POT);
        setBlock(x + ROOM_WIDTH - 5, y + 1, z + 3, Material.FLOWER_POT);

        // Carpet path
        for (int i = -2; i <= 2; i++) {
            setBlock(cx + i, y + 1, z + 2, Material.BLUE_CARPET);
            setBlock(cx + i, y + 1, z + ROOM_LENGTH - 3, Material.BLUE_CARPET);
        }
    }

    private void buildTrapRoom(DungeonRoom room) {
        int x = room.getX();
        int y = room.getY();
        int z = room.getZ();

        // Dispenser traps in walls
        for (int i = 0; i < 4; i++) {
            int tx;
            int tz;
            if (random.nextBoolean()) {
                tx = random.nextBoolean() ? x + 1 : x + ROOM_WIDTH - 2;
                tz = z + 3 + random.nextInt(9);
            } else {
                tx = x + 3 + random.nextInt(9);
                tz = random.nextBoolean() ? z + 1 : z + ROOM_LENGTH - 2;
            }
            setBlock(tx, y + 2, tz, Material.DISPENSER);
            room.addTrapLocation(new Location(world, tx, y + 2, tz));
        }

        // Trip wires
        setBlock(x + ROOM_WIDTH / 2, y + 1, z + 3, Material.TRIPWIRE_HOOK);
        setBlock(x + ROOM_WIDTH / 2, y + 1, z + ROOM_LENGTH - 4, Material.TRIPWIRE_HOOK);
    }

    private void buildBossRoom(DungeonRoom room) {
        int x = room.getX();
        int y = room.getY();
        int z = room.getZ();
        int cx = x + ROOM_WIDTH / 2;
        int cz = z + ROOM_LENGTH / 2;

        // Create arena
        setBlock(cx, y, cz, Material.OBSIDIAN);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                    setBlock(cx + dx, y + 1, cz + dz, Material.SOUL_LANTERN);
                }
            }
        }

        // Pillars
        int[][] pillars = { { 3, 3 }, { 3, 11 }, { 11, 3 }, { 11, 11 } };
        for (int[] pillar : pillars) {
            for (int dy = 1; dy <= ROOM_HEIGHT - 1; dy++) {
                setBlock(x + pillar[0], y + dy, z + pillar[1], Material.DEEPSLATE_BRICKS);
            }
        }

        room.setBossSpawnLocation(new Location(world, cx, y + 1, cz));
    }

    private void buildTreasureRoom(DungeonRoom room) {
        int x = room.getX();
        int y = room.getY();
        int z = room.getZ();
        int cx = x + ROOM_WIDTH / 2;
        int cz = z + ROOM_LENGTH / 2;

        // Golden floor in center
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                setBlock(cx + dx, y, cz + dz, Material.GOLD_BLOCK);
            }
        }

        // Treasure chest pedestal
        setBlock(cx, y + 1, cz, Material.EMERALD_BLOCK);
        setBlock(cx, y + 2, cz, Material.CHEST);
        room.addChestLocation(new Location(world, cx, y + 2, cz));

        // Surrounding treasure
        int[][] chestPositions = { { -2, -2 }, { -2, 2 }, { 2, -2 }, { 2, 2 }, { 0, -3 }, { 0, 3 }, { -3, 0 },
                { 3, 0 } };
        for (int[] pos : chestPositions) {
            setBlock(cx + pos[0], y + 1, cz + pos[1], Material.CHEST);
            room.addChestLocation(new Location(world, cx + pos[0], y + 1, cz + pos[1]));
        }

        // Beacon effect
        setBlock(cx, y - 1, cz, Material.BEACON);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                setBlock(cx + dx, y - 2, cz + dz, Material.IRON_BLOCK);
            }
        }

        // Victory pressure plate
        setBlock(cx, y + 1, cz - 1, Material.LIGHT_WEIGHTED_PRESSURE_PLATE);
        room.setTreasureTrigger(new Location(world, cx, y + 1, cz - 1));
    }

    private void buildCorridor(DungeonRoom from, DungeonRoom to, BlockFace direction) {
        int fx = from.getX() + ROOM_WIDTH / 2;
        int fy = from.getY();
        int fz = from.getZ() + ROOM_LENGTH / 2;

        int length = CORRIDOR_LENGTH + 1;

        for (int i = 0; i < length; i++) {
            int cx = fx;
            int cz = fz;

            switch (direction) {
                case NORTH -> cz = from.getZ() - i;
                case SOUTH -> cz = from.getZ() + ROOM_LENGTH + i;
                case EAST -> cx = from.getX() + ROOM_WIDTH + i;
                case WEST -> cx = from.getX() - i;
            }

            // Build corridor section (5 wide, 4 tall)
            for (int w = -2; w <= 2; w++) {
                int wx = cx + (direction == BlockFace.NORTH || direction == BlockFace.SOUTH ? w : 0);
                int wz = cz + (direction == BlockFace.EAST || direction == BlockFace.WEST ? w : 0);

                // Floor with variation
                Material floorMat = (i + w) % 3 == 0 ? Material.CRACKED_STONE_BRICKS : Material.STONE_BRICKS;
                setBlock(wx, fy, wz, floorMat);

                // Clear interior
                for (int h = 1; h <= 3; h++) {
                    setBlock(wx, fy + h, wz, Material.AIR);
                }

                // Walls
                if (Math.abs(w) == 2) {
                    for (int h = 1; h <= 3; h++) {
                        Material wallMat = h == 2 ? Material.CHISELED_STONE_BRICKS : Material.STONE_BRICKS;
                        setBlock(wx, fy + h, wz, wallMat);
                    }
                }

                // Ceiling
                setBlock(wx, fy + 4, wz, Material.STONE_BRICKS);
            }

            // Add torches along corridor walls
            if (i % 3 == 0) {
                int torchX = cx + (direction == BlockFace.NORTH || direction == BlockFace.SOUTH ? 2 : 0);
                int torchZ = cz + (direction == BlockFace.EAST || direction == BlockFace.WEST ? 2 : 0);
                setBlock(torchX, fy + 2, torchZ, Material.WALL_TORCH);

                int torchX2 = cx + (direction == BlockFace.NORTH || direction == BlockFace.SOUTH ? -2 : 0);
                int torchZ2 = cz + (direction == BlockFace.EAST || direction == BlockFace.WEST ? -2 : 0);
                setBlock(torchX2, fy + 2, torchZ2, Material.WALL_TORCH);
            }

            // Random cobwebs
            if (random.nextInt(100) < 20) {
                int webX = cx + (direction == BlockFace.NORTH || direction == BlockFace.SOUTH
                        ? (random.nextBoolean() ? 1 : -1)
                        : 0);
                int webZ = cz
                        + (direction == BlockFace.EAST || direction == BlockFace.WEST ? (random.nextBoolean() ? 1 : -1)
                                : 0);
                setBlock(webX, fy + 3, webZ, Material.COBWEB);
            }
        }
    }

    private void addLighting(DungeonRoom room) {
        int x = room.getX();
        int y = room.getY();
        int z = room.getZ();

        // Corner lanterns on pillars (already added)
        // Wall sconces
        setBlock(x + ROOM_WIDTH / 2, y + 3, z + 1, Material.LANTERN);
        setBlock(x + ROOM_WIDTH / 2, y + 3, z + ROOM_LENGTH - 2, Material.LANTERN);
        setBlock(x + 1, y + 3, z + ROOM_LENGTH / 2, Material.LANTERN);
        setBlock(x + ROOM_WIDTH - 2, y + 3, z + ROOM_LENGTH / 2, Material.LANTERN);

        // Center lighting for special rooms
        if (room.getType() == RoomType.TREASURE || room.getType() == RoomType.BOSS) {
            // Chandelier effect
            int cx = x + ROOM_WIDTH / 2;
            int cz = z + ROOM_LENGTH / 2;
            setBlock(cx, y + ROOM_HEIGHT, cz, Material.GLOWSTONE);
            setBlock(cx - 1, y + ROOM_HEIGHT - 1, cz, Material.CHAIN);
            setBlock(cx + 1, y + ROOM_HEIGHT - 1, cz, Material.CHAIN);
            setBlock(cx, y + ROOM_HEIGHT - 1, cz - 1, Material.CHAIN);
            setBlock(cx, y + ROOM_HEIGHT - 1, cz + 1, Material.CHAIN);
        } else if (room.getType() != RoomType.TRAP) {
            // Regular ceiling lights
            setBlock(x + ROOM_WIDTH / 2, y + ROOM_HEIGHT, z + ROOM_LENGTH / 2, Material.SEA_LANTERN);
        }
    }

    private Material getWallMaterial(RoomType type) {
        return switch (type) {
            case ENTRANCE -> Material.POLISHED_ANDESITE;
            case TREASURE -> Material.GILDED_BLACKSTONE;
            case BOSS -> Material.DEEPSLATE_BRICKS;
            case TRAP -> Material.MOSSY_STONE_BRICKS;
            default -> Material.STONE_BRICKS;
        };
    }

    private Material getFloorMaterial(RoomType type) {
        return switch (type) {
            case ENTRANCE -> Material.POLISHED_ANDESITE;
            case TREASURE -> Material.GOLD_BLOCK;
            case BOSS -> Material.DEEPSLATE_TILES;
            case PUZZLE -> Material.QUARTZ_BLOCK;
            case TRAP -> Material.MOSSY_COBBLESTONE;
            default -> Material.STONE_BRICKS;
        };
    }

    private void populateRooms() {
        for (DungeonRoom room : rooms) {
            // Fill chests with loot
            for (Location chestLoc : room.getChestLocations()) {
                Block block = world.getBlockAt(chestLoc);
                if (block.getState() instanceof Chest chest) {
                    // Loot will be added by LootManager when dungeon starts
                    room.addUnfilledChest(chestLoc);
                }
            }
        }
    }

    private void clearArea(int x1, int y1, int z1, int width, int height, int length) {
        for (int x = x1 - 10; x < x1 + width + 10; x++) {
            for (int y = y1 - 5; y < y1 + height + 5; y++) {
                for (int z = z1 - 10; z < z1 + length + 10; z++) {
                    setBlock(x, y, z, Material.AIR);
                }
            }
        }
    }

    private void setBlock(int x, int y, int z, Material material) {
        world.getBlockAt(x, y, z).setType(material, false);
    }

    public List<DungeonRoom> getRooms() {
        return rooms;
    }

    public Location getSpawnPoint() {
        return spawnPoint;
    }

    public Location getTreasureLocation() {
        return treasureLocation;
    }

    public Location getBossRoomLocation() {
        return bossRoomLocation;
    }
}
