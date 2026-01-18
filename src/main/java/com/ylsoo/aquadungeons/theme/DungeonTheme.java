package com.ylsoo.aquadungeons.theme;

import com.ylsoo.aquadungeons.AquaDungeons;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.util.*;

/**
 * Dungeon theme system for varied dungeon experiences.
 * A premium Ylsoo theming engine.
 */
public class DungeonTheme {

    private final String id;
    private final String displayName;
    private final String description;
    private final Material icon;

    // Block palette
    private final Material wallMaterial;
    private final Material floorMaterial;
    private final Material ceilingMaterial;
    private final Material accentMaterial;
    private final Material decorMaterial;
    private final Material lightMaterial;

    // Mob types for this theme
    private final List<EntityType> commonMobs;
    private final List<EntityType> eliteMobs;
    private final EntityType bossType;

    // Loot modifiers
    private final double lootMultiplier;
    private final List<Material> themeSpecificLoot;

    // Ambience
    private final String ambientSound;
    private final org.bukkit.Particle ambientParticle;

    private DungeonTheme(Builder builder) {
        this.id = builder.id;
        this.displayName = builder.displayName;
        this.description = builder.description;
        this.icon = builder.icon;
        this.wallMaterial = builder.wallMaterial;
        this.floorMaterial = builder.floorMaterial;
        this.ceilingMaterial = builder.ceilingMaterial;
        this.accentMaterial = builder.accentMaterial;
        this.decorMaterial = builder.decorMaterial;
        this.lightMaterial = builder.lightMaterial;
        this.commonMobs = builder.commonMobs;
        this.eliteMobs = builder.eliteMobs;
        this.bossType = builder.bossType;
        this.lootMultiplier = builder.lootMultiplier;
        this.themeSpecificLoot = builder.themeSpecificLoot;
        this.ambientSound = builder.ambientSound;
        this.ambientParticle = builder.ambientParticle;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public Material getIcon() {
        return icon;
    }

    public Material getWallMaterial() {
        return wallMaterial;
    }

    public Material getFloorMaterial() {
        return floorMaterial;
    }

    public Material getCeilingMaterial() {
        return ceilingMaterial;
    }

    public Material getAccentMaterial() {
        return accentMaterial;
    }

    public Material getDecorMaterial() {
        return decorMaterial;
    }

    public Material getLightMaterial() {
        return lightMaterial;
    }

    public List<EntityType> getCommonMobs() {
        return commonMobs;
    }

    public List<EntityType> getEliteMobs() {
        return eliteMobs;
    }

    public EntityType getBossType() {
        return bossType;
    }

    public double getLootMultiplier() {
        return lootMultiplier;
    }

    public List<Material> getThemeSpecificLoot() {
        return themeSpecificLoot;
    }

    public String getAmbientSound() {
        return ambientSound;
    }

    public org.bukkit.Particle getAmbientParticle() {
        return ambientParticle;
    }

    // ==================== PREDEFINED THEMES ====================

    public static final DungeonTheme ANCIENT_RUINS = new Builder("ancient_ruins")
            .displayName("&6&l⚱ Ancient Ruins")
            .description("&7Explore the remnants of a lost civilization")
            .icon(Material.CHISELED_STONE_BRICKS)
            .wallMaterial(Material.STONE_BRICKS)
            .floorMaterial(Material.CRACKED_STONE_BRICKS)
            .ceilingMaterial(Material.MOSSY_STONE_BRICKS)
            .accentMaterial(Material.CHISELED_STONE_BRICKS)
            .decorMaterial(Material.COBWEB)
            .lightMaterial(Material.LANTERN)
            .commonMobs(Arrays.asList(EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER))
            .eliteMobs(Arrays.asList(EntityType.HUSK, EntityType.STRAY))
            .bossType(EntityType.WARDEN)
            .lootMultiplier(1.0)
            .themeSpecificLoot(Arrays.asList(Material.EMERALD, Material.GOLD_INGOT, Material.DIAMOND))
            .ambientParticle(org.bukkit.Particle.ASH)
            .build();

    public static final DungeonTheme NETHER_FORTRESS = new Builder("nether_fortress")
            .displayName("&c&l🔥 Nether Fortress")
            .description("&7Brave the fiery depths of the Nether")
            .icon(Material.NETHER_BRICKS)
            .wallMaterial(Material.NETHER_BRICKS)
            .floorMaterial(Material.RED_NETHER_BRICKS)
            .ceilingMaterial(Material.NETHER_BRICKS)
            .accentMaterial(Material.CRACKED_NETHER_BRICKS)
            .decorMaterial(Material.SOUL_LANTERN)
            .lightMaterial(Material.SHROOMLIGHT)
            .commonMobs(Arrays.asList(EntityType.BLAZE, EntityType.WITHER_SKELETON, EntityType.PIGLIN_BRUTE))
            .eliteMobs(Arrays.asList(EntityType.GHAST, EntityType.PIGLIN_BRUTE))
            .bossType(EntityType.WITHER)
            .lootMultiplier(1.5)
            .themeSpecificLoot(Arrays.asList(Material.NETHERITE_SCRAP, Material.BLAZE_ROD, Material.GHAST_TEAR))
            .ambientParticle(org.bukkit.Particle.SMOKE)
            .build();

    public static final DungeonTheme OCEAN_TEMPLE = new Builder("ocean_temple")
            .displayName("&b&l🌊 Ocean Temple")
            .description("&7Dive into the depths of an ancient sea monument")
            .icon(Material.PRISMARINE)
            .wallMaterial(Material.PRISMARINE_BRICKS)
            .floorMaterial(Material.DARK_PRISMARINE)
            .ceilingMaterial(Material.PRISMARINE)
            .accentMaterial(Material.SEA_LANTERN)
            .decorMaterial(Material.KELP)
            .lightMaterial(Material.SEA_LANTERN)
            .commonMobs(Arrays.asList(EntityType.DROWNED, EntityType.GUARDIAN, EntityType.SQUID))
            .eliteMobs(Arrays.asList(EntityType.ELDER_GUARDIAN))
            .bossType(EntityType.ELDER_GUARDIAN)
            .lootMultiplier(1.3)
            .themeSpecificLoot(
                    Arrays.asList(Material.PRISMARINE_SHARD, Material.PRISMARINE_CRYSTALS, Material.HEART_OF_THE_SEA))
            .ambientParticle(org.bukkit.Particle.BUBBLE_COLUMN_UP)
            .build();

    public static final DungeonTheme ICE_CAVERN = new Builder("ice_cavern")
            .displayName("&f&l❄ Ice Cavern")
            .description("&7Venture into the frozen depths")
            .icon(Material.BLUE_ICE)
            .wallMaterial(Material.PACKED_ICE)
            .floorMaterial(Material.BLUE_ICE)
            .ceilingMaterial(Material.ICE)
            .accentMaterial(Material.SNOW_BLOCK)
            .decorMaterial(Material.POWDER_SNOW)
            .lightMaterial(Material.GLOWSTONE)
            .commonMobs(Arrays.asList(EntityType.STRAY, EntityType.POLAR_BEAR, EntityType.SNOW_GOLEM))
            .eliteMobs(Arrays.asList(EntityType.STRAY, EntityType.DROWNED))
            .bossType(EntityType.WARDEN)
            .lootMultiplier(1.2)
            .themeSpecificLoot(Arrays.asList(Material.DIAMOND, Material.BLUE_ICE, Material.PACKED_ICE))
            .ambientParticle(org.bukkit.Particle.SNOWFLAKE)
            .build();

    public static final DungeonTheme JUNGLE_TEMPLE = new Builder("jungle_temple")
            .displayName("&2&l🌿 Jungle Temple")
            .description("&7Uncover secrets in the overgrown ruins")
            .icon(Material.MOSSY_COBBLESTONE)
            .wallMaterial(Material.MOSSY_COBBLESTONE)
            .floorMaterial(Material.MOSSY_STONE_BRICKS)
            .ceilingMaterial(Material.OAK_LEAVES)
            .accentMaterial(Material.CHISELED_STONE_BRICKS)
            .decorMaterial(Material.VINE)
            .lightMaterial(Material.GLOWSTONE)
            .commonMobs(Arrays.asList(EntityType.SPIDER, EntityType.CREEPER, EntityType.OCELOT))
            .eliteMobs(Arrays.asList(EntityType.CAVE_SPIDER, EntityType.WITCH))
            .bossType(EntityType.RAVAGER)
            .lootMultiplier(1.1)
            .themeSpecificLoot(Arrays.asList(Material.EMERALD, Material.COCOA_BEANS, Material.BAMBOO))
            .ambientParticle(org.bukkit.Particle.SPORE_BLOSSOM_AIR)
            .build();

    public static final DungeonTheme END_CITADEL = new Builder("end_citadel")
            .displayName("&5&l🔮 End Citadel")
            .description("&7Challenge the void itself")
            .icon(Material.PURPUR_BLOCK)
            .wallMaterial(Material.PURPUR_BLOCK)
            .floorMaterial(Material.PURPUR_PILLAR)
            .ceilingMaterial(Material.END_STONE_BRICKS)
            .accentMaterial(Material.END_STONE)
            .decorMaterial(Material.CHORUS_PLANT)
            .lightMaterial(Material.END_ROD)
            .commonMobs(Arrays.asList(EntityType.ENDERMAN, EntityType.SHULKER, EntityType.ENDERMITE))
            .eliteMobs(Arrays.asList(EntityType.ENDERMAN, EntityType.SHULKER))
            .bossType(EntityType.ENDER_DRAGON)
            .lootMultiplier(2.0)
            .themeSpecificLoot(Arrays.asList(Material.ELYTRA, Material.SHULKER_SHELL, Material.DRAGON_BREATH))
            .ambientParticle(org.bukkit.Particle.PORTAL)
            .build();

    public static final DungeonTheme DARK_CATACOMBS = new Builder("dark_catacombs")
            .displayName("&8&l💀 Dark Catacombs")
            .description("&7Descend into the realm of the undead")
            .icon(Material.BONE_BLOCK)
            .wallMaterial(Material.DEEPSLATE_BRICKS)
            .floorMaterial(Material.DEEPSLATE_TILES)
            .ceilingMaterial(Material.POLISHED_DEEPSLATE)
            .accentMaterial(Material.BONE_BLOCK)
            .decorMaterial(Material.SKELETON_SKULL)
            .lightMaterial(Material.SOUL_LANTERN)
            .commonMobs(Arrays.asList(EntityType.SKELETON, EntityType.ZOMBIE, EntityType.PHANTOM))
            .eliteMobs(Arrays.asList(EntityType.WITHER_SKELETON, EntityType.ZOMBIFIED_PIGLIN))
            .bossType(EntityType.WITHER)
            .lootMultiplier(1.4)
            .themeSpecificLoot(Arrays.asList(Material.WITHER_SKELETON_SKULL, Material.BONE, Material.SOUL_TORCH))
            .ambientParticle(org.bukkit.Particle.SOUL)
            .build();

    // Get all themes
    public static List<DungeonTheme> getAllThemes() {
        return Arrays.asList(
                ANCIENT_RUINS,
                NETHER_FORTRESS,
                OCEAN_TEMPLE,
                ICE_CAVERN,
                JUNGLE_TEMPLE,
                END_CITADEL,
                DARK_CATACOMBS);
    }

    public static DungeonTheme getByIdOrRandom(String id) {
        for (DungeonTheme theme : getAllThemes()) {
            if (theme.getId().equalsIgnoreCase(id)) {
                return theme;
            }
        }
        return getAllThemes().get(new Random().nextInt(getAllThemes().size()));
    }

    // Builder pattern
    public static class Builder {
        private final String id;
        private String displayName;
        private String description;
        private Material icon = Material.STONE;
        private Material wallMaterial = Material.STONE_BRICKS;
        private Material floorMaterial = Material.STONE;
        private Material ceilingMaterial = Material.STONE;
        private Material accentMaterial = Material.COBBLESTONE;
        private Material decorMaterial = Material.AIR;
        private Material lightMaterial = Material.TORCH;
        private List<EntityType> commonMobs = new ArrayList<>();
        private List<EntityType> eliteMobs = new ArrayList<>();
        private EntityType bossType = EntityType.WARDEN;
        private double lootMultiplier = 1.0;
        private List<Material> themeSpecificLoot = new ArrayList<>();
        private String ambientSound = "";
        private org.bukkit.Particle ambientParticle = org.bukkit.Particle.ASH;

        public Builder(String id) {
            this.id = id;
        }

        public Builder displayName(String displayName) {
            this.displayName = displayName;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder icon(Material icon) {
            this.icon = icon;
            return this;
        }

        public Builder wallMaterial(Material m) {
            this.wallMaterial = m;
            return this;
        }

        public Builder floorMaterial(Material m) {
            this.floorMaterial = m;
            return this;
        }

        public Builder ceilingMaterial(Material m) {
            this.ceilingMaterial = m;
            return this;
        }

        public Builder accentMaterial(Material m) {
            this.accentMaterial = m;
            return this;
        }

        public Builder decorMaterial(Material m) {
            this.decorMaterial = m;
            return this;
        }

        public Builder lightMaterial(Material m) {
            this.lightMaterial = m;
            return this;
        }

        public Builder commonMobs(List<EntityType> mobs) {
            this.commonMobs = mobs;
            return this;
        }

        public Builder eliteMobs(List<EntityType> mobs) {
            this.eliteMobs = mobs;
            return this;
        }

        public Builder bossType(EntityType type) {
            this.bossType = type;
            return this;
        }

        public Builder lootMultiplier(double mult) {
            this.lootMultiplier = mult;
            return this;
        }

        public Builder themeSpecificLoot(List<Material> loot) {
            this.themeSpecificLoot = loot;
            return this;
        }

        public Builder ambientSound(String sound) {
            this.ambientSound = sound;
            return this;
        }

        public Builder ambientParticle(org.bukkit.Particle particle) {
            this.ambientParticle = particle;
            return this;
        }

        public DungeonTheme build() {
            return new DungeonTheme(this);
        }
    }
}
