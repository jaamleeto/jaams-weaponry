package net.jaams.weaponry.entity;

import net.jaams.weaponry.component.projectile.BaseBulletProjectileEntity;
import net.jaams.weaponry.configuration.common.ProjectileBulletConfig;
import net.jaams.weaponry.gun.helper.BulletMath;
import net.jaams.weaponry.init.ModEntities;
import net.jaams.weaponry.registry.BottomItems;
import net.jaams.weaponry.registry.GoldenItems;
import net.jaams.weaponry.util.ModProjectiles;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

public class BulletProjectileEntity extends BaseBulletProjectileEntity {
    private int bounces = 0;

    public BulletProjectileEntity(PlayMessages.SpawnEntity packet, Level world) {
        super(ModEntities.BULLET_PROJECTILE.get(), world);
        initializeProperties();
    }

    public BulletProjectileEntity(EntityType<? extends BulletProjectileEntity> type, Level world) {
        super(type, world);
        initializeProperties();
    }

    public BulletProjectileEntity(EntityType<? extends BulletProjectileEntity> type, double x, double y, double z,
            Level world) {
        super(type, x, y, z, world);
        initializeProperties();
    }

    public BulletProjectileEntity(EntityType<? extends BulletProjectileEntity> type, LivingEntity entity, Level world) {
        super(type, entity, world);
        initializeProperties();
    }

    public BulletProjectileEntity(Level world, LivingEntity shooter, ItemStack gunItem) {
        super(ModEntities.BULLET_PROJECTILE.get(), shooter, world, gunItem);
        initializeProperties();
    }

    private void initializeProperties() {
        ItemStack gun = this.getGunItem();
        this.setBulletDamage(
                ModProjectiles.getBaseDamage(gun, ProjectileBulletConfig.BULLET_PROJECTILE_BASE_DAMAGE.get()));
        this.setBulletKnockback(
                ModProjectiles.getBaseKnockback(gun, ProjectileBulletConfig.BULLET_PROJECTILE_BASE_KNOCKBACK.get()));
        this.setPiercingLevel(
                ModProjectiles.getPiercingLevel(gun, ProjectileBulletConfig.BULLET_PROJECTILE_PIERCING_LEVEL.get()));
        this.setColor(ModProjectiles.getColor(gun, ProjectileBulletConfig.BULLET_PROJECTILE_COLOR));
    }

    @Override
    protected ProjectileBulletConfig.Handling getHandling() {
        return ProjectileBulletConfig.BULLET_HANDLING;
    }

    @Override
    protected float getDefaultHitboxWidth() {
        return ProjectileBulletConfig.BULLET_PROJECTILE_HITBOX_WIDTH.get().floatValue();
    }

    @Override
    protected float getDefaultHitboxHeight() {
        return ProjectileBulletConfig.BULLET_PROJECTILE_HITBOX_HEIGHT.get().floatValue();
    }

    @Override
    protected double getDefaultWaterInertia() {
        return ProjectileBulletConfig.BULLET_PROJECTILE_WATER_INERTIA.get();
    }

    @Override
    public ItemStack getDefaultGunItem() {
        return new ItemStack(GoldenItems.GOLDEN_PISTOL.get());
    }

