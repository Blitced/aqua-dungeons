package com.ylsoo.aquadungeons.combat;

import com.ylsoo.aquadungeons.AquaDungeons;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;

/**
 * Custom mob variants for premium dungeon encounters.
 * A sophisticated Ylsoo mob customization system.
 */
public class MobVariantManager {

    private final AquaDungeons plugin;
    private final Random random = new Random();

    public MobVariantManager(AquaDungeons plugin) {
        this.plugin = plugin;
    }

    public enum MobVariant {
        // Skeleton variants
        SKELETON_ARCHER("&7Skeleton Archer", EntityType.SKELETON, 1.0, 1.0),
        SKELETON_KNIGHT("&c&lSkeleton Knight", EntityType.SKELETON, 2.0, 1.5),
        SKELETON_MAGE("&5&lSkeleton Mage", EntityType.SKELETON, 1.5, 1.2),
        FROST_SKELETON("&b&l❄ Frost Skeleton", EntityType.STRAY, 1.8, 1.3),

        // Zombie variants
        ZOMBIE_WALKER("&2Zombie Walker", EntityType.ZOMBIE, 1.0, 1.0),
        ZOMBIE_BRUTE("&c&lZombie Brute", EntityType.ZOMBIE, 2.5, 2.0),
        ZOMBIE_PLAGUEBEARER("&2&lPlaguebearer", EntityType.HUSK, 1.8, 1.2),
        ZOMBIE_BERSERKER("&4&l⚔ Berserker", EntityType.ZOMBIE, 1.5, 2.5),

        // Spider variants
        CAVE_SPIDER("&8Cave Spider", EntityType.CAVE_SPIDER, 1.0, 1.0),
        SPIDER_QUEEN("&5&l♕ Spider Queen", EntityType.SPIDER, 3.0, 1.5),
        VENOMOUS_SPIDER("&2&lVenomous Spider", EntityType.SPIDER, 1.5, 1.2),

        // Special variants
        PHANTOM_STALKER("&8&l👁 Phantom Stalker", EntityType.PHANTOM, 2.0, 1.8),
        BLAZE_GUARDIAN("&6&l🔥 Blaze Guardian", EntityType.BLAZE, 2.0, 1.5),
        WITCH_HEXER("&5&l✧ Witch Hexer", EntityType.WITCH, 1.5, 1.0),
        ENDERMAN_SHADOW("&8&l✦ Shadow Walker", EntityType.ENDERMAN, 2.0, 2.0);

        private final String displayName;
        private final EntityType baseType;
        private final double healthMultiplier;
        private final double damageMultiplier;

        MobVariant(String displayName, EntityType baseType, double healthMult, double damageMult) {
            this.displayName = displayName;
            this.baseType = baseType;
            this.healthMultiplier = healthMult;
            this.damageMultiplier = damageMult;
        }

        public String getDisplayName() {
            return displayName;
        }

        public EntityType getBaseType() {
            return baseType;
        }

        public double getHealthMultiplier() {
            return healthMultiplier;
        }

        public double getDamageMultiplier() {
            return damageMultiplier;
        }
    }

    public LivingEntity spawnVariant(Location location, MobVariant variant) {
        World world = location.getWorld();
        Entity entity = world.spawnEntity(location, variant.getBaseType());

        if (!(entity instanceof LivingEntity living)) {
            entity.remove();
            return null;
        }

        // Apply stats
        if (living.getAttribute(Attribute.MAX_HEALTH) != null) {
            double baseHealth = living.getAttribute(Attribute.MAX_HEALTH).getBaseValue();
            double newHealth = baseHealth * variant.getHealthMultiplier();
            living.getAttribute(Attribute.MAX_HEALTH).setBaseValue(newHealth);
            living.setHealth(newHealth);
        }

        if (living.getAttribute(Attribute.ATTACK_DAMAGE) != null) {
            double baseDamage = living.getAttribute(Attribute.ATTACK_DAMAGE).getBaseValue();
            living.getAttribute(Attribute.ATTACK_DAMAGE).setBaseValue(baseDamage * variant.getDamageMultiplier());
        }

        // Set name
        living.setCustomName(AquaDungeons.colorize(variant.getDisplayName()));
        living.setCustomNameVisible(true);
        living.addScoreboardTag("mob_variant_" + variant.name());

        // Apply variant-specific effects
        applyVariantEffects(living, variant);

        return living;
    }

