package net.jaams.weaponry.entity;

import net.minecraft.world.phys.Vec3;
import net.jaams.weaponry.component.projectile.BaseBulletProjectileEntity;
import net.jaams.weaponry.configuration.common.ProjectileBulletConfig;
import net.jaams.weaponry.gun.helper.BulletEffects;
import net.jaams.weaponry.handler.gun.BulletFireHandler;
import net.jaams.weaponry.init.ModEntities;
import net.jaams.weaponry.registry.BottomItems;
import net.jaams.weaponry.registry.GoldenItems;
import net.jaams.weaponry.util.ModProjectiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.network.PlayMessages;

public class FireBulletProjectileEntity extends BaseBulletProjectileEntity {
    private static final String LAST_FIRE = "JaamsFireBullet";

    private boolean extinguished = false;
    private boolean targetWasBurning = false;

    public FireBulletProjectileEntity(PlayMessages.SpawnEntity packet, Level world) {
        super(ModEntities.FIRE_BULLET_PROJECTILE.get(), world);
        this.fireImmune();
        initializeProperties();
    }

    public FireBulletProjectileEntity(EntityType<? extends FireBulletProjectileEntity> type, Level world) {
        super(type, world);
        this.fireImmune();
        initializeProperties();
    }

    public FireBulletProjectileEntity(EntityType<? extends FireBulletProjectileEntity> type, double x, double y,
            double z, Level world) {
        super(type, x, y, z, world);
        this.fireImmune();
        initializeProperties();
    }

    public FireBulletProjectileEntity(EntityType<? extends FireBulletProjectileEntity> type, LivingEntity entity,
            Level world) {
        super(type, entity, world);
        this.fireImmune();
        initializeProperties();
    }

    public FireBulletProjectileEntity(Level world, LivingEntity shooter, ItemStack gunItem) {
        super(ModEntities.FIRE_BULLET_PROJECTILE.get(), shooter, world, gunItem);
        this.fireImmune();
        initializeProperties();
    }

    private void initializeProperties() {
        ItemStack gun = this.getGunItem();
        this.setBulletDamage(
                ModProjectiles.getBaseDamage(gun, ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_BASE_DAMAGE.get()));
        this.setBulletKnockback(ModProjectiles.getBaseKnockback(gun,
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_BASE_KNOCKBACK.get()));
        this.setPiercingLevel(ModProjectiles.getPiercingLevel(gun,
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_PIERCING_LEVEL.get()));
        this.setColor(ModProjectiles.getColor(gun, ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_COLOR));
    }

    @Override
    protected void spawnTrail(Vec3 start, Vec3 direction, double length) {
        if (this.extinguished) {
            along(start, direction, length, 0.9D, (point) -> level().addParticle(ParticleTypes.SMOKE, point.x, point.y,
                    point.z, 0.0D, 0.01D, 0.0D));
            return;
        }
        dots(start, direction, length, 0.2D, 0.07F, 0xFFB43C, 0xC22A10);
        dots(start, direction, length, 0.3D, 0.095F, 0xE8641E, 0x4A1410);
        along(start, direction, length, 1.3D, (point) -> level().addParticle(ParticleTypes.SMALL_FLAME, point.x, point.y,
                point.z, (random.nextDouble() - 0.5D) * 0.03D, 0.01D, (random.nextDouble() - 0.5D) * 0.03D));
    }

    @Override
    protected ProjectileBulletConfig.Handling getHandling() {
        return ProjectileBulletConfig.FIRE_BULLET_HANDLING;
    }

    @Override
    protected float getDefaultHitboxWidth() {
        return ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_HITBOX_WIDTH.get().floatValue();
    }

    @Override
    protected float getDefaultHitboxHeight() {
        return ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_HITBOX_HEIGHT.get().floatValue();
    }

    @Override
    protected double getDefaultWaterInertia() {
        return ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_WATER_INERTIA.get();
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
    public void tick() {
        super.tick();
        if (!this.extinguished && this.isInWater() && !this.isRemoved()
                && ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_EXTINGUISH.get()) {
            this.extinguished = true;
            if (level() instanceof ServerLevel server) {
                this.setColor(0x4A4A4A);
                server.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 6, 0.1D, 0.1D, 0.1D, 0.02D);
                this.playSound(SoundEvents.FIRE_EXTINGUISH, 0.4F, 1.6F);
            }
        }
    }

    @Override
    protected float prepareHit(Entity target, float damage) {
        this.targetWasBurning = target.isOnFire();
        return super.prepareHit(target, damage);
    }

    private void stackFire(LivingEntity target) {
        int most = ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_MAX_BURN_SECONDS.get() * 20;
        int burning = target.getRemainingFireTicks();
        int stacked = Math.min(most,
                burning + ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_STACK_SECONDS.get() * 20);
        if (stacked > burning) {
            target.setRemainingFireTicks(stacked);
        }
    }

