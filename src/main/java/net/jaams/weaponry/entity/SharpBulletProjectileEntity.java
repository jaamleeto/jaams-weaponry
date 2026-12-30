package net.jaams.weaponry.entity;

import net.minecraft.world.phys.Vec3;
import net.jaams.weaponry.component.projectile.BaseBulletProjectileEntity;
import net.jaams.weaponry.configuration.common.ProjectileBulletConfig;
import net.jaams.weaponry.gun.helper.BulletMath;
import net.jaams.weaponry.init.ModEntities;
import net.jaams.weaponry.init.ModItems;
import net.jaams.weaponry.util.ModProjectiles;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PlayMessages;

public class SharpBulletProjectileEntity extends BaseBulletProjectileEntity {
    public SharpBulletProjectileEntity(PlayMessages.SpawnEntity packet, Level world) {
        super(ModEntities.SHARP_BULLET_PROJECTILE.get(), world);
        initializeProperties();
    }

    public SharpBulletProjectileEntity(EntityType<? extends SharpBulletProjectileEntity> type, Level world) {
        super(type, world);
        initializeProperties();
    }

    public SharpBulletProjectileEntity(EntityType<? extends SharpBulletProjectileEntity> type, double x, double y,
            double z, Level world) {
        super(type, x, y, z, world);
        initializeProperties();
    }

    public SharpBulletProjectileEntity(EntityType<? extends SharpBulletProjectileEntity> type, LivingEntity entity,
            Level world) {
        super(type, entity, world);
        initializeProperties();
    }

    public SharpBulletProjectileEntity(Level world, LivingEntity shooter, ItemStack gunItem) {
        super(ModEntities.SHARP_BULLET_PROJECTILE.get(), shooter, world, gunItem);
        initializeProperties();
    }

    private void initializeProperties() {
        ItemStack gun = this.getGunItem();
        this.setBulletDamage(
                ModProjectiles.getBaseDamage(gun, ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_BASE_DAMAGE.get()));
        this.setBulletKnockback(ModProjectiles.getBaseKnockback(gun,
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_BASE_KNOCKBACK.get()));
        this.setPiercingLevel(ModProjectiles.getPiercingLevel(gun,
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_PIERCING_LEVEL.get()));
        this.setColor(ModProjectiles.getColor(gun, ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_COLOR));
    }

    @Override
    protected void spawnTrail(Vec3 start, Vec3 direction, double length) {
        dots(start, direction, length, 0.08D, 0.035F, 0xE4FFFF, getColor());
        dots(start, direction, length, 0.15D, 0.05F, getColor(), 0x2B3BFF);
    }

    @Override
    protected ProjectileBulletConfig.Handling getHandling() {
        return ProjectileBulletConfig.SHARP_BULLET_HANDLING;
    }

    @Override
    protected float getDefaultHitboxWidth() {
        return ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_HITBOX_WIDTH.get().floatValue();
    }

    @Override
    protected float getDefaultHitboxHeight() {
        return ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_HITBOX_HEIGHT.get().floatValue();
    }

    @Override
    protected double getDefaultWaterInertia() {
        return ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_WATER_INERTIA.get();
    }

    @Override
    public ItemStack getDefaultGunItem() {
        return new ItemStack(ModItems.GOLDEN_PISTOL.get());
    }

    @Override
    public ItemStack getDefaultBulletItem() {
        return new ItemStack(ModItems.BULLET.get());
    }

    @Override
    protected SoundEvent getHitSound() {
        return ModProjectiles.getCustomProjectileSound(this.getGunItem(), "ProjectileHitSound", "projectile_hit",
                "bullet_hit", SoundEvents.TRIDENT_HIT, (projectileEntry) -> projectileEntry.hit_sound);
    }

    @Override
    protected SoundEvent getGroundSound() {
        return ModProjectiles.getCustomProjectileSound(this.getGunItem(), "ProjectileGroundSound", "projectile_ground",
                "bullet_ground", SoundEvents.TRIDENT_HIT_GROUND, (projectileEntry) -> projectileEntry.ground_sound);
    }

    @Override
    protected float prepareHit(Entity target, float damage) {
        if (target instanceof LivingEntity living) {
            return (float) BulletMath.ignoreArmor(damage, living.getArmorValue(),
                    living.getAttributeValue(Attributes.ARMOR_TOUGHNESS),
                    ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_ARMOR_IGNORED.get());
        }
        return damage;
    }

    @Override
    protected boolean showsSparks() {
        return ModProjectiles.getShowPrismarineParticles(this.getGunItem(),
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_SHOW_PRISMARINE_PARTICLES.get());
    }

    @Override
    protected float getMarkSize() {
        return 0.1875F;
    }

    @Override
    public int getMaxTicksInAir() {
        return ModProjectiles.getMaxTicksInAir(this.getGunItem(),
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_MAX_TICKS_IN_AIR.get());
    }

    @Override
    public int getMaxTicksInGround() {
        return ModProjectiles.getMaxTicksInGround(this.getGunItem(),
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_MAX_TICKS_IN_GROUND.get());
    }

    @Override
    public int getNoGravityDuration() {
        return ModProjectiles.getNoGravityDuration(this.getGunItem(),
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_NO_GRAVITY_DURATION.get());
    }

    @Override
    public boolean hasInitialNoGravity() {
        return ModProjectiles.hasInitialNoGravity(this.getGunItem(),
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_INITIAL_NO_GRAVITY.get());
    }

    @Override
    protected boolean shouldBreakOnEntityHit() {
        return ModProjectiles.shouldBreakOnEntityHit(this.getGunItem(),
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT.get());
    }

    @Override
    protected boolean shouldBreakOnBlockHit() {
        return ModProjectiles.shouldBreakOnBlockHit(this.getGunItem(),
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT.get());
    }

    @Override
    protected boolean shouldBreakOnPiercingExhausted() {
        return ModProjectiles.shouldBreakOnPiercingExhausted(this.getGunItem(),
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED.get());
    }

    @Override
    protected boolean shouldBreakAfterMaxBlockBreaks() {
        return ModProjectiles.shouldBreakAfterMaxBlockBreaks(this.getGunItem(),
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS.get());
    }

    @Override
    public int getMaxBlockBreaks() {
        return ModProjectiles.getMaxBlockBreaks(this.getGunItem(),
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_MAX_BLOCK_BREAKS.get());
    }

    @Override
    public boolean canDisableShield(ItemStack shield, LivingEntity shieldHolder, Entity owner) {
        return ModProjectiles.canDisableShield(this.getGunItem(),
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_DISABLE_SHIELD.get());
    }

    @Override
    public int getShieldDisableCooldownTicks() {
        return ModProjectiles.getShieldDisableCooldownTicks(this.getGunItem(), 100);
    }

    @Override
    public int getIgnoreHitTicks() {
        return ModProjectiles.getIgnoreHitTicks(this.getGunItem(),
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_IGNORE_TICKS.get());
    }

    @Override
    public boolean isCritical() {
        if (!ModProjectiles.getAllowCriticals(this.getGunItem(),
                ProjectileBulletConfig.SHARP_BULLET_PROJECTILE_ALLOW_CRITICALS.get())) {
            return false;
        }
        return super.isCritical();
    }
}
