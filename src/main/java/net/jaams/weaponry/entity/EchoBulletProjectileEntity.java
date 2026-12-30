package net.jaams.weaponry.entity;

import net.minecraft.network.FriendlyByteBuf;
import net.jaams.weaponry.gun.helper.BulletPath;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.jaams.weaponry.component.projectile.BaseBulletProjectileEntity;
import net.jaams.weaponry.configuration.common.ProjectileBulletConfig;
import net.jaams.weaponry.gun.helper.BulletEffects;
import net.jaams.weaponry.gun.helper.BulletMath;
import net.jaams.weaponry.init.ModEntities;
import net.jaams.weaponry.particle.SmallWaveParticleData;
import net.jaams.weaponry.registry.BottomItems;
import net.jaams.weaponry.registry.GoldenItems;
import net.jaams.weaponry.util.ModProjectiles;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages;

public class EchoBulletProjectileEntity extends BaseBulletProjectileEntity {
    private static final String LAST_WAVE = "JaamsEchoWave";
    private static final int WAVE_COOLDOWN = 5;
    private double strandTurn = 0.0D;

    private static final EntityDataAccessor<Integer> ID_TARGET = SynchedEntityData
            .defineId(EchoBulletProjectileEntity.class, EntityDataSerializers.INT);
    private static final double CURVE_STEP = 0.6D;
    private static final int LOST_TICKS = 8;

    private boolean clicked = false;
    private int hiddenTicks = 0;

    public EchoBulletProjectileEntity(PlayMessages.SpawnEntity packet, Level world) {
        super(ModEntities.ECHO_BULLET_PROJECTILE.get(), world);
        initializeProperties();
    }

    public EchoBulletProjectileEntity(EntityType<? extends EchoBulletProjectileEntity> type, Level world) {
        super(type, world);
        initializeProperties();
    }

    public EchoBulletProjectileEntity(EntityType<? extends EchoBulletProjectileEntity> type, double x, double y,
            double z, Level world) {
        super(type, x, y, z, world);
        initializeProperties();
    }

    public EchoBulletProjectileEntity(EntityType<? extends EchoBulletProjectileEntity> type, LivingEntity entity,
            Level world) {
        super(type, entity, world);
        initializeProperties();
    }

    public EchoBulletProjectileEntity(Level world, LivingEntity shooter, ItemStack gunItem) {
        super(ModEntities.ECHO_BULLET_PROJECTILE.get(), shooter, world, gunItem);
        initializeProperties();
    }