    private void burst(LivingEntity target) {
        float damage = ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_BURST_DAMAGE.get().floatValue();
        if (damage <= 0.0F || !(level() instanceof ServerLevel server)) {
            return;
        }
        double radius = ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_BURST_RADIUS.get();
        Entity owner = this.getOwner();
        for (LivingEntity near : server.getEntitiesOfClass(LivingEntity.class,
                target.getBoundingBox().inflate(radius), LivingEntity::isAlive)) {
            if (near != target && BulletEffects.isFriendly(owner, near)) {
                continue;
            }
            near.hurt(damageSources().explosion(this, owner), damage);
            near.invulnerableTime = 0;
        }
        double y = target.getY() + target.getBbHeight() * 0.5D;
        server.sendParticles(ParticleTypes.FLAME, target.getX(), y, target.getZ(), 24, 0.25D, 0.3D, 0.25D, 0.09D);
        server.sendParticles(ParticleTypes.EXPLOSION, target.getX(), y, target.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        server.playSound(null, target.getX(), y, target.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.NEUTRAL, 0.4F,
                1.7F);
    }

    @Override
    protected void applyHitEffects(Entity entity, EntityHitResult hitResult) {
        if (this.extinguished) {
            return;
        }
        if (entity instanceof LivingEntity living && BulletEffects.ready(living, LAST_FIRE,
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_STACK_COOLDOWN.get())) {
            if (this.targetWasBurning) {
                stackFire(living);
                burst(living);
            } else {
                int fireSeconds = ModProjectiles.getSetOnFireSeconds(this.getGunItem(),
                        ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_SET_ON_FIRE_SECONDS.get());
                if (fireSeconds > 0) {
                    living.setSecondsOnFire(fireSeconds);
                }
            }
        }
        boolean showParticles = ModProjectiles.getShowLavaParticles(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_SHOW_LAVA_PARTICLES.get());
        if (showParticles && level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY(), this.getZ(), 5, 0.2, 0.2, 0.2,
                    0.05);
        }
    }

    @Override
    protected void applyBlockHitEffects(BlockPos pos, BlockState state, BlockHitResult hitResult) {
        if (this.extinguished) {
            return;
        }
        Level level = level();
        Direction direction = hitResult.getDirection();
        boolean igniteBlocks = ModProjectiles.getIgniteBlocks(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_IGNITE_BLOCKS.get());
        boolean flammableOnly = ModProjectiles.getIgniteFlammableOnly(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_IGNITE_FLAMMABLE_ONLY.get());
        boolean canLightSpecial = ModProjectiles.getCanLightSpecialBlocks(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_CAN_LIGHT_SPECIAL.get());
        if (canLightSpecial
                && (CampfireBlock.canLight(state) || CandleBlock.canLight(state) || CandleCakeBlock.canLight(state))) {
            BlockState newState = state.setValue(BlockStateProperties.LIT, Boolean.TRUE);
            level.setBlock(pos, newState, 11);
            level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
        }
        if (igniteBlocks) {
            boolean shouldIgnite = !flammableOnly || state.isFlammable(level, pos, direction);
            if (shouldIgnite) {
                BlockPos firePos = pos.relative(direction);
                if (BaseFireBlock.canBePlacedAt(level, firePos, direction.getOpposite())) {
                    BlockState fireState = BaseFireBlock.getState(level, firePos);
                    level.setBlock(firePos, fireState, 11);
                    level.gameEvent(null, GameEvent.BLOCK_PLACE, firePos);
                    if (level instanceof ServerLevel server) {
                        BulletFireHandler.track(server, firePos, ModProjectiles.getIgniteBlockDuration(this.getGunItem(),
                                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_IGNITE_BLOCK_DURATION.get()));
                    }
                }
            }
        }
        boolean showParticles = ModProjectiles.getShowLavaParticles(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_SHOW_LAVA_PARTICLES.get());
        if (showParticles && level instanceof ServerLevel serverLevel) {
            Vec3 point = hitResult.getLocation();
            serverLevel.sendParticles(ParticleTypes.LAVA, point.x, point.y, point.z, 4, 0.05, 0.05, 0.05, 0.08);
            serverLevel.sendParticles(ParticleTypes.SMALL_FLAME, point.x, point.y, point.z, 6, 0.08, 0.08, 0.08, 0.03);
        }
    }

    @Override
    public int getMaxTicksInAir() {
        return ModProjectiles.getMaxTicksInAir(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_MAX_TICKS_IN_AIR.get());
    }

    @Override
    public int getMaxTicksInGround() {
        return ModProjectiles.getMaxTicksInGround(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_MAX_TICKS_IN_GROUND.get());
    }

    @Override
    public int getNoGravityDuration() {
        return ModProjectiles.getNoGravityDuration(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_NO_GRAVITY_DURATION.get());
    }

    @Override
    public boolean hasInitialNoGravity() {
        return ModProjectiles.hasInitialNoGravity(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_INITIAL_NO_GRAVITY.get());
    }

    @Override
    protected boolean shouldBreakOnEntityHit() {
        return ModProjectiles.shouldBreakOnEntityHit(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT.get());
    }

    @Override
    protected boolean shouldBreakOnBlockHit() {
        return ModProjectiles.shouldBreakOnBlockHit(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT.get());
    }

    @Override
    protected boolean shouldBreakOnPiercingExhausted() {
        return ModProjectiles.shouldBreakOnPiercingExhausted(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED.get());
    }

    @Override
    protected boolean shouldBreakAfterMaxBlockBreaks() {
        return ModProjectiles.shouldBreakAfterMaxBlockBreaks(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS.get());
    }

    @Override
    public int getMaxBlockBreaks() {
        return ModProjectiles.getMaxBlockBreaks(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_MAX_BLOCK_BREAKS.get());
    }

    @Override
    public boolean canDisableShield(ItemStack shield, LivingEntity shieldHolder, Entity owner) {
        return ModProjectiles.canDisableShield(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_DISABLE_SHIELD.get());
    }

    @Override
    public int getShieldDisableCooldownTicks() {
        return ModProjectiles.getShieldDisableCooldownTicks(this.getGunItem(), 100);
    }

    @Override
    public int getIgnoreHitTicks() {
        return ModProjectiles.getIgnoreHitTicks(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_IGNORE_TICKS.get());
    }

    @Override
    public boolean isCritical() {
        if (!ModProjectiles.getAllowCriticals(this.getGunItem(),
                ProjectileBulletConfig.FIRE_BULLET_PROJECTILE_ALLOW_CRITICALS.get())) {
            return false;
        }
        return super.isCritical();
    }
}