    private void applyVariantEffects(LivingEntity mob, MobVariant variant) {
        switch (variant) {
            case SKELETON_KNIGHT -> {
                // Give armor
                if (mob instanceof Skeleton skeleton) {
                    skeleton.getEquipment().setHelmet(createEquipment(Material.IRON_HELMET, "&7Knight's Helm"));
                    skeleton.getEquipment()
                            .setChestplate(createEquipment(Material.IRON_CHESTPLATE, "&7Knight's Armor"));
                    skeleton.getEquipment().setItemInMainHand(createEquipment(Material.IRON_SWORD, "&7Knight's Blade"));
                }
            }
            case SKELETON_MAGE -> {
                // Glow effect and staff
                mob.setGlowing(true);
                if (mob instanceof Skeleton skeleton) {
                    skeleton.getEquipment().setItemInMainHand(createEquipment(Material.BLAZE_ROD, "&5Mage Staff"));
                }
                mob.addPotionEffect(
                        new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
            }
            case FROST_SKELETON -> {
                // Frost aura
                mob.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0, false, false));
            }
            case ZOMBIE_BRUTE -> {
                // Heavy armor
                if (mob instanceof Zombie zombie) {
                    zombie.getEquipment().setHelmet(createEquipment(Material.DIAMOND_HELMET, "&c&lBrute Helm"));
                    zombie.getEquipment()
                            .setChestplate(createEquipment(Material.DIAMOND_CHESTPLATE, "&c&lBrute Armor"));
                    zombie.getEquipment().setItemInMainHand(createEquipment(Material.DIAMOND_AXE, "&c&lBrute Axe"));
                }
                mob.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, Integer.MAX_VALUE, 1, false, false));
                mob.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 1, false, false));
            }
            case ZOMBIE_PLAGUEBEARER -> {
                // Poison aura effect
                mob.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 0, false, false));
            }
            case ZOMBIE_BERSERKER -> {
                // Rage mode
                mob.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
                if (mob instanceof Zombie zombie) {
                    zombie.getEquipment()
                            .setItemInMainHand(createEquipment(Material.NETHERITE_AXE, "&4&l⚔ Berserker Axe"));
                }
            }
            case SPIDER_QUEEN -> {
                // Larger size effect via glow, extra speed
                mob.setGlowing(true);
                mob.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
            }
            case VENOMOUS_SPIDER -> {
                // Extra poison
                mob.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, Integer.MAX_VALUE, 1, false, false));
            }
            case PHANTOM_STALKER -> {
                mob.addPotionEffect(
                        new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
            }
            case BLAZE_GUARDIAN -> {
                mob.addPotionEffect(
                        new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
                mob.setGlowing(true);
            }
            case ENDERMAN_SHADOW -> {
                mob.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2, false, false));
            }
        }
    }

    public MobVariant getRandomVariant(EntityType baseType) {
        List<MobVariant> matching = new ArrayList<>();
        for (MobVariant variant : MobVariant.values()) {
            if (variant.getBaseType() == baseType) {
                matching.add(variant);
            }
        }

        if (matching.isEmpty())
            return null;
        return matching.get(random.nextInt(matching.size()));
    }

    public MobVariant getRandomVariant() {
        MobVariant[] variants = MobVariant.values();
        return variants[random.nextInt(variants.length)];
    }

    public MobVariant getByDifficulty(com.ylsoo.aquadungeons.dungeon.Difficulty difficulty) {
        List<MobVariant> pool = new ArrayList<>();

        switch (difficulty) {
            case EASY -> {
                pool.add(MobVariant.SKELETON_ARCHER);
                pool.add(MobVariant.ZOMBIE_WALKER);
                pool.add(MobVariant.CAVE_SPIDER);
            }
            case NORMAL -> {
                pool.add(MobVariant.SKELETON_KNIGHT);
                pool.add(MobVariant.ZOMBIE_BRUTE);
                pool.add(MobVariant.VENOMOUS_SPIDER);
                pool.add(MobVariant.FROST_SKELETON);
            }
            case HARD -> {
                pool.add(MobVariant.SKELETON_MAGE);
                pool.add(MobVariant.ZOMBIE_BERSERKER);
                pool.add(MobVariant.SPIDER_QUEEN);
                pool.add(MobVariant.BLAZE_GUARDIAN);
            }
            case NIGHTMARE -> {
                pool.add(MobVariant.PHANTOM_STALKER);
                pool.add(MobVariant.ENDERMAN_SHADOW);
                pool.add(MobVariant.WITCH_HEXER);
                pool.add(MobVariant.ZOMBIE_BERSERKER);
            }
        }

        return pool.get(random.nextInt(pool.size()));
    }

    private ItemStack createEquipment(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AquaDungeons.colorize(name));
            item.setItemMeta(meta);
        }
        return item;
    }
}