    private void initializeProperties() {
        ItemStack gun = this.getGunItem();
        this.setBulletDamage(
                ModProjectiles.getBaseDamage(gun, ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_BASE_DAMAGE.get()));
        this.setBulletKnockback(ModProjectiles.getBaseKnockback(gun,
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_BASE_KNOCKBACK.get()));
        this.setPiercingLevel(ModProjectiles.getPiercingLevel(gun,
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_PIERCING_LEVEL.get()));
        this.setColor(ModProjectiles.getColor(gun, ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_COLOR));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ID_TARGET, 0);
    }

    @Override
    protected void spawnTrail(Vec3 start, Vec3 direction, double length) {
        Vec3 side = direction.cross(Math.abs(direction.y) > 0.95D ? new Vec3(1.0D, 0.0D, 0.0D)
                : new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 up = side.cross(direction);
        double[] turn = {this.strandTurn};
        along(start, direction, length, 0.12D, (point) -> {
            turn[0] += 0.29D;
            Vec3 offset = side.scale(Math.cos(turn[0]) * 0.11D).add(up.scale(Math.sin(turn[0]) * 0.11D));
            dot(point.add(offset), 0.05F, getColor(), 0x0E4C78);
            dot(point.subtract(offset), 0.05F, 0x0B5A66, 0x1B1F5E);
        });
        this.strandTurn = turn[0];
    }

    @Override
    protected double getTrailWaveStep() {
        return 3.0D;
    }

    @Override
    protected float getTrailWaveSize() {
        return 0.32F;
    }

    @Override
    protected ProjectileBulletConfig.Handling getHandling() {
        return ProjectileBulletConfig.ECHO_BULLET_HANDLING;
    }

    @Override
    protected float getDefaultHitboxWidth() {
        return ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_HITBOX_WIDTH.get().floatValue();
    }

    @Override
    protected float getDefaultHitboxHeight() {
        return ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_HITBOX_HEIGHT.get().floatValue();
    }

    @Override
    protected double getDefaultWaterInertia() {
        return ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_WATER_INERTIA.get();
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
    protected void applyHitEffects(Entity entity, EntityHitResult hitResult) {
        super.applyHitEffects(entity, hitResult);
        releaseWave(entity, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ());
    }

    private void releaseWave(@Nullable Entity struck, double x, double y, double z) {
        float damage = ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_WAVE_DAMAGE.get().floatValue();
        if (damage <= 0.0F || !(level() instanceof ServerLevel server)) {
            return;
        }
        double radius = ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_WAVE_RADIUS.get();
        Entity owner = this.getOwner();
        LivingEntity shooter = owner instanceof LivingEntity living ? living : null;
        for (LivingEntity near : server.getEntitiesOfClass(LivingEntity.class,
                new AABB(x, y, z, x, y, z).inflate(radius), (entity) -> isValidTarget(entity, shooter))) {
            if (near != struck && BulletEffects.ready(near, LAST_WAVE, WAVE_COOLDOWN)) {
                near.hurt(damageSources().sonicBoom(owner == null ? this : owner), damage);
                near.invulnerableTime = 0;
            }
        }
        float[] rgb = hexToRGB(getColor());
        server.sendParticles(new SmallWaveParticleData(rgb[0], rgb[1], rgb[2], (float) radius * 0.5F), x, y, z, 1,
                0.0D, 0.0D, 0.0D, 0.0D);
        server.playSound(null, x, y, z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.NEUTRAL, 0.35F, 1.8F);
    }

    @Override
    protected void applyBlockHitEffects(BlockPos pos, BlockState state, BlockHitResult hitResult) {
        Vec3 impact = hitResult.getLocation();
        releaseWave(null, impact.x, impact.y, impact.z);
    }

    @Override
    protected boolean showsSparks() {
        return ModProjectiles.getShowEchoShardParticles(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_SHOW_ECHO_SHARD_PARTICLES.get());
    }

    @Override
    public void writeSpawnData(FriendlyByteBuf buffer) {
        if (level() instanceof ServerLevel server && this.tickCount == 0) {
            prepareFlight(server);
        }
        super.writeSpawnData(buffer);
        buffer.writeVarInt(this.entityData.get(ID_TARGET));
    }

    @Override
    public void readSpawnData(FriendlyByteBuf buffer) {
        super.readSpawnData(buffer);
        this.entityData.set(ID_TARGET, buffer.readVarInt());
    }

    @Override
    protected void prepareFlight(ServerLevel server) {
        if (this.hasImpacted() || !ModProjectiles.getEchoEnableHoming(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_HOMING.get())) {
            this.entityData.set(ID_TARGET, 0);
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || hasTouched(target) || this.hiddenTicks > LOST_TICKS) {
            target = target == null && this.tickCount > 2 && (this.tickCount + this.getId()) % 2 != 0 ? null
                    : findNearestTarget();
            this.hiddenTicks = 0;
            this.entityData.set(ID_TARGET, target == null ? 0 : target.getId());
        }
        if (target == null) {
            return;
        }
        this.hiddenTicks = hasClearLineOfSight(target) ? 0 : this.hiddenTicks + 1;
        this.noGravityTicks = Math.max(this.noGravityTicks, 2);
        if (!this.clicked && ModProjectiles.getEchoPlayHomingSound(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_PLAY_HOMING_SOUND.get())) {
            this.clicked = true;
            server.playSound(null, getX(), getY(), getZ(),
                    ModProjectiles.getEchoHomingSound(this.getGunItem(), SoundEvents.SCULK_CLICKING),
                    SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
    }

    @Nullable
    private LivingEntity getTarget() {
        int id = this.entityData.get(ID_TARGET);
        return id != 0 && level().getEntity(id) instanceof LivingEntity living ? living : null;
    }

    @Override
    protected double getStraightPart(double speed) {
        return getTarget() == null ? 1.0D : Mth.clamp(CURVE_STEP / Math.max(0.01D, speed), 0.05D, 1.0D);
    }

    @Override
    protected Vec3 steer(Vec3 motion, double part) {
        LivingEntity target = getTarget();
        double speed = motion.length();
        if (target == null || this.hiddenTicks > 0 || speed < 1.0E-3D) {
            return motion;
        }
        Vec3 center = target.getBoundingBox().getCenter();
        double distance = center.distanceTo(this.position());
        Vec3 walk = new Vec3(target.getX() - target.xo, target.getY() - target.yo, target.getZ() - target.zo);
        Vec3 toTarget = center.add(walk.scale(Math.min(10.0D, distance / speed))).subtract(this.position());
        if (toTarget.lengthSqr() < 1.0E-6D) {
            return motion;
        }
        Vec3 heading = motion.scale(1.0D / speed);
        Vec3 goal = toTarget.normalize();
        double homingSpeed = Math.min(speed, ModProjectiles.getEchoHomingSpeed(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_HOMING_SPEED.get()));
        double wanted = Mth.lerp(Mth.clamp(heading.dot(goal), 0.0D, 1.0D), homingSpeed, speed);
        speed = Mth.lerp(Math.min(1.0D, part * 0.8D), speed, wanted);
        double limit = part * BulletMath.turnLimit(ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_TURN_RATE.get(), speed,
                distance);
        double[] turned = BulletMath.turn(new double[] { heading.x, heading.y, heading.z },
                new double[] { goal.x, goal.y, goal.z }, limit);
        return new Vec3(turned[0], turned[1], turned[2]).scale(speed);
    }

    @Override
    public int getMaxTicksInAir() {
        return ModProjectiles.getMaxTicksInAir(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_MAX_TICKS_IN_AIR.get());
    }

    @Override
    public int getMaxTicksInGround() {
        return ModProjectiles.getMaxTicksInGround(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_MAX_TICKS_IN_GROUND.get());
    }

    @Override
    public int getNoGravityDuration() {
        return ModProjectiles.getNoGravityDuration(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_NO_GRAVITY_DURATION.get());
    }

    @Override
    public boolean hasInitialNoGravity() {
        return ModProjectiles.hasInitialNoGravity(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_INITIAL_NO_GRAVITY.get());
    }

    @Override
    protected boolean shouldBreakOnEntityHit() {
        return ModProjectiles.shouldBreakOnEntityHit(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_BREAK_ON_ENTITY_HIT.get());
    }

    @Override
    protected boolean shouldBreakOnBlockHit() {
        return ModProjectiles.shouldBreakOnBlockHit(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_BREAK_ON_BLOCK_HIT.get());
    }

    @Override
    protected boolean shouldBreakOnPiercingExhausted() {
        return ModProjectiles.shouldBreakOnPiercingExhausted(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_BREAK_ON_PIERCING_EXHAUSTED.get());
    }

    @Override
    protected boolean shouldBreakAfterMaxBlockBreaks() {
        return ModProjectiles.shouldBreakAfterMaxBlockBreaks(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_BREAK_AFTER_MAX_BLOCK_BREAKS.get());
    }

    @Override
    public int getMaxBlockBreaks() {
        return ModProjectiles.getMaxBlockBreaks(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_MAX_BLOCK_BREAKS.get());
    }

    @Override
    public boolean canDisableShield(ItemStack shield, LivingEntity shieldHolder, Entity owner) {
        return ModProjectiles.canDisableShield(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_DISABLE_SHIELD.get());
    }

    @Override
    public int getShieldDisableCooldownTicks() {
        return ModProjectiles.getShieldDisableCooldownTicks(this.getGunItem(), 100);
    }

    @Override
    public int getIgnoreHitTicks() {
        return ModProjectiles.getIgnoreHitTicks(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_IGNORE_TICKS.get());
    }

    @Override
    public boolean isCritical() {
        if (!ModProjectiles.getAllowCriticals(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_ALLOW_CRITICALS.get())) {
            return false;
        }
        return super.isCritical();
    }

    private boolean isAhead(LivingEntity entity) {
        double angle = ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_SEARCH_ANGLE.get();
        Vec3 heading = this.getDeltaMovement();
        if (angle >= 180.0D || heading.lengthSqr() < 1.0E-6D) {
            return true;
        }
        Vec3 toEntity = entity.getBoundingBox().getCenter().subtract(this.position());
        return heading.normalize().dot(toEntity.normalize()) >= Math.cos(Math.toRadians(angle));
    }

    private LivingEntity findNearestTarget() {
        double searchRange = ModProjectiles.getEchoSearchRange(this.getGunItem(),
                ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_SEARCH_RANGE.get());
        LivingEntity owner = this.getOwner() instanceof LivingEntity ? (LivingEntity) this.getOwner() : null;
        List<LivingEntity> entities = this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(searchRange), (entity) -> isValidTarget(entity, owner) && isAhead(entity));
        if (entities.isEmpty()) {
            return null;
        }
        LivingEntity bestTarget = null;
        double bestScore = Double.MAX_VALUE;
        double targetingOwnerMultiplier = ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_TARGETING_OWNER_MULTIPLIER
                .get();
        double hostileMultiplier = ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_HOSTILE_MULTIPLIER.get();
        double glowingMultiplier = ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_GLOWING_MULTIPLIER.get();
        double losMultiplier = ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_LOS_MULTIPLIER.get();
        double heightPenalty = ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_HEIGHT_PENALTY.get();
        for (LivingEntity e : entities) {
            double distanceSq = this.distanceToSqr(e);
            boolean hasLineOfSight = hasClearLineOfSight(e);
            boolean hasGlowing = e.hasEffect(MobEffects.GLOWING);
            boolean targetingOwner = false;
            if (owner != null && e instanceof Mob mob) {
                LivingEntity mobTarget = mob.getTarget();
                if (mobTarget != null && mobTarget.isAlive() && mobTarget.getUUID().equals(owner.getUUID())) {
                    targetingOwner = true;
                }
            }
            boolean isHostile = e instanceof Monster
                    || (e instanceof NeutralMob neutral && owner != null && neutral.isAngryAt(owner));
            double score = distanceSq;
            if (targetingOwner) {
                score *= targetingOwnerMultiplier;
            } else if (isHostile) {
                score *= hostileMultiplier;
            }
            if (hasGlowing) {
                score *= glowingMultiplier;
            }
            if (hasLineOfSight) {
                score *= losMultiplier;
            }
            double heightDiff = Math.abs(this.getY() - (e.getY() + e.getEyeHeight()));
            score += heightDiff * heightDiff * heightPenalty;
            if (score < bestScore) {
                bestScore = score;
                bestTarget = e;
            }
        }
        return bestTarget;
    }

    private boolean isValidTarget(LivingEntity entity, LivingEntity owner) {
        if (entity == null || !entity.isAlive()) {
            return false;
        }
        if (entity == this.getOwner() || entity == owner || hasTouched(entity)) {
            return false;
        }
        if (isTamedByOwner(entity)) {
            return false;
        }
        if (ModProjectiles.shouldEchoIgnoreEntity(this.getGunItem(), entity)) {
            return false;
        }
        if (entity instanceof ArmorStand || BulletEffects.isFriendly(this.getOwner(), entity)
                || (entity instanceof Player player && (player.isCreative() || player.isSpectator()))) {
            return false;
        }
        return !ProjectileBulletConfig.ECHO_BULLET_PROJECTILE_HOSTILE_ONLY.get() || isThreat(entity, owner);
    }

    private static boolean isThreat(LivingEntity entity, @Nullable LivingEntity owner) {
        if (entity instanceof Player || entity.hasEffect(MobEffects.GLOWING)) {
            return true;
        }
        if (owner != null && entity instanceof Mob mob && mob.getTarget() == owner) {
            return true;
        }
        if (entity instanceof NeutralMob neutral) {
            return owner == null || neutral.isAngryAt(owner);
        }
        return entity instanceof Enemy;
    }

    private boolean hasClearLineOfSight(LivingEntity target) {
        return BulletPath.isClear(this.level(), this.position(), target.getBoundingBox().getCenter(), this,
                goesThroughLeaves(), this::isFragile);
    }

    private boolean isTamedByOwner(LivingEntity entity) {
        if (this.getOwner() instanceof LivingEntity owner) {
            if (entity.isAlliedTo(owner))
                return true;
            if (entity instanceof AbstractHorse horse) {
                UUID ownerUUID = owner.getUUID();
                UUID horseOwnerUUID = horse.getOwnerUUID();
                return ownerUUID.equals(horseOwnerUUID);
            }
        }
        return false;
    }
}