    @Override
    public ItemStack getDefaultBulletItem() {
        return new ItemStack(BottomItems.BULLET.get());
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
    protected Vec3 bounceOffBlock(BlockHitResult hit, BlockState state) {
        if (!ProjectileBulletConfig.BULLET_PROJECTILE_RICOCHET.get() || this.hasImpacted()
                || this.bounces >= ProjectileBulletConfig.BULLET_PROJECTILE_RICOCHET_BOUNCES.get()) {
            return null;
        }
        Vec3 motion = this.getDeltaMovement();
        Vec3 path = motion.normalize();
        Direction face = hit.getDirection();
        double[] normal = { face.getStepX(), face.getStepY(), face.getStepZ() };
        if (path.lengthSqr() < 0.5D || BulletMath.grazingAngle(new double[] { path.x, path.y, path.z },
                normal) > ProjectileBulletConfig.BULLET_PROJECTILE_RICOCHET_ANGLE.get()) {
            return null;
        }
        double kept = ProjectileBulletConfig.BULLET_PROJECTILE_RICOCHET_KEPT.get();
        double[] bounced = BulletMath.reflect(new double[] { motion.x, motion.y, motion.z }, normal);
        this.bounces++;
        if (this.level() instanceof ServerLevel server) {
            Vec3 point = hit.getLocation();
            this.setBulletDamage((float) (this.bulletDamage * kept));
            state.onProjectileHit(server, state, hit, this);
            sendSparks(server, point, 8);
            server.playSound(null, point.x, point.y, point.z, SoundEvents.CHAIN_BREAK, SoundSource.NEUTRAL, 0.8F,
                    1.7F + this.random.nextFloat() * 0.3F);
        }
        return new Vec3(bounced[0], bounced[1], bounced[2]).scale(kept);
    }

    @Override
    public int getMaxTicksInAir() {
        return ModProjectiles.getMaxTicksInAir(this.getGunItem(),
                ProjectileBulletConfig.BULLET_PROJECTILE_MAX_TICKS_IN_AIR.get());
    }

    @Override
    public int getMaxTicksInGround() {
        return ModProjectiles.getMaxTicksInGround(this.getGunItem(),
                ProjectileBulletConfig.BULLET_PROJECTILE_MAX_TICKS_IN_GROUND.get());
    }

    @Override
    public int getNoGravityDuration() {
        return ModProjectiles.getNoGravityDuration(this.getGunItem(),
                ProjectileBulletConfig.BULLET_PROJECTILE_NO_GRAVITY_DURATION.get());
    }

    @Override
    public boolean hasInitialNoGravity() {
        return ModProjectiles.hasInitialNoGravity(this.getGunItem(),
                ProjectileBulletConfig.BULLET_PROJECTILE_INITIAL_NO_GRAVITY.get());
    }

    @Override
    protected boolean shouldBreakOnEntityHit() {
        return ModProjectiles.shouldBreakOnEntityHit(this.getGunItem(),
                ProjectileBulletConfig.BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT.get());
    }

    @Override
    protected boolean shouldBreakOnBlockHit() {
        return ModProjectiles.shouldBreakOnBlockHit(this.getGunItem(),
                ProjectileBulletConfig.BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT.get());
    }

    @Override
    protected boolean shouldBreakOnPiercingExhausted() {
        return ModProjectiles.shouldBreakOnPiercingExhausted(this.getGunItem(),
                ProjectileBulletConfig.BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED.get());
    }

    @Override
    protected boolean shouldBreakAfterMaxBlockBreaks() {
        return ModProjectiles.shouldBreakAfterMaxBlockBreaks(this.getGunItem(),
                ProjectileBulletConfig.BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS.get());
    }

    @Override
    public int getMaxBlockBreaks() {
        return ModProjectiles.getMaxBlockBreaks(this.getGunItem(),
                ProjectileBulletConfig.BULLET_PROJECTILE_MAX_BLOCK_BREAKS.get());
    }

    @Override
    public boolean canDisableShield(ItemStack shield, LivingEntity shieldHolder, Entity owner) {
        return ModProjectiles.canDisableShield(this.getGunItem(),
                ProjectileBulletConfig.BULLET_PROJECTILE_DISABLE_SHIELD.get());
    }

    @Override
    public int getShieldDisableCooldownTicks() {
        return ModProjectiles.getShieldDisableCooldownTicks(this.getGunItem(), 100);
    }

    @Override
    public int getIgnoreHitTicks() {
        return ModProjectiles.getIgnoreHitTicks(this.getGunItem(),
                ProjectileBulletConfig.BULLET_PROJECTILE_IGNORE_TICKS.get());
    }

    @Override
    public boolean isCritical() {
        if (!ModProjectiles.getAllowCriticals(this.getGunItem(),
                ProjectileBulletConfig.BULLET_PROJECTILE_ALLOW_CRITICALS.get())) {
            return false;
        }
        return super.isCritical();
    }
}
