package net.jaams.weaponry.configuration.common;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class ProjectileBulletConfig {
    public static ForgeConfigSpec.DoubleValue BULLET_PROJECTILE_BASE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue BULLET_PROJECTILE_BASE_KNOCKBACK;
    public static ForgeConfigSpec.IntValue BULLET_PROJECTILE_PIERCING_LEVEL;
    public static ForgeConfigSpec.IntValue BULLET_PROJECTILE_IGNORE_TICKS;
    public static ForgeConfigSpec.BooleanValue BULLET_PROJECTILE_ALLOW_CRITICALS;
    public static ForgeConfigSpec.DoubleValue BULLET_PROJECTILE_WATER_INERTIA;
    public static ForgeConfigSpec.DoubleValue BULLET_PROJECTILE_HITBOX_WIDTH;
    public static ForgeConfigSpec.DoubleValue BULLET_PROJECTILE_HITBOX_HEIGHT;
    public static ForgeConfigSpec.BooleanValue BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT;
    public static ForgeConfigSpec.BooleanValue BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT;
    public static ForgeConfigSpec.BooleanValue BULLET_PROJECTILE_DISABLE_SHIELD;
    public static ForgeConfigSpec.BooleanValue BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED;
    public static ForgeConfigSpec.IntValue BULLET_PROJECTILE_MAX_BLOCK_BREAKS;
    public static ForgeConfigSpec.BooleanValue BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS;
    public static ForgeConfigSpec.IntValue BULLET_PROJECTILE_MAX_TICKS_IN_AIR;
    public static ForgeConfigSpec.IntValue BULLET_PROJECTILE_MAX_TICKS_IN_GROUND;
    public static ForgeConfigSpec.ConfigValue<String> BULLET_PROJECTILE_COLOR;
    public static ForgeConfigSpec.IntValue BULLET_PROJECTILE_NO_GRAVITY_DURATION;
    public static ForgeConfigSpec.BooleanValue BULLET_PROJECTILE_INITIAL_NO_GRAVITY;

    public static ForgeConfigSpec.DoubleValue FIRE_BULLET_PROJECTILE_BASE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue FIRE_BULLET_PROJECTILE_BASE_KNOCKBACK;
    public static ForgeConfigSpec.IntValue FIRE_BULLET_PROJECTILE_PIERCING_LEVEL;
    public static ForgeConfigSpec.IntValue FIRE_BULLET_PROJECTILE_IGNORE_TICKS;
    public static ForgeConfigSpec.BooleanValue FIRE_BULLET_PROJECTILE_ALLOW_CRITICALS;
    public static ForgeConfigSpec.DoubleValue FIRE_BULLET_PROJECTILE_WATER_INERTIA;
    public static ForgeConfigSpec.DoubleValue FIRE_BULLET_PROJECTILE_HITBOX_WIDTH;
    public static ForgeConfigSpec.DoubleValue FIRE_BULLET_PROJECTILE_HITBOX_HEIGHT;
    public static ForgeConfigSpec.BooleanValue FIRE_BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT;
    public static ForgeConfigSpec.BooleanValue FIRE_BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT;
    public static ForgeConfigSpec.BooleanValue FIRE_BULLET_PROJECTILE_DISABLE_SHIELD;
    public static ForgeConfigSpec.BooleanValue FIRE_BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED;
    public static ForgeConfigSpec.IntValue FIRE_BULLET_PROJECTILE_MAX_BLOCK_BREAKS;
    public static ForgeConfigSpec.BooleanValue FIRE_BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS;
    public static ForgeConfigSpec.IntValue FIRE_BULLET_PROJECTILE_MAX_TICKS_IN_AIR;
    public static ForgeConfigSpec.IntValue FIRE_BULLET_PROJECTILE_MAX_TICKS_IN_GROUND;
    public static ForgeConfigSpec.ConfigValue<String> FIRE_BULLET_PROJECTILE_COLOR;
    public static ForgeConfigSpec.IntValue FIRE_BULLET_PROJECTILE_NO_GRAVITY_DURATION;
    public static ForgeConfigSpec.BooleanValue FIRE_BULLET_PROJECTILE_INITIAL_NO_GRAVITY;
    public static ForgeConfigSpec.BooleanValue FIRE_BULLET_PROJECTILE_IGNITE_BLOCKS;
    public static ForgeConfigSpec.BooleanValue FIRE_BULLET_PROJECTILE_IGNITE_FLAMMABLE_ONLY;
    public static ForgeConfigSpec.BooleanValue FIRE_BULLET_PROJECTILE_CAN_LIGHT_SPECIAL;
    public static ForgeConfigSpec.IntValue FIRE_BULLET_PROJECTILE_IGNITE_BLOCK_DURATION;
    public static ForgeConfigSpec.IntValue FIRE_BULLET_PROJECTILE_SET_ON_FIRE_SECONDS;
    public static ForgeConfigSpec.BooleanValue FIRE_BULLET_PROJECTILE_SHOW_LAVA_PARTICLES;

    public static ForgeConfigSpec.DoubleValue HEAVY_BULLET_PROJECTILE_BASE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue HEAVY_BULLET_PROJECTILE_BASE_KNOCKBACK;
    public static ForgeConfigSpec.IntValue HEAVY_BULLET_PROJECTILE_PIERCING_LEVEL;
    public static ForgeConfigSpec.IntValue HEAVY_BULLET_PROJECTILE_IGNORE_TICKS;
    public static ForgeConfigSpec.BooleanValue HEAVY_BULLET_PROJECTILE_ALLOW_CRITICALS;
    public static ForgeConfigSpec.DoubleValue HEAVY_BULLET_PROJECTILE_WATER_INERTIA;
    public static ForgeConfigSpec.DoubleValue HEAVY_BULLET_PROJECTILE_HITBOX_WIDTH;
    public static ForgeConfigSpec.DoubleValue HEAVY_BULLET_PROJECTILE_HITBOX_HEIGHT;
    public static ForgeConfigSpec.BooleanValue HEAVY_BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT;
    public static ForgeConfigSpec.BooleanValue HEAVY_BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT;
    public static ForgeConfigSpec.BooleanValue HEAVY_BULLET_PROJECTILE_DISABLE_SHIELD;
    public static ForgeConfigSpec.BooleanValue HEAVY_BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED;
    public static ForgeConfigSpec.IntValue HEAVY_BULLET_PROJECTILE_MAX_BLOCK_BREAKS;
    public static ForgeConfigSpec.BooleanValue HEAVY_BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS;
    public static ForgeConfigSpec.IntValue HEAVY_BULLET_PROJECTILE_MAX_TICKS_IN_AIR;
    public static ForgeConfigSpec.IntValue HEAVY_BULLET_PROJECTILE_MAX_TICKS_IN_GROUND;
    public static ForgeConfigSpec.ConfigValue<String> HEAVY_BULLET_PROJECTILE_COLOR;
    public static ForgeConfigSpec.IntValue HEAVY_BULLET_PROJECTILE_NO_GRAVITY_DURATION;
    public static ForgeConfigSpec.BooleanValue HEAVY_BULLET_PROJECTILE_INITIAL_NO_GRAVITY;
    public static ForgeConfigSpec.IntValue HEAVY_BULLET_PROJECTILE_KNOCKED_OUT_DURATION;
    public static ForgeConfigSpec.BooleanValue HEAVY_BULLET_PROJECTILE_SHOW_IRON_PARTICLES;

    public static ForgeConfigSpec.DoubleValue GLOWING_BULLET_PROJECTILE_BASE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue GLOWING_BULLET_PROJECTILE_BASE_KNOCKBACK;
    public static ForgeConfigSpec.IntValue GLOWING_BULLET_PROJECTILE_PIERCING_LEVEL;
    public static ForgeConfigSpec.IntValue GLOWING_BULLET_PROJECTILE_IGNORE_TICKS;
    public static ForgeConfigSpec.BooleanValue GLOWING_BULLET_PROJECTILE_ALLOW_CRITICALS;
    public static ForgeConfigSpec.DoubleValue GLOWING_BULLET_PROJECTILE_WATER_INERTIA;
    public static ForgeConfigSpec.DoubleValue GLOWING_BULLET_PROJECTILE_HITBOX_WIDTH;
    public static ForgeConfigSpec.DoubleValue GLOWING_BULLET_PROJECTILE_HITBOX_HEIGHT;
    public static ForgeConfigSpec.BooleanValue GLOWING_BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT;
    public static ForgeConfigSpec.BooleanValue GLOWING_BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT;
    public static ForgeConfigSpec.BooleanValue GLOWING_BULLET_PROJECTILE_DISABLE_SHIELD;
    public static ForgeConfigSpec.BooleanValue GLOWING_BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED;
    public static ForgeConfigSpec.IntValue GLOWING_BULLET_PROJECTILE_MAX_BLOCK_BREAKS;
    public static ForgeConfigSpec.BooleanValue GLOWING_BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS;
    public static ForgeConfigSpec.IntValue GLOWING_BULLET_PROJECTILE_MAX_TICKS_IN_AIR;
    public static ForgeConfigSpec.IntValue GLOWING_BULLET_PROJECTILE_MAX_TICKS_IN_GROUND;
    public static ForgeConfigSpec.ConfigValue<String> GLOWING_BULLET_PROJECTILE_COLOR;
    public static ForgeConfigSpec.IntValue GLOWING_BULLET_PROJECTILE_NO_GRAVITY_DURATION;
    public static ForgeConfigSpec.BooleanValue GLOWING_BULLET_PROJECTILE_INITIAL_NO_GRAVITY;
    public static ForgeConfigSpec.BooleanValue GLOWING_BULLET_PROJECTILE_GLOWING;
    public static ForgeConfigSpec.IntValue GLOWING_BULLET_PROJECTILE_GLOW_DURATION;
    public static ForgeConfigSpec.BooleanValue GLOWING_BULLET_PROJECTILE_SHOW_AMETHYST_PARTICLES;

    public static ForgeConfigSpec.DoubleValue SHARP_BULLET_PROJECTILE_BASE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue SHARP_BULLET_PROJECTILE_BASE_KNOCKBACK;
    public static ForgeConfigSpec.IntValue SHARP_BULLET_PROJECTILE_PIERCING_LEVEL;
    public static ForgeConfigSpec.IntValue SHARP_BULLET_PROJECTILE_IGNORE_TICKS;
    public static ForgeConfigSpec.BooleanValue SHARP_BULLET_PROJECTILE_ALLOW_CRITICALS;
    public static ForgeConfigSpec.DoubleValue SHARP_BULLET_PROJECTILE_WATER_INERTIA;
    public static ForgeConfigSpec.DoubleValue SHARP_BULLET_PROJECTILE_HITBOX_WIDTH;
    public static ForgeConfigSpec.DoubleValue SHARP_BULLET_PROJECTILE_HITBOX_HEIGHT;
    public static ForgeConfigSpec.BooleanValue SHARP_BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT;
    public static ForgeConfigSpec.BooleanValue SHARP_BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT;
    public static ForgeConfigSpec.BooleanValue SHARP_BULLET_PROJECTILE_DISABLE_SHIELD;
    public static ForgeConfigSpec.BooleanValue SHARP_BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED;
    public static ForgeConfigSpec.IntValue SHARP_BULLET_PROJECTILE_MAX_BLOCK_BREAKS;
    public static ForgeConfigSpec.BooleanValue SHARP_BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS;
    public static ForgeConfigSpec.IntValue SHARP_BULLET_PROJECTILE_MAX_TICKS_IN_AIR;
    public static ForgeConfigSpec.IntValue SHARP_BULLET_PROJECTILE_MAX_TICKS_IN_GROUND;
    public static ForgeConfigSpec.ConfigValue<String> SHARP_BULLET_PROJECTILE_COLOR;
    public static ForgeConfigSpec.IntValue SHARP_BULLET_PROJECTILE_NO_GRAVITY_DURATION;
    public static ForgeConfigSpec.BooleanValue SHARP_BULLET_PROJECTILE_INITIAL_NO_GRAVITY;
    public static ForgeConfigSpec.BooleanValue SHARP_BULLET_PROJECTILE_SHOW_PRISMARINE_PARTICLES;

    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_BASE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_BASE_KNOCKBACK;
    public static ForgeConfigSpec.IntValue ECHO_BULLET_PROJECTILE_PIERCING_LEVEL;
    public static ForgeConfigSpec.IntValue ECHO_BULLET_PROJECTILE_IGNORE_TICKS;
    public static ForgeConfigSpec.BooleanValue ECHO_BULLET_PROJECTILE_ALLOW_CRITICALS;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_WATER_INERTIA;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_HITBOX_WIDTH;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_HITBOX_HEIGHT;
    public static ForgeConfigSpec.BooleanValue ECHO_BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT;
    public static ForgeConfigSpec.BooleanValue ECHO_BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT;
    public static ForgeConfigSpec.BooleanValue ECHO_BULLET_PROJECTILE_DISABLE_SHIELD;
    public static ForgeConfigSpec.BooleanValue ECHO_BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED;
    public static ForgeConfigSpec.IntValue ECHO_BULLET_PROJECTILE_MAX_BLOCK_BREAKS;
    public static ForgeConfigSpec.BooleanValue ECHO_BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS;
    public static ForgeConfigSpec.IntValue ECHO_BULLET_PROJECTILE_MAX_TICKS_IN_AIR;
    public static ForgeConfigSpec.IntValue ECHO_BULLET_PROJECTILE_MAX_TICKS_IN_GROUND;
    public static ForgeConfigSpec.ConfigValue<String> ECHO_BULLET_PROJECTILE_COLOR;
    public static ForgeConfigSpec.IntValue ECHO_BULLET_PROJECTILE_NO_GRAVITY_DURATION;
    public static ForgeConfigSpec.BooleanValue ECHO_BULLET_PROJECTILE_INITIAL_NO_GRAVITY;
    public static ForgeConfigSpec.BooleanValue ECHO_BULLET_PROJECTILE_HOMING;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_HOMING_SPEED;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_SEARCH_RANGE;
    public static ForgeConfigSpec.BooleanValue ECHO_BULLET_PROJECTILE_SHOW_ECHO_SHARD_PARTICLES;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> ECHO_BULLET_PROJECTILE_IGNORED_ENTITIES;
    public static ForgeConfigSpec.BooleanValue ECHO_BULLET_PROJECTILE_PLAY_HOMING_SOUND;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_TARGETING_OWNER_MULTIPLIER;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_HOSTILE_MULTIPLIER;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_GLOWING_MULTIPLIER;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_LOS_MULTIPLIER;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_HEIGHT_PENALTY;

    public static Handling BULLET_HANDLING;
    public static ForgeConfigSpec.BooleanValue BULLET_PROJECTILE_RICOCHET;
    public static ForgeConfigSpec.DoubleValue BULLET_PROJECTILE_RICOCHET_ANGLE;
    public static ForgeConfigSpec.IntValue BULLET_PROJECTILE_RICOCHET_BOUNCES;
    public static ForgeConfigSpec.DoubleValue BULLET_PROJECTILE_RICOCHET_KEPT;
    public static Handling FIRE_BULLET_HANDLING;
    public static ForgeConfigSpec.IntValue FIRE_BULLET_PROJECTILE_STACK_SECONDS;
    public static ForgeConfigSpec.IntValue FIRE_BULLET_PROJECTILE_MAX_BURN_SECONDS;
    public static ForgeConfigSpec.DoubleValue FIRE_BULLET_PROJECTILE_BURST_DAMAGE;
    public static ForgeConfigSpec.DoubleValue FIRE_BULLET_PROJECTILE_BURST_RADIUS;
    public static ForgeConfigSpec.IntValue FIRE_BULLET_PROJECTILE_STACK_COOLDOWN;
    public static ForgeConfigSpec.BooleanValue FIRE_BULLET_PROJECTILE_EXTINGUISH;
    public static Handling HEAVY_BULLET_HANDLING;
    public static ForgeConfigSpec.DoubleValue HEAVY_BULLET_PROJECTILE_KNOCKED_OUT_RANGE;
    public static Handling GLOWING_BULLET_HANDLING;
    public static ForgeConfigSpec.DoubleValue GLOWING_BULLET_PROJECTILE_MARK_BONUS;
    public static Handling SHARP_BULLET_HANDLING;
    public static ForgeConfigSpec.DoubleValue SHARP_BULLET_PROJECTILE_ARMOR_IGNORED;
    public static Handling ECHO_BULLET_HANDLING;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_TURN_RATE;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_SEARCH_ANGLE;
    public static ForgeConfigSpec.BooleanValue ECHO_BULLET_PROJECTILE_HOSTILE_ONLY;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_WAVE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue ECHO_BULLET_PROJECTILE_WAVE_RADIUS;

    public record Handling(ForgeConfigSpec.DoubleValue damage, ForgeConfigSpec.DoubleValue knockback,
            ForgeConfigSpec.DoubleValue speed, ForgeConfigSpec.DoubleValue inaccuracy,
            ForgeConfigSpec.DoubleValue recoil, ForgeConfigSpec.DoubleValue pierceLoss,
            ForgeConfigSpec.DoubleValue penetration) {
        private static Handling define(ForgeConfigSpec.Builder builder, String name, double damage, double knockback,
                double speed, double inaccuracy, double recoil, double pierceLoss, double penetration) {
            return new Handling(
                    builder.comment("Multiplies the damage of the gun when it fires the " + name)
                            .defineInRange("Gun Damage Multiplier", damage, 0.0, 20.0),
                    builder.comment("Multiplies the knockback of the gun when it fires the " + name)
                            .defineInRange("Gun Knockback Multiplier", knockback, 0.0, 20.0),
                    builder.comment("Multiplies the projectile speed of the gun when it fires the " + name)
                            .defineInRange("Gun Speed Multiplier", speed, 0.05, 10.0),
                    builder.comment("Multiplies the inaccuracy of the gun when it fires the " + name
                            + " (lower = more precise)").defineInRange("Gun Inaccuracy Multiplier", inaccuracy, 0.0, 10.0),
                    builder.comment("Multiplies the recoil of the gun when it fires the " + name)
                            .defineInRange("Gun Recoil Multiplier", recoil, 0.0, 10.0),
                    builder.comment("Damage lost by the " + name + " for each target it goes through (0.25 = -25%)")
                            .defineInRange("Piercing Damage Loss", pierceLoss, 0.0, 1.0),
                    builder.comment("How well the " + name + " breaks fragile blocks and keeps its speed after them",
                            "Twice as much needs half of the speed and loses half of it")
                            .defineInRange("Block Penetration", penetration, 0.05, 20.0));
        }
    }

    public static ForgeConfigSpec.BooleanValue BULLET_THROUGH_LEAVES;
    public static ForgeConfigSpec.BooleanValue BULLET_BOUNCE_OFF_PROJECTILES;

    public static void register(ForgeConfigSpec.Builder builder) {
        builder.push("Bullet Flight");
        BULLET_THROUGH_LEAVES = builder
                .comment("Whether bullets go through leaves (block tag jaams_weaponry:bullet_passes), losing some speed")
                .define("Go Through Leaves", true);
        BULLET_BOUNCE_OFF_PROJECTILES = builder
                .comment("Whether bullets and the arrows, tridents and other bullets that they meet knock each other away")
                .define("Bounce Off Projectiles", true);
        builder.pop();

        builder.push("Bullet Projectile");
        BULLET_PROJECTILE_BASE_DAMAGE = builder.comment("Base damage dealt by the Bullet projectile")
                .defineInRange("Base Damage", 5.0, 0.5, 64.0);
        BULLET_PROJECTILE_BASE_KNOCKBACK = builder
                .comment("Base knockback strength applied to hit entities by the Bullet projectile")
                .defineInRange("Base Knockback", 0.15, 0.0, 4.0);
        BULLET_PROJECTILE_PIERCING_LEVEL = builder
                .comment("Number of additional entities the Bullet projectile can pierce through")
                .defineInRange("Piercing Level", 0, 0, 50);
        BULLET_PROJECTILE_IGNORE_TICKS = builder
                .comment("Initial ticks during which the Bullet projectile ignores collisions")
                .defineInRange("Ignore Ticks", 2, 0, 200);
        BULLET_PROJECTILE_ALLOW_CRITICALS = builder.comment("Whether the Bullet projectile can deal critical hits")
                .define("Critical Hits", true);
        BULLET_PROJECTILE_WATER_INERTIA = builder
                .comment("Water inertia factor for the Bullet projectile (lower = more slowdown)")
                .defineInRange("Water Inertia", 0.95, 0.0, 1.0);
        BULLET_PROJECTILE_HITBOX_WIDTH = builder.comment("Hitbox width of the Bullet projectile")
                .defineInRange("Hitbox Width", 0.15, 0.05, 1.0);
        BULLET_PROJECTILE_HITBOX_HEIGHT = builder.comment("Hitbox height of the Bullet projectile")
                .defineInRange("Hitbox Height", 0.15, 0.05, 1.0);
        BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT = builder
                .comment("Whether the Bullet projectile breaks on the last entity it can hit (it never breaks while it can still pierce)")
                .define("Break On Entity Hit", true);
        BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT = builder
                .comment("Whether the Bullet projectile breaks when it hits a block")
                .define("Break On Block Hit", true);
        BULLET_PROJECTILE_DISABLE_SHIELD = builder.comment("Whether the Bullet projectile can disable shields")
                .define("Disable Shield", false);
        BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED = builder
                .comment("Whether the Bullet projectile breaks when its piercing level is exhausted")
                .define("Break On Piercing Exhausted", true);
        BULLET_PROJECTILE_MAX_BLOCK_BREAKS = builder.comment("Most blocks the Bullet can break. Its speed usually runs out before")
                .defineInRange("Max Fragile Blocks", 8, 0, 64);
        BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS = builder
                .comment("Whether the Bullet projectile breaks after reaching max block breaks")
                .define("Break After Max Block Breaks", true);
        BULLET_PROJECTILE_MAX_TICKS_IN_AIR = builder
                .comment("Maximum ticks the Bullet projectile can exist while flying in air (0 = no limit)")
                .defineInRange("Max Ticks In Air", 100, 0, 800);
        BULLET_PROJECTILE_MAX_TICKS_IN_GROUND = builder
                .comment("Maximum ticks the Bullet projectile stays stuck in ground (0 = no limit)")
                .defineInRange("Max Ticks In Ground", 100, 0, 800);
        BULLET_PROJECTILE_COLOR = builder
                .comment("Color of the Bullet projectile in hexadecimal (examples: 0xFFFFD700, #FFFFD700 or FFFFD700)")
                .define("Color", "0xFFFFD700");
        BULLET_PROJECTILE_NO_GRAVITY_DURATION = builder
                .comment("Ticks the Bullet projectile ignores gravity (0 = always affected by gravity)")
                .defineInRange("No Gravity Duration", 60, 0, 1200);
        BULLET_PROJECTILE_INITIAL_NO_GRAVITY = builder.comment("Whether the Bullet projectile starts with no gravity")
                .define("Initial No Gravity", true);
        BULLET_HANDLING = Handling.define(builder, "Bullet", 1.0, 1.0, 1.2, 0.5, 1.0, 0.25, 1.0);
        BULLET_PROJECTILE_RICOCHET = builder
                .comment("Whether the Bullet bounces off blocks hit at a shallow angle, instead of ending there")
                .define("Bounce Off Blocks", false);
        BULLET_PROJECTILE_RICOCHET_ANGLE = builder
                .comment("Largest angle, in degrees between the path and the surface, that still bounces")
                .defineInRange("Ricochet Max Angle", 25.0, 0.0, 90.0);
        BULLET_PROJECTILE_RICOCHET_BOUNCES = builder
                .comment("How many times one Bullet can bounce")
                .defineInRange("Ricochet Max Bounces", 1, 0, 10);
        BULLET_PROJECTILE_RICOCHET_KEPT = builder
                .comment("Damage and speed kept after each bounce")
                .defineInRange("Ricochet Kept Power", 0.7, 0.1, 1.0);
        builder.pop();

        builder.push("Fire Bullet Projectile");
        FIRE_BULLET_PROJECTILE_BASE_DAMAGE = builder.comment("Base damage dealt by the Fire Bullet projectile")
                .defineInRange("Base Damage", 4.0, 0.5, 64.0);
        FIRE_BULLET_PROJECTILE_BASE_KNOCKBACK = builder
                .comment("Base knockback strength applied to hit entities by the Fire Bullet projectile")
                .defineInRange("Base Knockback", 0.10, 0.0, 4.0);
        FIRE_BULLET_PROJECTILE_PIERCING_LEVEL = builder
                .comment("Number of additional entities the Fire Bullet projectile can pierce through")
                .defineInRange("Piercing Level", 0, 0, 50);
        FIRE_BULLET_PROJECTILE_IGNORE_TICKS = builder
                .comment("Initial ticks during which the Fire Bullet projectile ignores collisions")
                .defineInRange("Ignore Ticks", 2, 0, 200);
        FIRE_BULLET_PROJECTILE_ALLOW_CRITICALS = builder
                .comment("Whether the Fire Bullet projectile can deal critical hits").define("Critical Hits", true);
        FIRE_BULLET_PROJECTILE_WATER_INERTIA = builder
                .comment("Water inertia factor for the Fire Bullet projectile (lower = more slowdown)")
                .defineInRange("Water Inertia", 0.60, 0.0, 1.0);
        FIRE_BULLET_PROJECTILE_HITBOX_WIDTH = builder.comment("Hitbox width of the Fire Bullet projectile")
                .defineInRange("Hitbox Width", 0.18, 0.05, 1.0);
        FIRE_BULLET_PROJECTILE_HITBOX_HEIGHT = builder.comment("Hitbox height of the Fire Bullet projectile")
                .defineInRange("Hitbox Height", 0.18, 0.05, 1.0);
        FIRE_BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT = builder
                .comment("Whether the Fire Bullet projectile breaks on the last entity it can hit (it never breaks while it can still pierce)")
                .define("Break On Entity Hit", true);
        FIRE_BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT = builder
                .comment("Whether the Fire Bullet projectile breaks when it hits a block")
                .define("Break On Block Hit", true);
        FIRE_BULLET_PROJECTILE_DISABLE_SHIELD = builder
                .comment("Whether the Fire Bullet projectile can disable shields").define("Disable Shield", false);
        FIRE_BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED = builder
                .comment("Whether the Fire Bullet projectile breaks when its piercing level is exhausted")
                .define("Break On Piercing Exhausted", true);
        FIRE_BULLET_PROJECTILE_MAX_BLOCK_BREAKS = builder
                .comment("Most blocks the Fire Bullet can break. Its speed usually runs out before")
                .defineInRange("Max Fragile Blocks", 6, 0, 64);
        FIRE_BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS = builder
                .comment("Whether the Fire Bullet projectile breaks after reaching max block breaks")
                .define("Break After Max Block Breaks", true);
        FIRE_BULLET_PROJECTILE_MAX_TICKS_IN_AIR = builder
                .comment("Maximum ticks the Fire Bullet projectile can exist while flying in air (0 = no limit)")
                .defineInRange("Max Ticks In Air", 100, 0, 800);
        FIRE_BULLET_PROJECTILE_MAX_TICKS_IN_GROUND = builder
                .comment("Maximum ticks the Fire Bullet projectile stays stuck in ground (0 = no limit)")
                .defineInRange("Max Ticks In Ground", 100, 0, 800);
        FIRE_BULLET_PROJECTILE_COLOR = builder.comment(
                "Color of the Fire Bullet projectile in hexadecimal (examples: 0xFFFF4500, #FFFF4500 or FFFF4500)")
                .define("Color", "0xFFFF4500");
        FIRE_BULLET_PROJECTILE_NO_GRAVITY_DURATION = builder
                .comment("Ticks the Fire Bullet projectile ignores gravity (0 = always affected by gravity)")
                .defineInRange("No Gravity Duration", 60, 0, 1200);
        FIRE_BULLET_PROJECTILE_INITIAL_NO_GRAVITY = builder
                .comment("Whether the Fire Bullet projectile starts with no gravity")
                .define("Initial No Gravity", true);
        FIRE_BULLET_PROJECTILE_IGNITE_BLOCKS = builder.comment("Whether the fire bullet ignites blocks on impact")
                .define("Ignite Blocks", true);
        FIRE_BULLET_PROJECTILE_IGNITE_FLAMMABLE_ONLY = builder
                .comment("If true, only ignites flammable blocks. If false, can place fire on any block")
                .define("Ignite Flammable Only", true);
        FIRE_BULLET_PROJECTILE_CAN_LIGHT_SPECIAL = builder
                .comment("Whether the fire bullet can light special blocks like campfires, candles and candle cakes")
                .define("Can Light Special Blocks", true);
        FIRE_BULLET_PROJECTILE_IGNITE_BLOCK_DURATION = builder.comment(
                "How long (in ticks) the fire lasts on ignited blocks. 20 ticks = 1 second. (0 = default fire behavior)")
                .defineInRange("Ignite Block Duration", 80, 0, 600);
        FIRE_BULLET_PROJECTILE_SET_ON_FIRE_SECONDS = builder
                .comment("How many seconds the hit entity will be set on fire (0 = no fire)")
                .defineInRange("Set Entity On Fire Seconds", 8, 0, 60);
        FIRE_BULLET_PROJECTILE_SHOW_LAVA_PARTICLES = builder
                .comment("Whether to show lava particles when hitting entities or blocks")
                .define("Show Lava Particles", true);
        FIRE_BULLET_HANDLING = Handling.define(builder, "Fire Bullet", 0.85, 1.0, 1.0, 1.0, 1.0, 0.25, 0.9);
        FIRE_BULLET_PROJECTILE_STACK_SECONDS = builder
                .comment("Seconds of fire added by each further hit on a target that is already burning")
                .defineInRange("Burn Stack Seconds", 4, 0, 60);
        FIRE_BULLET_PROJECTILE_MAX_BURN_SECONDS = builder
                .comment("Fire Bullets never push the fire of a target past this many seconds")
                .defineInRange("Max Burn Seconds", 20, 1, 300);
        FIRE_BULLET_PROJECTILE_BURST_DAMAGE = builder
                .comment("Damage of the small burst when hitting a target that is already burning (0 = no burst)")
                .defineInRange("Burst Damage", 3.0, 0.0, 50.0);
        FIRE_BULLET_PROJECTILE_BURST_RADIUS = builder
                .comment("Radius of the burst in blocks")
                .defineInRange("Burst Radius", 2.0, 0.5, 10.0);
        FIRE_BULLET_PROJECTILE_STACK_COOLDOWN = builder
                .comment("Ticks before the same target can stack fire and burst again, so the pellets of one shot count once")
                .defineInRange("Burst Cooldown", 5, 0, 200);
        FIRE_BULLET_PROJECTILE_EXTINGUISH = builder
                .comment("Whether water puts the Fire Bullet out: it still hits but no longer burns")
                .define("Extinguished By Water", true);
        builder.pop();

        builder.push("Heavy Bullet Projectile");
        HEAVY_BULLET_PROJECTILE_BASE_DAMAGE = builder.comment("Base damage dealt by the Heavy Bullet projectile")
                .defineInRange("Base Damage", 10.0, 0.5, 100.0);
        HEAVY_BULLET_PROJECTILE_BASE_KNOCKBACK = builder
                .comment("Base knockback strength applied to hit entities by the Heavy Bullet projectile")
                .defineInRange("Base Knockback", 0.45, 0.0, 6.0);
        HEAVY_BULLET_PROJECTILE_PIERCING_LEVEL = builder
                .comment("Number of additional entities the Heavy Bullet projectile can pierce through")
                .defineInRange("Piercing Level", 0, 0, 20);
        HEAVY_BULLET_PROJECTILE_IGNORE_TICKS = builder
                .comment("Initial ticks during which the Heavy Bullet projectile ignores collisions")
                .defineInRange("Ignore Ticks", 3, 0, 200);
        HEAVY_BULLET_PROJECTILE_ALLOW_CRITICALS = builder
                .comment("Whether the Heavy Bullet projectile can deal critical hits").define("Critical Hits", true);
        HEAVY_BULLET_PROJECTILE_WATER_INERTIA = builder
                .comment("Water inertia factor for the Heavy Bullet projectile (lower = more slowdown)")
                .defineInRange("Water Inertia", 0.85, 0.0, 1.0);
        HEAVY_BULLET_PROJECTILE_HITBOX_WIDTH = builder.comment("Hitbox width of the Heavy Bullet projectile")
                .defineInRange("Hitbox Width", 0.25, 0.05, 1.0);
        HEAVY_BULLET_PROJECTILE_HITBOX_HEIGHT = builder.comment("Hitbox height of the Heavy Bullet projectile")
                .defineInRange("Hitbox Height", 0.25, 0.05, 1.0);
        HEAVY_BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT = builder
                .comment("Whether the Heavy Bullet projectile breaks on the last entity it can hit (it never breaks while it can still pierce)")
                .define("Break On Entity Hit", true);
        HEAVY_BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT = builder
                .comment("Whether the Heavy Bullet projectile breaks when it hits a block")
                .define("Break On Block Hit", true);
        HEAVY_BULLET_PROJECTILE_DISABLE_SHIELD = builder
                .comment("Whether the Heavy Bullet projectile can disable shields").define("Disable Shield", true);
        HEAVY_BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED = builder
                .comment("Whether the Heavy Bullet projectile breaks when its piercing level is exhausted")
                .define("Break On Piercing Exhausted", true);
        HEAVY_BULLET_PROJECTILE_MAX_BLOCK_BREAKS = builder
                .comment("Most blocks the Heavy Bullet can break. Its speed usually runs out before")
                .defineInRange("Max Fragile Blocks", 16, 0, 64);
        HEAVY_BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS = builder
                .comment("Whether the Heavy Bullet projectile breaks after reaching max block breaks")
                .define("Break After Max Block Breaks", true);
        HEAVY_BULLET_PROJECTILE_MAX_TICKS_IN_AIR = builder
                .comment("Maximum ticks the Heavy Bullet projectile can exist while flying in air (0 = no limit)")
                .defineInRange("Max Ticks In Air", 100, 0, 800);
        HEAVY_BULLET_PROJECTILE_MAX_TICKS_IN_GROUND = builder
                .comment("Maximum ticks the Heavy Bullet projectile stays stuck in ground (0 = no limit)")
                .defineInRange("Max Ticks In Ground", 100, 0, 800);
        HEAVY_BULLET_PROJECTILE_COLOR = builder
                .comment("Color of the Heavy Bullet projectile in hexadecimal (examples: 0x696969, #696969 or 696969)")
                .define("Color", "0x696969");
        HEAVY_BULLET_PROJECTILE_NO_GRAVITY_DURATION = builder
                .comment("Ticks the Heavy Bullet projectile ignores gravity (0 = always affected by gravity)")
                .defineInRange("No Gravity Duration", 0, 0, 1200);
        HEAVY_BULLET_PROJECTILE_INITIAL_NO_GRAVITY = builder
                .comment("Whether the Heavy Bullet projectile starts with no gravity")
                .define("Initial No Gravity", false);
        HEAVY_BULLET_PROJECTILE_KNOCKED_OUT_DURATION = builder.comment("Duration of Knocked Out effect in ticks")
                .defineInRange("Knocked Out Duration", 60, 0, 600);
        HEAVY_BULLET_PROJECTILE_SHOW_IRON_PARTICLES = builder.comment("Whether to show iron ingot particles on hit")
                .define("Show Iron Particles", true);
        HEAVY_BULLET_HANDLING = Handling.define(builder, "Heavy Bullet", 1.5, 1.6, 0.5, 1.0, 1.5, 0.35, 2.5);
        HEAVY_BULLET_PROJECTILE_KNOCKED_OUT_RANGE = builder
                .comment("Within this many blocks from where it was fired the Heavy Bullet always knocks out; beyond, never (0 = never)")
                .defineInRange("Knocked Out Range", 10.0, 0.0, 128.0);
        builder.pop();

        builder.push("Glowing Bullet Projectile");
        GLOWING_BULLET_PROJECTILE_BASE_DAMAGE = builder.comment("Base damage dealt by the Glowing Bullet projectile")
                .defineInRange("Base Damage", 4.5, 0.5, 64.0);
        GLOWING_BULLET_PROJECTILE_BASE_KNOCKBACK = builder
                .comment("Base knockback strength applied to hit entities by the Glowing Bullet projectile")
                .defineInRange("Base Knockback", 0.12, 0.0, 4.0);
        GLOWING_BULLET_PROJECTILE_PIERCING_LEVEL = builder
                .comment("Number of additional entities the Glowing Bullet projectile can pierce through")
                .defineInRange("Piercing Level", 0, 0, 50);
        GLOWING_BULLET_PROJECTILE_IGNORE_TICKS = builder
                .comment("Initial ticks during which the Glowing Bullet projectile ignores collisions")
                .defineInRange("Ignore Ticks", 2, 0, 200);
        GLOWING_BULLET_PROJECTILE_ALLOW_CRITICALS = builder
                .comment("Whether the Glowing Bullet projectile can deal critical hits").define("Critical Hits", true);
        GLOWING_BULLET_PROJECTILE_WATER_INERTIA = builder
                .comment("Water inertia factor for the Glowing Bullet projectile (lower = more slowdown)")
                .defineInRange("Water Inertia", 0.92, 0.0, 1.0);
        GLOWING_BULLET_PROJECTILE_HITBOX_WIDTH = builder.comment("Hitbox width of the Glowing Bullet projectile")
                .defineInRange("Hitbox Width", 0.16, 0.05, 1.0);
        GLOWING_BULLET_PROJECTILE_HITBOX_HEIGHT = builder.comment("Hitbox height of the Glowing Bullet projectile")
                .defineInRange("Hitbox Height", 0.16, 0.05, 1.0);
        GLOWING_BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT = builder
                .comment("Whether the Glowing Bullet projectile breaks on the last entity it can hit (it never breaks while it can still pierce)")
                .define("Break On Entity Hit", true);
        GLOWING_BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT = builder
                .comment("Whether the Glowing Bullet projectile breaks when it hits a block")
                .define("Break On Block Hit", true);
        GLOWING_BULLET_PROJECTILE_DISABLE_SHIELD = builder
                .comment("Whether the Glowing Bullet projectile can disable shields").define("Disable Shield", false);
        GLOWING_BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED = builder
                .comment("Whether the Glowing Bullet projectile breaks when its piercing level is exhausted")
                .define("Break On Piercing Exhausted", true);
        GLOWING_BULLET_PROJECTILE_MAX_BLOCK_BREAKS = builder
                .comment("Most blocks the Glowing Bullet can break. Its speed usually runs out before")
                .defineInRange("Max Fragile Blocks", 6, 0, 64);
        GLOWING_BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS = builder
                .comment("Whether the Glowing Bullet projectile breaks after reaching max block breaks")
                .define("Break After Max Block Breaks", true);
        GLOWING_BULLET_PROJECTILE_MAX_TICKS_IN_AIR = builder
                .comment("Maximum ticks the Glowing Bullet projectile can exist while flying in air (0 = no limit)")
                .defineInRange("Max Ticks In Air", 100, 0, 800);
        GLOWING_BULLET_PROJECTILE_MAX_TICKS_IN_GROUND = builder
                .comment("Maximum ticks the Glowing Bullet projectile stays stuck in ground (0 = no limit)")
                .defineInRange("Max Ticks In Ground", 100, 0, 800);
        GLOWING_BULLET_PROJECTILE_COLOR = builder
                .comment(
                        "Color of the Glowing Bullet projectile in hexadecimal (examples: 0xDA70D6, #DA70D6 or DA70D6)")
                .define("Color", "0xDA70D6");
        GLOWING_BULLET_PROJECTILE_NO_GRAVITY_DURATION = builder
                .comment("Ticks the Glowing Bullet projectile ignores gravity (0 = always affected by gravity)")
                .defineInRange("No Gravity Duration", 60, 0, 1200);
        GLOWING_BULLET_PROJECTILE_INITIAL_NO_GRAVITY = builder
                .comment("Whether the Glowing Bullet projectile starts with no gravity")
                .define("Initial No Gravity", true);
        GLOWING_BULLET_PROJECTILE_GLOWING = builder
                .comment("Whether the Glowing Bullet projectile applies the Glowing effect to hit entities")
                .define("Glowing", true);
        GLOWING_BULLET_PROJECTILE_GLOW_DURATION = builder.comment("Duration of Glowing effect in ticks")
                .defineInRange("Glowing Duration", 200, 0, 1200);
        GLOWING_BULLET_PROJECTILE_SHOW_AMETHYST_PARTICLES = builder.comment("Whether to show amethyst particles on hit")
                .define("Show Amethyst Particles", true);
        GLOWING_BULLET_HANDLING = Handling.define(builder, "Glowing Bullet", 0.9, 1.0, 1.0, 1.0, 1.0, 0.25, 0.9);
        GLOWING_BULLET_PROJECTILE_MARK_BONUS = builder
                .comment("Extra damage that marked targets take from the bullets of whoever marked them (0.25 = +25%)")
                .defineInRange("Marked Damage Bonus", 0.25, 0.0, 5.0);
        builder.pop();

        builder.push("Sharp Bullet Projectile");
        SHARP_BULLET_PROJECTILE_BASE_DAMAGE = builder.comment("Base damage dealt by the Sharp Bullet projectile")
                .defineInRange("Base Damage", 5.5, 0.5, 80.0);
        SHARP_BULLET_PROJECTILE_BASE_KNOCKBACK = builder
                .comment("Base knockback strength applied to hit entities by the Sharp Bullet projectile")
                .defineInRange("Base Knockback", 0.18, 0.0, 4.0);
        SHARP_BULLET_PROJECTILE_PIERCING_LEVEL = builder
                .comment("Number of additional entities the Sharp Bullet projectile can pierce through")
                .defineInRange("Piercing Level", 16, 0, 50);
        SHARP_BULLET_PROJECTILE_IGNORE_TICKS = builder
                .comment("Initial ticks during which the Sharp Bullet projectile ignores collisions")
                .defineInRange("Ignore Ticks", 2, 0, 200);
        SHARP_BULLET_PROJECTILE_ALLOW_CRITICALS = builder
                .comment("Whether the Sharp Bullet projectile can deal critical hits").define("Critical Hits", true);
        SHARP_BULLET_PROJECTILE_WATER_INERTIA = builder
                .comment("Water inertia factor for the Sharp Bullet projectile (lower = more slowdown)")
                .defineInRange("Water Inertia", 0.90, 0.0, 1.0);
        SHARP_BULLET_PROJECTILE_HITBOX_WIDTH = builder.comment("Hitbox width of the Sharp Bullet projectile")
                .defineInRange("Hitbox Width", 0.12, 0.05, 1.0);
        SHARP_BULLET_PROJECTILE_HITBOX_HEIGHT = builder.comment("Hitbox height of the Sharp Bullet projectile")
                .defineInRange("Hitbox Height", 0.12, 0.05, 1.0);
        SHARP_BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT = builder
                .comment("Whether the Sharp Bullet projectile breaks on the last entity it can hit (it never breaks while it can still pierce)")
                .define("Break On Entity Hit", true);
        SHARP_BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT = builder
                .comment("Whether the Sharp Bullet projectile breaks when it hits a block")
                .define("Break On Block Hit", true);
        SHARP_BULLET_PROJECTILE_DISABLE_SHIELD = builder
                .comment("Whether the Sharp Bullet projectile can disable shields").define("Disable Shield", false);
        SHARP_BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED = builder
                .comment("Whether the Sharp Bullet projectile breaks when its piercing level is exhausted")
                .define("Break On Piercing Exhausted", true);
        SHARP_BULLET_PROJECTILE_MAX_BLOCK_BREAKS = builder
                .comment("Most blocks the Sharp Bullet can break. Its speed usually runs out before")
                .defineInRange("Max Fragile Blocks", 12, 0, 64);
        SHARP_BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS = builder
                .comment("Whether the Sharp Bullet projectile breaks after reaching max block breaks")
                .define("Break After Max Block Breaks", true);
        SHARP_BULLET_PROJECTILE_MAX_TICKS_IN_AIR = builder
                .comment("Maximum ticks the Sharp Bullet projectile can exist while flying in air (0 = no limit)")
                .defineInRange("Max Ticks In Air", 100, 0, 800);
        SHARP_BULLET_PROJECTILE_MAX_TICKS_IN_GROUND = builder
                .comment("Maximum ticks the Sharp Bullet projectile stays stuck in ground (0 = no limit)")
                .defineInRange("Max Ticks In Ground", 100, 0, 800);
        SHARP_BULLET_PROJECTILE_COLOR = builder.comment(
                "Color of the Sharp Bullet projectile in hexadecimal (examples: 0xFF00FFFF, #FF00FFFF or FF00FFFF)")
                .define("Color", "0xFF00FFFF");
        SHARP_BULLET_PROJECTILE_NO_GRAVITY_DURATION = builder
                .comment("Ticks the Sharp Bullet projectile ignores gravity (0 = always affected by gravity)")
                .defineInRange("No Gravity Duration", 60, 0, 1200);
        SHARP_BULLET_PROJECTILE_INITIAL_NO_GRAVITY = builder
                .comment("Whether the Sharp Bullet projectile starts with no gravity")
                .define("Initial No Gravity", true);
        SHARP_BULLET_PROJECTILE_SHOW_PRISMARINE_PARTICLES = builder
                .comment("Whether its impacts throw sparks").define("Show Prismarine Particles", true);
        SHARP_BULLET_HANDLING = Handling.define(builder, "Sharp Bullet", 0.9, 1.0, 1.0, 1.0, 1.0, 0.15, 1.6);
        SHARP_BULLET_PROJECTILE_ARMOR_IGNORED = builder
                .comment("Part of the armor of the target that the Sharp Bullet always ignores (0.0 - 1.0)")
                .defineInRange("Armor Ignored", 0.4, 0.0, 1.0);
        builder.pop();

        builder.push("Echo Bullet Projectile");
        ECHO_BULLET_PROJECTILE_BASE_DAMAGE = builder.comment("Base damage dealt by the Echo Bullet projectile")
                .defineInRange("Base Damage", 5.5, 0.5, 64.0);
        ECHO_BULLET_PROJECTILE_BASE_KNOCKBACK = builder
                .comment("Base knockback strength applied to hit entities by the Echo Bullet projectile")
                .defineInRange("Base Knockback", 0.20, 0.0, 4.0);
        ECHO_BULLET_PROJECTILE_PIERCING_LEVEL = builder
                .comment("Number of additional entities the Echo Bullet projectile can pierce through")
                .defineInRange("Piercing Level", 0, 0, 50);
        ECHO_BULLET_PROJECTILE_IGNORE_TICKS = builder
                .comment("Initial ticks during which the Echo Bullet projectile ignores collisions")
                .defineInRange("Ignore Ticks", 2, 0, 200);
        ECHO_BULLET_PROJECTILE_ALLOW_CRITICALS = builder
                .comment("Whether the Echo Bullet projectile can deal critical hits").define("Critical Hits", true);
        ECHO_BULLET_PROJECTILE_WATER_INERTIA = builder
                .comment("Water inertia factor for the Echo Bullet projectile (lower = more slowdown)")
                .defineInRange("Water Inertia", 0.88, 0.0, 1.0);
        ECHO_BULLET_PROJECTILE_HITBOX_WIDTH = builder.comment("Hitbox width of the Echo Bullet projectile")
                .defineInRange("Hitbox Width", 0.14, 0.05, 1.0);
        ECHO_BULLET_PROJECTILE_HITBOX_HEIGHT = builder.comment("Hitbox height of the Echo Bullet projectile")
                .defineInRange("Hitbox Height", 0.14, 0.05, 1.0);
        ECHO_BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT = builder
                .comment("Whether the Echo Bullet projectile breaks on the last entity it can hit (it never breaks while it can still pierce)")
                .define("Break On Entity Hit", true);
        ECHO_BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT = builder
                .comment("Whether the Echo Bullet projectile breaks when it hits a block")
                .define("Break On Block Hit", true);
        ECHO_BULLET_PROJECTILE_DISABLE_SHIELD = builder
                .comment("Whether the Echo Bullet projectile can disable shields").define("Disable Shield", false);
        ECHO_BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED = builder
                .comment("Whether the Echo Bullet projectile breaks when its piercing level is exhausted")
                .define("Break On Piercing Exhausted", true);
        ECHO_BULLET_PROJECTILE_MAX_BLOCK_BREAKS = builder
                .comment("Most blocks the Echo Bullet can break. Its speed usually runs out before")
                .defineInRange("Max Fragile Blocks", 8, 0, 64);
        ECHO_BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS = builder
                .comment("Whether the Echo Bullet projectile breaks after reaching max block breaks")
                .define("Break After Max Block Breaks", true);
        ECHO_BULLET_PROJECTILE_MAX_TICKS_IN_AIR = builder
                .comment("Maximum ticks the Echo Bullet projectile can exist while flying in air (0 = no limit)")
                .defineInRange("Max Ticks In Air", 100, 0, 800);
        ECHO_BULLET_PROJECTILE_MAX_TICKS_IN_GROUND = builder
                .comment("Maximum ticks the Echo Bullet projectile stays stuck in ground (0 = no limit)")
                .defineInRange("Max Ticks In Ground", 100, 0, 800);
        ECHO_BULLET_PROJECTILE_COLOR = builder.comment(
                "Color of the Echo Bullet projectile in hexadecimal (examples: 0xFF008B8B, #FF008B8B or FF008B8B)")
                .define("Color", "0xFF008B8B");
        ECHO_BULLET_PROJECTILE_NO_GRAVITY_DURATION = builder
                .comment("Ticks the Echo Bullet projectile ignores gravity (0 = always affected by gravity)")
                .defineInRange("No Gravity Duration", 60, 0, 1200);
        ECHO_BULLET_PROJECTILE_INITIAL_NO_GRAVITY = builder
                .comment("Whether the Echo Bullet projectile starts with no gravity")
                .define("Initial No Gravity", true);
        ECHO_BULLET_PROJECTILE_HOMING = builder.comment("Whether the Echo Bullet projectile can homing")
                .define("Homing", true);
        ECHO_BULLET_PROJECTILE_HOMING_SPEED = builder.comment("Homing speed (higher = faster tracking)")
                .defineInRange("Homing Speed", 1.6, 0.5, 4.0);
        ECHO_BULLET_PROJECTILE_SEARCH_RANGE = builder.comment("Homing search range for targets")
                .defineInRange("Search Range", 16.0, 4.0, 40.0);
        ECHO_BULLET_PROJECTILE_SHOW_ECHO_SHARD_PARTICLES = builder.comment("Whether its impacts throw sparks")
                .define("Show Echo Shard Particles", true);
        ECHO_BULLET_PROJECTILE_IGNORED_ENTITIES = builder
                .comment("List of entity types the Echo Bullet projectile should ignore")
                .defineList("Ignored Entities", List.of("minecraft:armor_stand"), obj -> obj instanceof String);
        ECHO_BULLET_PROJECTILE_PLAY_HOMING_SOUND = builder.comment("Whether to play sound while homing towards target")
                .define("Play Homing Sound", true);
        ECHO_BULLET_PROJECTILE_TARGETING_OWNER_MULTIPLIER = builder
                .comment("Multiplier for targets that are attacking the owner (lower = higher priority)")
                .defineInRange("Targeting Owner Multiplier", 0.05, 0.01, 1.0);
        ECHO_BULLET_PROJECTILE_HOSTILE_MULTIPLIER = builder
                .comment("Multiplier for hostile or angry mobs (lower = higher priority)")
                .defineInRange("Hostile Multiplier", 0.25, 0.01, 1.0);
        ECHO_BULLET_PROJECTILE_GLOWING_MULTIPLIER = builder
                .comment("Multiplier for entities with Glowing effect (lower = higher priority)")
                .defineInRange("Glowing Multiplier", 0.15, 0.01, 1.0);
        ECHO_BULLET_PROJECTILE_LOS_MULTIPLIER = builder
                .comment("Multiplier when the projectile has clear line of sight to target (lower = higher priority)")
                .defineInRange("Line of Sight Multiplier", 0.4, 0.01, 1.0);
        ECHO_BULLET_PROJECTILE_HEIGHT_PENALTY = builder
                .comment("Height difference penalty multiplier (higher = stronger penalty for vertical distance)")
                .defineInRange("Height Penalty", 8.0, 0.0, 50.0);
        ECHO_BULLET_HANDLING = Handling.define(builder, "Echo Bullet", 0.8, 1.0, 1.0, 1.0, 1.0, 0.25, 1.0);
        ECHO_BULLET_PROJECTILE_TURN_RATE = builder
                .comment("Degrees per tick the Echo Bullet can turn towards its target (higher = tighter curve)")
                .defineInRange("Turn Rate", 25.0, 1.0, 180.0);
        ECHO_BULLET_PROJECTILE_SEARCH_ANGLE = builder
                .comment("Only targets within this angle, in degrees from where the bullet flies, are chased (180 = all around)")
                .defineInRange("Search Angle", 80.0, 5.0, 180.0);
        ECHO_BULLET_PROJECTILE_HOSTILE_ONLY = builder
                .comment("Only chase hostile mobs, enemy players, whatever is attacking the owner and whatever is glowing. When off they still go first, and allies and pets are never chased")
                .define("Chase Only Threats", false);
        ECHO_BULLET_PROJECTILE_WAVE_DAMAGE = builder
                .comment("Damage of the sonic wave released on impact, it ignores armor (0 = no wave)")
                .defineInRange("Wave Damage", 2.0, 0.0, 50.0);
        ECHO_BULLET_PROJECTILE_WAVE_RADIUS = builder
                .comment("Radius of the sonic wave in blocks")
                .defineInRange("Wave Radius", 2.5, 0.5, 10.0);
        builder.pop();
    }
}
