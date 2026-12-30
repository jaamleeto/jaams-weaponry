package net.jaams.weaponry.component.projectile;

import net.jaams.weaponry.particle.TrailParticleData;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.particles.ParticleType;
import net.jaams.weaponry.particle.SurfaceParticleData;
import net.jaams.weaponry.particle.SmallWaveParticleData;
import net.jaams.weaponry.gun.helper.BulletPath;
import net.jaams.weaponry.particle.AttachedParticleData;
import net.jaams.weaponry.init.ModParticles;
import java.util.function.Consumer;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.EntityDimensions;
import net.jaams.weaponry.gun.helper.BulletMath;
import net.jaams.weaponry.gun.helper.BulletEffects;
import net.jaams.weaponry.configuration.common.ProjectileBulletConfig;
import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.jaams.weaponry.particle.CustomHitParticleData;
import net.jaams.weaponry.registry.BottomItems;
import net.jaams.weaponry.util.ModProjectiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.network.NetworkHooks;

public abstract class BaseBulletProjectileEntity extends AbstractArrow implements IEntityAdditionalSpawnData {
    public static final EntityDataAccessor<Boolean> ID_IMPACTED = SynchedEntityData
            .defineId(BaseBulletProjectileEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<ItemStack> ID_GUN_ITEM = SynchedEntityData
            .defineId(BaseBulletProjectileEntity.class, EntityDataSerializers.ITEM_STACK);
    public static final EntityDataAccessor<Boolean> ID_CRITICAL = SynchedEntityData
            .defineId(BaseBulletProjectileEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> ID_IGNORE_HIT_TICKS = SynchedEntityData
            .defineId(BaseBulletProjectileEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> ID_PIERCING = SynchedEntityData
            .defineId(BaseBulletProjectileEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> ID_COLOR = SynchedEntityData
            .defineId(BaseBulletProjectileEntity.class, EntityDataSerializers.INT);
    protected ItemStack gunItem;
    protected ItemStack bulletItem;
    protected float bulletDamage;
    protected float bulletKnockback;
    protected int life = 0;
    protected int ignoreHitTicks = 0;
    protected int pierceLevel = 0;
    protected int piercedCount = 0;
    protected int ticksInAir = 0;
    protected int ticksInGround = 0;
    protected int brokenBlocksCount = 0;
    protected int noGravityTicks = 0;
    private static final double TRAIL_START = 1.2D;
    private static final int MAX_STEPS = 64;
    private static final double DEAD_SPEED = 0.15D;
    private static final int SPENT_TICKS = 2;
    private static final int GUESS_TICKS = 4;

    private static final double SHOWN_BLOCKS = 96.0D;

    private double trailLength = 0.0D;
    private Vec3 trailFrom = Vec3.ZERO;
    private double trailDone = 0.0D;
    private double trailTotal = 1.0D;
    @Nullable
    private Vec3 trailEnd;
    private boolean passedBy = false;
    private final List<Vec3> way = new ArrayList<>();

    private final Set<BlockPos> openBlocks = new HashSet<>();
    private final Set<Entity> spared = new HashSet<>();
    private boolean spent = false;
    private int spentTicks = 0;
    @Nullable
    private Tag knownGun;

    protected int color = 0xFFFFFF;

    @Nullable
    protected UUID lastHitEntityId;

    private Direction hitFace = Direction.NORTH;

    private static final float BASE_HIT_MARGIN = 0.225F;

    private final Set<UUID> touched = new HashSet<>();
    @Nullable
    private Vec3 firedFrom;
    protected BaseBulletProjectileEntity(EntityType<? extends BaseBulletProjectileEntity> type, Level level) {
        super(type, level);
        initializeGunItem(null);
        initializeBulletItem();
    }

    protected BaseBulletProjectileEntity(EntityType<? extends BaseBulletProjectileEntity> type, double x, double y,
            double z, Level level) {
        super(type, x, y, z, level);
        initializeGunItem(null);
        initializeBulletItem();
    }

    protected BaseBulletProjectileEntity(EntityType<? extends BaseBulletProjectileEntity> type, LivingEntity shooter,
            Level level) {
        super(type, shooter, level);
        initializeGunItem(null);
        initializeBulletItem();
    }

    protected BaseBulletProjectileEntity(EntityType<? extends BaseBulletProjectileEntity> type, LivingEntity shooter,
            Level level, @Nullable ItemStack gunItem) {
        super(type, shooter, level);
        initializeGunItem(gunItem);
        this.bulletDamage = 0.0F;
        this.bulletKnockback = 0.0F;
        this.entityData.set(ID_CRITICAL, isCritical());
        this.entityData.set(ID_IGNORE_HIT_TICKS, 0);
        this.entityData.set(ID_PIERCING, 0);
        this.entityData.set(ID_COLOR, 0xFFFFFF);
        this.brokenBlocksCount = 0;
        this.noGravityTicks = 0;
        updateGunEnchantmentData();
        initializeBulletItem();
    }

    public abstract ItemStack getDefaultGunItem();

    public abstract ItemStack getDefaultBulletItem();

    protected abstract SoundEvent getHitSound();

    protected abstract SoundEvent getGroundSound();

    public abstract int getMaxTicksInAir();

    public abstract int getMaxTicksInGround();

    public abstract int getNoGravityDuration();

    public abstract boolean hasInitialNoGravity();

    protected abstract ProjectileBulletConfig.Handling getHandling();

    protected abstract float getDefaultHitboxWidth();

    protected abstract float getDefaultHitboxHeight();

    protected abstract double getDefaultWaterInertia();

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return ModProjectiles.getDimensions(this.gunItem == null ? ItemStack.EMPTY : this.gunItem,
                getDefaultHitboxWidth(), getDefaultHitboxHeight());
    }

    @Override
    protected float getWaterInertia() {
        return ModProjectiles.getWaterInertia(this.gunItem, getDefaultWaterInertia());
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return !this.isDud() && !this.touched.contains(entity.getUUID()) && !this.spared.contains(entity)
                && super.canHitEntity(entity)
                && !(entity instanceof Player target && this.getOwner() instanceof Player shooter
                        && !shooter.canHarmPlayer(target));
    }

    private boolean isDud() {
        return this.hasImpacted() && !this.level().isClientSide;
    }

    protected boolean hasTouched(Entity entity) {
        return this.touched.contains(entity.getUUID());
    }

    protected float prepareHit(Entity target, float damage) {
        return damage;
    }

    protected double distanceFromShot(Entity target) {
        return this.firedFrom == null ? 0.0D : this.firedFrom.distanceTo(target.position());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ID_IMPACTED, false);
        this.entityData.define(ID_GUN_ITEM, ItemStack.EMPTY);
        this.entityData.define(ID_CRITICAL, false);
        this.entityData.define(ID_IGNORE_HIT_TICKS, 0);
        this.entityData.define(ID_PIERCING, 0);
        this.entityData.define(ID_COLOR, 0xFFFFFF);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("GunItem", 10)) {
            this.gunItem = ItemStack.of(tag.getCompound("GunItem"));
            if (this.gunItem.isEmpty()) {
                this.gunItem = getDefaultGunItem();
            }
        } else {
            this.gunItem = getDefaultGunItem();
        }
        this.entityData.set(ID_GUN_ITEM, this.gunItem);
        this.getPersistentData().put("GunItem", this.gunItem.save(new CompoundTag()));
        this.entityData.set(ID_IMPACTED, tag.getBoolean("HasImpacted"));
        this.entityData.set(ID_CRITICAL, tag.getBoolean("IsCritical"));
        this.bulletDamage = tag.getFloat("BulletDamage");
        this.bulletKnockback = tag.getFloat("BulletKnockback");
        this.ignoreHitTicks = tag.getInt("IgnoreHitTicks");
        this.pierceLevel = tag.getInt("PierceLevel");
        this.piercedCount = tag.getInt("PiercedCount");
        this.brokenBlocksCount = tag.getInt("BrokenBlocksCount");
        this.color = tag.getInt("Color");
        if (tag.contains("LastHitEntityId")) {
            this.lastHitEntityId = tag.getUUID("LastHitEntityId");
        }
        this.entityData.set(ID_PIERCING, this.pierceLevel);
        this.entityData.set(ID_COLOR, this.color);
        updateGunEnchantmentData();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!this.gunItem.isEmpty()) {
            tag.put("GunItem", this.gunItem.save(new CompoundTag()));
        }
        tag.putBoolean("HasImpacted", this.entityData.get(ID_IMPACTED));
        tag.putBoolean("IsCritical", isCritical());
        tag.putFloat("BulletDamage", this.bulletDamage);
        tag.putFloat("BulletKnockback", this.bulletKnockback);
        tag.putInt("IgnoreHitTicks", this.ignoreHitTicks);
        tag.putInt("PierceLevel", this.pierceLevel);
        tag.putInt("PiercedCount", this.piercedCount);
        tag.putInt("BrokenBlocksCount", this.brokenBlocksCount);
        tag.putInt("Color", this.color);
        if (this.lastHitEntityId != null) {
            tag.putUUID("LastHitEntityId", this.lastHitEntityId);
        }
    }

    @Override
    public void writeSpawnData(FriendlyByteBuf buffer) {
        buffer.writeItem(this.gunItem);
        buffer.writeFloat(this.bulletDamage);
        buffer.writeBoolean(isCritical());
        buffer.writeInt(this.ignoreHitTicks);
        buffer.writeInt(this.pierceLevel);
        buffer.writeInt(this.brokenBlocksCount);
        buffer.writeInt(this.color);
        buffer.writeBoolean(this.lastHitEntityId != null);
        if (this.lastHitEntityId != null) {
            buffer.writeUUID(this.lastHitEntityId);
        }
        Vec3 motion = this.getDeltaMovement();
        buffer.writeDouble(motion.x);
        buffer.writeDouble(motion.y);
        buffer.writeDouble(motion.z);
    }

    @Override
    public void readSpawnData(FriendlyByteBuf buf) {
        this.gunItem = buf.readItem();
        if (this.gunItem.isEmpty()) {
            this.gunItem = getDefaultGunItem();
        }
        this.entityData.set(ID_GUN_ITEM, this.gunItem);
        this.getPersistentData().put("GunItem", this.gunItem.save(new CompoundTag()));
        this.bulletDamage = buf.readFloat();
        this.setCritical(buf.readBoolean());
        this.ignoreHitTicks = buf.readInt();
        this.entityData.set(ID_IGNORE_HIT_TICKS, this.ignoreHitTicks);
        this.pierceLevel = buf.readInt();
        this.entityData.set(ID_PIERCING, this.pierceLevel);
        this.brokenBlocksCount = buf.readInt();
        this.color = buf.readInt();
        this.entityData.set(ID_COLOR, this.color);
        boolean hasLastHit = buf.readBoolean();
        this.lastHitEntityId = hasLastHit ? buf.readUUID() : null;
        this.setDeltaMovement(buf.readDouble(), buf.readDouble(), buf.readDouble());
        this.firedFrom = this.position();
        this.trailEnd = middle(this.position());
        updateGunEnchantmentData();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ID_GUN_ITEM.equals(key)) {
            ItemStack newGunItem = this.entityData.get(ID_GUN_ITEM);
            if (!ItemStack.matches(this.gunItem, newGunItem)) {
                this.gunItem = newGunItem.isEmpty() ? getDefaultGunItem() : newGunItem.copy();
                updateGunEnchantmentData();
                this.getPersistentData().put("GunItem", this.gunItem.save(new CompoundTag()));
            }
        } else if (ID_IGNORE_HIT_TICKS.equals(key)) {
            this.ignoreHitTicks = this.entityData.get(ID_IGNORE_HIT_TICKS);
        } else if (ID_PIERCING.equals(key)) {
            this.pierceLevel = this.entityData.get(ID_PIERCING);
        } else if (ID_COLOR.equals(key)) {
            this.color = this.entityData.get(ID_COLOR);
        }
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public void lerpMotion(double x, double y, double z) {
        Vec3 motion = this.getDeltaMovement();
        super.lerpMotion(unclamped(x, motion.x), unclamped(y, motion.y), unclamped(z, motion.z));
    }

    private static double unclamped(double sent, double known) {
        return Math.abs(sent) > 3.89D && sent * known > 0.0D && Math.abs(known) > Math.abs(sent) ? known : sent;
    }

    @Override
    public void tick() {
        ServerLevel server = this.level() instanceof ServerLevel serverLevel ? serverLevel : null;
        if (this.firedFrom == null) {
            this.firedFrom = this.position();
            this.gameEvent(GameEvent.PROJECTILE_SHOOT, this.getOwner());
        }
        if (this.spent) {
            waitForClients();
            return;
        }
        if (server != null && isLeavingLoadedWorld(server)) {
            this.discard();
            return;
        }
        this.baseTick();
        if (this.isRemoved()) {
            return;
        }
        if (this.tickCount == 1) {
            this.refreshDimensions();
        }
        if (this.isInWaterOrRain()) {
            this.clearFire();
        }
        if (server != null) {
            syncPersistentDataToEntityData();
        }
        if (this.inGround) {
            stayInBlock();
        } else {
            if (server != null) {
                prepareFlight(server);
            }
            updateGravity();
            fly();
        }
        if (this.ignoreHitTicks > 0) {
            this.ignoreHitTicks--;
            this.entityData.set(ID_IGNORE_HIT_TICKS, this.ignoreHitTicks);
            if (this.ignoreHitTicks <= 0) {
                this.lastHitEntityId = null;
            }
        }
        if (server == null) {
            drawTrail();
        } else if (!this.spent && !this.isRemoved()) {
            checkLifetime(server);
        }
    }

    private void waitForClients() {
        this.spentTicks++;
        if (!this.level().isClientSide) {
            if (this.spentTicks >= SPENT_TICKS) {
                this.discard();
            }
        } else if (this.spentTicks > GUESS_TICKS && !this.hasImpacted()) {
            this.spent = false;
            this.spentTicks = 0;
            this.trailEnd = null;
        }
    }

    private boolean isLeavingLoadedWorld(ServerLevel server) {
        BlockPos next = BlockPos.containing(this.position().add(this.getDeltaMovement()));
        return !server.isPositionEntityTicking(this.blockPosition()) || !server.hasChunkAt(next)
                || this.getY() > server.getMaxBuildHeight() + 64;
    }

    private void updateGravity() {
        if (!shouldMaintainNoGravity()) {
            this.setNoGravity(false);
            return;
        }
        if (this.noGravityTicks == 0 && hasInitialNoGravity() && !this.hasImpacted()) {
            this.noGravityTicks = getNoGravityDuration();
        }
        this.setNoGravity(this.noGravityTicks > 0);
        if (this.noGravityTicks > 0) {
            this.noGravityTicks--;
        }
    }

    private void checkLifetime(ServerLevel server) {
        if (this.isInLava()) {
            discardWithSmoke(server);
            return;
        }
        int limit = this.inGround ? getMaxTicksInGround() : getMaxTicksInAir();
        int ticks = this.inGround ? ++this.ticksInGround : ++this.ticksInAir;
        boolean dead = !this.inGround && !this.hasImpacted()
                && this.getDeltaMovement().lengthSqr() < DEAD_SPEED * DEAD_SPEED;
        if (dead || limit > 0 && ticks >= limit) {
            discardWithSmoke(server);
        } else if (!server.isPositionEntityTicking(this.blockPosition())) {
            this.discard();
        }
    }

    private void stayInBlock() {
        if (!this.level().isClientSide
                && this.level().noCollision(new AABB(this.position(), this.position()).inflate(0.06D))) {
            this.inGround = false;
            this.setDeltaMovement(Vec3.ZERO);
        }
    }

    protected void prepareFlight(ServerLevel server) {
    }

    protected double getStraightPart(double speed) {
        return 1.0D;
    }

    protected Vec3 steer(Vec3 motion, double part) {
        return motion;
    }

    private void fly() {
        this.way.clear();
        this.way.add(middle(this.position()));
        this.spared.clear();
        double left = 1.0D;
        for (int step = 0; step < MAX_STEPS && left > 1.0E-3D && !this.spent && !this.isRemoved()
                && !this.inGround; step++) {
            Vec3 from = this.position();
            double part = Math.min(left, getStraightPart(this.getDeltaMovement().length()));
            Vec3 motion = steer(this.getDeltaMovement(), part);
            this.setDeltaMovement(motion);
            Vec3 to = from.add(motion.scale(part));
            double length = from.distanceTo(to);
            BulletPath.Trace trace = BulletPath.trace(this.level(), from, to, this, goesThroughLeaves(),
                    this.openBlocks);
            Vec3 end = trace.block() == null ? to : trace.block().getLocation();
            Contact contact = findContact(from, end, motion.scale(part));
            if (contact != null) {
                end = contact.point();
            }
            left -= length < 1.0E-6D ? part : part * from.distanceTo(end) / length;
            this.setPos(end.x, end.y, end.z);
            this.way.add(middle(end));
            crossSoftBlocks(trace.soft(), from, from.distanceToSqr(end));
            if (contact != null) {
                meet(contact);
            } else if (trace.block() != null) {
                strike(trace.block());
            }
        }
        if (this.spent || this.isRemoved() || this.inGround) {
            return;
        }
        this.updateRotation();
        Vec3 motion = this.getDeltaMovement().scale(this.isInWater() ? this.getWaterInertia() : 0.99F);
        this.setDeltaMovement(this.isNoGravity() ? motion : motion.add(0.0D, -0.05D, 0.0D));
        this.checkInsideBlocks();
    }

    private Vec3 middle(Vec3 position) {
        return position.add(0.0D, this.getBbHeight() * 0.5D, 0.0D);
    }

    private record Contact(Entity entity, Vec3 point) {
    }

    @Nullable
    private Contact findContact(Vec3 from, Vec3 to, Vec3 step) {
        if (this.isDud()) {
            return null;
        }
        Contact nearest = null;
        double best = Double.MAX_VALUE;
        double margin = BASE_HIT_MARGIN + this.getBbWidth() * 0.5F;
        for (Entity entity : this.level().getEntities(this, new AABB(from, to).inflate(1.5D),
                (candidate) -> canHitEntity(candidate) || canBounceOff(candidate))) {
            Vec3 point = canHitEntity(entity) ? reach(entity.getBoundingBox().inflate(margin), from, to)
                    : crossing(entity, from, to, step);
            if (point != null && from.distanceToSqr(point) < best) {
                best = from.distanceToSqr(point);
                nearest = new Contact(entity, point);
            }
        }
        return nearest;
    }

    @Nullable
    private static Vec3 reach(AABB box, Vec3 from, Vec3 to) {
        return box.contains(from) ? from : box.clip(from, to).orElse(null);
    }

    @Nullable
    private Vec3 crossing(Entity other, Vec3 from, Vec3 to, Vec3 step) {
        Vec3 offset = from.subtract(other.position());
        Vec3 closing = step.subtract(other.getDeltaMovement());
        double[] closest = BulletMath.closestApproach(new double[] { offset.x, offset.y, offset.z },
                new double[] { closing.x, closing.y, closing.z });
        Vec3 point = from.add(step.scale(closest[0]));
        return closest[1] <= 0.2D + (this.getBbWidth() + other.getBbWidth()) * 0.5D
                && from.distanceToSqr(point) <= from.distanceToSqr(to) + 1.0E-3D ? point : null;
    }

    private boolean canBounceOff(Entity entity) {
        if (this.level().isClientSide || !(entity instanceof AbstractArrow || entity instanceof ThrowableProjectile)
                || !entity.isAlive() || this.touched.contains(entity.getUUID())
                || entity.getDeltaMovement().lengthSqr() < 0.01D
                || !ProjectileBulletConfig.BULLET_BOUNCE_OFF_PROJECTILES.get()) {
            return false;
        }
        if (entity instanceof BaseBulletProjectileEntity bullet && (bullet.spent || bullet.hasImpacted())) {
            return false;
        }
        return ((Projectile) entity).getOwner() != this.getOwner() || Math.abs(entity.tickCount - this.tickCount) > 2;
    }

    private void meet(Contact contact) {
        Entity entity = contact.entity();
        if (!canHitEntity(entity)) {
            bounceOff(entity);
            return;
        }
        if (this.level().isClientSide) {
            this.touched.add(entity.getUUID());
            if (this.piercedCount++ >= this.pierceLevel) {
                this.spent = true;
            }
            return;
        }
        EntityHitResult hit = new EntityHitResult(entity, contact.point());
        if (ForgeEventFactory.onProjectileImpact(this, hit)) {
            this.spared.add(entity);
        } else {
            this.onHit(hit);
        }
    }

    protected double getMass() {
        return 1.0D;
    }

    private void bounceOff(Entity other) {
        this.touched.add(other.getUUID());
        BaseBulletProjectileEntity bullet = other instanceof BaseBulletProjectileEntity base ? base : null;
        if (bullet != null) {
            bullet.touched.add(this.getUUID());
        }
        double mass = bullet != null ? bullet.getMass() : other instanceof AbstractArrow ? 1.5D : 0.7D;
        Vec3 mine = this.getDeltaMovement();
        Vec3 theirs = other.getDeltaMovement();
        Vec3 side = this.position().subtract(other.position()).normalize()
                .add(this.random.nextGaussian() * 0.4D, this.random.nextGaussian() * 0.4D,
                        this.random.nextGaussian() * 0.4D)
                .subtract(mine.normalize().scale(0.6D)).normalize();
        double[] a = { mine.x, mine.y, mine.z };
        double[] b = { theirs.x, theirs.y, theirs.z };
        double[] first = BulletMath.collide(a, this.getMass(), b, mass, new double[] { side.x, side.y, side.z });
        double[] second = BulletMath.collide(b, mass, a, this.getMass(), new double[] { -side.x, -side.y, -side.z });
        this.setDeltaMovement(new Vec3(first[0], first[1], first[2]).scale(0.85D));
        other.setDeltaMovement(new Vec3(second[0], second[1], second[2]).scale(0.85D));
        this.hasImpulse = true;
        this.hurtMarked = true;
        other.hasImpulse = true;
        other.hurtMarked = true;
        if (this.level() instanceof ServerLevel server) {
            Vec3 point = middle(this.position());
            sendWave(server, point, 0.45F);
            sendSparks(server, point, 8);
            server.sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 6, 0.05D, 0.05D, 0.05D, 0.35D);
            server.playSound(null, point.x, point.y, point.z, SoundEvents.CHAIN_BREAK, SoundSource.NEUTRAL, 1.0F,
                    1.7F + this.random.nextFloat() * 0.3F);
        }
    }

    protected boolean goesThroughLeaves() {
        return ProjectileBulletConfig.BULLET_THROUGH_LEAVES.get();
    }

    private double getPenetration() {
        return getHandling().penetration().get();
    }

    private void slow(double kept) {
        this.setDeltaMovement(this.getDeltaMovement().scale(kept));
        if (!this.level().isClientSide) {
            this.setBulletDamage((float) (this.bulletDamage * (0.5D + 0.5D * kept)));
        }
    }

    private void crossSoftBlocks(List<BlockPos> blocks, Vec3 from, double reachSqr) {
        boolean heard = false;
        for (BlockPos pos : blocks) {
            if (from.distanceToSqr(Vec3.atCenterOf(pos)) > reachSqr + 0.75D || !this.openBlocks.add(pos)) {
                continue;
            }
            BlockState state = this.level().getBlockState(pos);
            boolean web = state.is(Blocks.COBWEB);
            slow(web ? 0.7D : BulletMath.keptThroughLeaves(getPenetration()));
            if (!(this.level() instanceof ServerLevel server)) {
                continue;
            }
            if (web) {
                if (this.mayInteract(server, pos)) {
                    server.destroyBlock(pos, true, this);
                }
                continue;
            }
            Vec3 middle = Vec3.atCenterOf(pos);
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state).setPos(pos), middle.x, middle.y,
                    middle.z, 5, 0.25D, 0.25D, 0.25D, 0.05D);
            if (!heard) {
                heard = true;
                SoundType sound = state.getSoundType(server, pos, this);
                server.playSound(null, pos, sound.getBreakSound(), SoundSource.BLOCKS, 0.5F, 1.4F);
            }
        }
    }

    private void strike(BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        BlockState state = this.level().getBlockState(pos);
        if (breaks(state, pos)) {
            this.openBlocks.add(pos.immutable());
            double hardness = state.getDestroySpeed(this.level(), pos);
            if (this.level() instanceof ServerLevel server) {
                sendImpact(server, ModParticles.IMPACT_WAVE.get(), hit, 0.4F, 0);
                state.onProjectileHit(server, state, hit, this);
                server.destroyBlock(pos, true, this);
            }
            this.brokenBlocksCount++;
            this.getPersistentData().putInt("BrokenBlocksCount", this.brokenBlocksCount);
            slow(BulletMath.keptAfterBreaking(hardness, getPenetration()));
            if (this.brokenBlocksCount >= getMaxBlockBreaks() && shouldBreakAfterMaxBlockBreaks()) {
                handleBulletBreak();
            }
            return;
        }
        Vec3 bounced = bounceOffBlock(hit, state);
        if (bounced != null) {
            Vec3 off = hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.02D));
            this.setPos(off.x, off.y, off.z);
            this.setDeltaMovement(bounced);
            return;
        }
        if (this.level().isClientSide) {
            this.spent = true;
        } else if (ForgeEventFactory.onProjectileImpact(this, hit)) {
            this.openBlocks.add(pos.immutable());
        } else {
            this.onHit(hit);
        }
    }

    private boolean breaks(BlockState state, BlockPos pos) {
        return !this.isDud() && this.brokenBlocksCount < getMaxBlockBreaks() && isFragile(state)
                && this.getDeltaMovement().length() >= BulletMath.breakSpeed(state.getDestroySpeed(this.level(), pos),
                        getPenetration())
                && this.mayInteract(this.level(), pos);
    }

    protected boolean isFragile(BlockState state) {
        if (state.is(BulletPath.FRAGILE) || isCustomBreakableBlockData(state) || ModProjectiles
                .isCustomBreakableBlock(this.gunItem, state, ResourceLocation.parse("minecraft:pointed_dripstone"))) {
            return true;
        }
        String name = ForgeRegistries.BLOCKS.getKey(state.getBlock()).getPath();
        return name.contains("glass") || name.contains("pane");
    }

    @Nullable
    protected Vec3 bounceOffBlock(BlockHitResult hit, BlockState state) {
        return null;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        if (!this.touched.add(target.getUUID()) || this.level().isClientSide) {
            return;
        }
        if (this.lastHitEntityId != null && target.getUUID().equals(this.lastHitEntityId) && this.ignoreHitTicks > 0) {
            return;
        }
        boolean shouldStop = this.piercedCount >= this.pierceLevel;
        DamageSource source = this.damageSources().arrow(this, this.getOwner() == null ? this : this.getOwner());
        float damage = (float) (this.bulletDamage
                * BulletMath.pierceFalloff(this.piercedCount, getHandling().pierceLoss().get())
                * (1.0 + BulletEffects.markBonus(target, this.getOwner())));
        damage = prepareHit(target, damage);
        if (target.getType() == EntityType.ENDERMAN && target instanceof LivingEntity living) {
            living.hurt(source, damage);
            return;
        }
        if (target instanceof LivingEntity living && living.isBlocking()) {
            handleShieldBlock(living, source, damage, this.getOwner());
            this.entityData.set(ID_IMPACTED, true);
            activateIgnoreHits(target.getUUID());
            if (this.level() instanceof ServerLevel server) {
                sendWave(server, middle(this.position()), 0.4F);
                sendSparks(server, middle(this.position()), 8);
            }
            if (shouldBreakOnEntityHit()) {
                handleBulletBreak();
            }
            return;
        }
        boolean damageApplied = target.hurt(source, damage);
        this.playSound(getHitSound(), 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
        if (!damageApplied) {
            this.entityData.set(ID_IMPACTED, true);
            this.setCritical(false);
            activateIgnoreHits(target.getUUID());
            if (this.level() instanceof ServerLevel server) {
                sendSparks(server, middle(this.position()), 6);
            }
            if (shouldBreakOnEntityHit()) {
                handleBulletBreak();
            } else {
                ModProjectiles.reverseMovementAndRotation(this);
            }
            return;
        }
        if (target instanceof LivingEntity hitLiving) {
            if (this.isCritical() && hitLiving.getType() != EntityType.ENDERMAN) {
                if (this.level() instanceof ServerLevel server) {
                    ModProjectiles.spawnCriticalEffects(server, hitLiving);
                }
            }
            if (hitLiving.getType() != EntityType.ENDERMAN) {
                if (this.level() instanceof ServerLevel server) {
                    spawnHitParticles(server);
                }
                this.doPostHurtEffects(hitLiving);
            }
            if (!hitLiving.isAlive()) {
                this.lastHitEntityId = hitLiving.getUUID();
            }
            applyKnockback(hitLiving);
            hitLiving.invulnerableTime = 0;
        }
        this.piercedCount++;
        this.activateIgnoreHits(target.getUUID());
        this.applyHitEffects(target, result);
        if (shouldStop) {
            this.setCritical(false);
            this.entityData.set(ID_IMPACTED, true);
            if (shouldBreakOnPiercingExhausted()
                    || (target instanceof LivingEntity && shouldBreakOnEntityHit())) {
                handleBulletBreak();
                return;
            }
            stopAfterPiercing();
        }
    }

    @Override
    protected void doPostHurtEffects(LivingEntity entity) {
        super.doPostHurtEffects(entity);
        ModProjectiles.applyWeaponEnchantmentEffects(entity, this.getOwner(), this.gunItem);
        if (this.isOnFire()) {
            entity.setSecondsOnFire(5);
        }
    }

    @Override
    public void onHitBlock(BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        BlockState state = this.level().getBlockState(pos);
        boolean falling = this.hasImpacted();
        this.setHitFace(hit.getDirection());
        this.setCritical(false);
        this.lastHitEntityId = null;
        this.ignoreHitTicks = 0;
        this.piercedCount = 0;
        this.entityData.set(ID_IMPACTED, true);
        state.onProjectileHit(this.level(), state, hit, this);
        if (!falling && this.level() instanceof ServerLevel server) {
            float force = (float) Mth.clamp(this.getDeltaMovement().length() / 3.0D, 0.3D, 1.0D);
            sendImpact(server, ModParticles.BULLET_IMPACT.get(), hit, getMarkSize(),
                    showsSparks() ? Math.round(10.0F * force) : 0);
            applyBlockHitEffects(pos, state, hit);
            Vec3 point = hit.getLocation();
            SoundType sound = state.getSoundType(server, pos, this);
            server.playSound(null, point.x, point.y, point.z, sound.getBreakSound(), SoundSource.BLOCKS, 0.9F * force,
                    sound.getPitch() * 1.3F);
            this.playSound(getGroundSound(), 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
        }
        if (!falling && shouldBreakOnBlockHit()) {
            handleBulletBreak();
            return;
        }
        Vec3 off = hit.getLocation().subtract(this.getDeltaMovement().normalize().scale(0.05D));
        this.setPos(off.x, off.y, off.z);
        this.setDeltaMovement(Vec3.ZERO);
        this.inGround = true;
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.EMPTY;
    }

    @Override
    public void playerTouch(Player player) {
        if (!this.level().isClientSide && (this.inGround || this.isNoPhysics())) {
            if (this.tryPickup(player)) {
                player.take(this, 1);
                this.discard();
            }
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        return ItemStack.EMPTY;
    }

    protected void syncPersistentDataToEntityData() {
        CompoundTag persistent = this.getPersistentData();
        if (persistent.get("GunItem") != this.knownGun && persistent.contains("GunItem", 10)) {
            this.knownGun = persistent.get("GunItem");
            ItemStack persistentItem = ItemStack.of(persistent.getCompound("GunItem"));
            if (!ItemStack.matches(persistentItem, this.gunItem) && !persistentItem.isEmpty()) {
                this.gunItem = persistentItem.copy();
                this.entityData.set(ID_GUN_ITEM, this.gunItem);
                updateGunEnchantmentData();
            }
        }
        if (persistent.contains("IsCritical")) {
            boolean nbtValue = persistent.getBoolean("IsCritical");
            if (nbtValue != this.entityData.get(ID_CRITICAL)) {
                this.entityData.set(ID_CRITICAL, nbtValue);
            }
        }
        if (persistent.contains("BulletDamage")) {
            float nbtDmg = persistent.getFloat("BulletDamage");
            if (nbtDmg != this.bulletDamage) {
                this.bulletDamage = nbtDmg;
            }
        }
        if (persistent.contains("BulletKnockback")) {
            float nbtKb = persistent.getFloat("BulletKnockback");
            if (nbtKb != this.bulletKnockback) {
                this.bulletKnockback = nbtKb;
            }
        }
        if (persistent.contains("IgnoreHitTicks")) {
            int nbtTicks = persistent.getInt("IgnoreHitTicks");
            if (nbtTicks != this.ignoreHitTicks) {
                this.ignoreHitTicks = nbtTicks;
                this.entityData.set(ID_IGNORE_HIT_TICKS, nbtTicks);
            }
        }
        if (persistent.contains("PierceLevel")) {
            int nbtPierce = persistent.getInt("PierceLevel");
            if (nbtPierce != this.pierceLevel) {
                this.pierceLevel = nbtPierce;
                this.entityData.set(ID_PIERCING, this.pierceLevel);
            }
        }
        if (persistent.contains("PiercedCount")) {
            int nbtPierced = persistent.getInt("PiercedCount");
            if (nbtPierced != this.piercedCount) {
                this.piercedCount = nbtPierced;
            }
        }
        if (persistent.contains("BrokenBlocksCount")) {
            int nbtCount = persistent.getInt("BrokenBlocksCount");
            if (nbtCount != this.brokenBlocksCount) {
                this.brokenBlocksCount = nbtCount;
            }
        }
        if (persistent.contains("Color")) {
            int nbtColor = persistent.getInt("Color");
            if (nbtColor != this.color) {
                this.color = nbtColor;
                this.entityData.set(ID_COLOR, this.color);
            }
        }
    }

    private void drawTrail() {
        if (this.way.size() < 2) {
            return;
        }
        double skipped = joinLastTrail();
        this.trailTotal = 0.0D;
        for (int i = 1; i < this.way.size(); i++) {
            this.trailTotal += this.way.get(i).distanceTo(this.way.get(i - 1));
        }
        this.trailDone = 0.0D;
        for (int i = 1; i < this.way.size(); i++) {
            Vec3 from = this.way.get(i - 1);
            double length = this.way.get(i).distanceTo(from);
            if (length < 1.0E-4D) {
                continue;
            }
            Vec3 direction = this.way.get(i).subtract(from).scale(1.0D / length);
            double start = Math.min(skipped, length);
            skipped -= start;
            if (length - start > 1.0E-4D) {
                this.trailFrom = from;
                drawStretch(from.add(direction.scale(start)), direction, length - start);
            }
            this.trailDone += length;
        }
        if (skipped < 1.0E-4D) {
            this.trailEnd = this.way.get(this.way.size() - 1);
        }
        this.way.clear();
    }

    private double joinLastTrail() {
        Vec3 first = this.way.get(0);
        Vec3 direction = this.way.get(1).subtract(first).normalize();
        if (this.trailEnd == null || direction.lengthSqr() < 0.5D) {
            return 0.0D;
        }
        Vec3 gap = this.trailEnd.subtract(first);
        double over = gap.dot(direction);
        if (gap.lengthSqr() > 256.0D || over > 0.0D && gap.lengthSqr() - over * over > 0.25D) {
            return 0.0D;
        }
        if (over < -0.02D) {
            this.way.add(0, this.trailEnd);
            return 0.0D;
        }
        return Math.max(0.0D, over);
    }

    private void drawStretch(Vec3 start, Vec3 direction, double length) {
        if (isInWater()) {
            along(start, direction, length, 0.8D, (point) -> level().addParticle(ParticleTypes.BUBBLE, point.x, point.y,
                    point.z, 0.0D, 0.0D, 0.0D));
        } else {
            spawnTrail(start, direction, length);
            float[] rgb = hexToRGB(getColor());
            SmallWaveParticleData wave = new SmallWaveParticleData(rgb[0], rgb[1], rgb[2], getTrailWaveSize());
            along(start, direction, length, getTrailWaveStep(), (point) -> level().addParticle(wave, true, point.x,
                    point.y, point.z, delay(point), 0.0D, 0.0D));
        }
        whistle(start, direction, length);
        this.trailLength += length;
    }

    protected double getTrailWaveStep() {
        return 5.0D;
    }

    protected float getTrailWaveSize() {
        return 0.25F;
    }

    private void whistle(Vec3 start, Vec3 direction, double length) {
        if (this.passedBy) {
            return;
        }
        for (Player player : this.level().players()) {
            if (player.isLocalPlayer() && player != this.getOwner()) {
                Vec3 ear = player.getEyePosition();
                double at = Mth.clamp(ear.subtract(start).dot(direction), 0.0D, length);
                Vec3 point = start.add(direction.scale(at));
                if (at > 0.0D && at < length && point.distanceToSqr(ear) < 9.0D) {
                    this.passedBy = true;
                    this.level().playLocalSound(point.x, point.y, point.z, SoundEvents.ARROW_SHOOT,
                            SoundSource.NEUTRAL, 0.6F, 1.8F, false);
                }
            }
        }
    }

    private double delay(Vec3 point) {
        return Mth.clamp((this.trailDone + point.distanceTo(this.trailFrom)) / Math.max(1.0E-4D, this.trailTotal), 0.0D,
                1.0D);
    }

    protected void spawnTrail(Vec3 start, Vec3 direction, double length) {
        dots(start, direction, length, 0.15D, 0.06F, getColor(), 0xB3401A);
    }

    protected void dots(Vec3 start, Vec3 direction, double length, double step, float size, int color, int endColor) {
        along(start, direction, length, step, (point) -> dot(point, size, color, endColor));
    }

    protected void dot(Vec3 point, float size, int color, int endColor) {
        level().addParticle(new TrailParticleData(ModParticles.BULLET_TRAIL.get(), size, color, endColor), true, point.x,
                point.y, point.z, delay(point), 0.0D, 0.0D);
    }

    protected void along(Vec3 start, Vec3 direction, double length, double step, Consumer<Vec3> action) {
        double travelled = this.trailLength;
        double next = Math.ceil(travelled / step) * step;
        for (double at = next - travelled; at < length; at += step) {
            Vec3 point = start.add(direction.scale(at));
            if (this.firedFrom == null || point.distanceToSqr(this.firedFrom) > TRAIL_START * TRAIL_START) {
                action.accept(point);
            }
        }
    }

    protected void spawnHitParticles(ServerLevel serverWorld) {
        float[] rgb = varyRGB(serverWorld.random, getColor());
        float maxScale = 0.20F;
        float minScale = 0.05F;
        float size = minScale + serverWorld.random.nextFloat() * (maxScale - minScale);
        Entity owner = getOwner();
        if (owner != null) {
            double distanceSqr = owner.distanceToSqr(this);
            double maxDistanceSqr = 64.0D;
            float distanceFactor = (float) Math.min(distanceSqr / maxDistanceSqr, 1.0D);
            size = minScale + (maxScale - minScale) * distanceFactor * (0.5F + serverWorld.random.nextFloat() * 0.5F);
        }
        serverWorld.sendParticles(new CustomHitParticleData(rgb[0], rgb[1], rgb[2], size), getX(), getY(), getZ(), 1,
                0.0D, 0.0D, 0.0D, 0.0D);
        Vec3 point = middle(this.position());
        sendWave(serverWorld, point, 0.4F);
        if (showsSparks()) {
            sendSparks(serverWorld, point, 6);
        }
    }

    protected boolean showsSparks() {
        return true;
    }

    protected float getMarkSize() {
        return 0.25F;
    }

    private void sendImpact(ServerLevel server, ParticleType<SurfaceParticleData> type, BlockHitResult hit, float size,
            int sparks) {
        show(server, new SurfaceParticleData(type, size, hit.getDirection(), getColor(), sparks), hit.getLocation(), 1,
                0.0D, 0.0D);
    }

    protected void sendWave(ServerLevel server, Vec3 point, float size) {
        float[] rgb = hexToRGB(getColor());
        show(server, new SmallWaveParticleData(rgb[0], rgb[1], rgb[2], size), point, 1, 0.0D, 0.0D);
    }

    protected void sendSparks(ServerLevel server, Vec3 point, int count) {
        float[] rgb = hexToRGB(getColor());
        show(server, new AttachedParticleData(ModParticles.BULLET_SPARK.get(), 0.05F, rgb[0], rgb[1], rgb[2]), point,
                count, 0.03D, 0.18D);
    }

    private static void show(ServerLevel server, ParticleOptions particle, Vec3 point, int count, double spread,
            double speed) {
        for (ServerPlayer player : server.players()) {
            if (player.distanceToSqr(point) < SHOWN_BLOCKS * SHOWN_BLOCKS) {
                server.sendParticles(player, particle, true, point.x, point.y, point.z, count, spread, spread, spread,
                        speed);
            }
        }
    }

    protected boolean isCustomBreakableBlockData(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        CompoundTag data = this.getPersistentData();
        ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        if (!data.contains("ProjectileAllowedBreakBlocks")) {
            return false;
        }
        List<String> rules = new ArrayList<>();
        if (data.contains("ProjectileAllowedBreakBlocks", Tag.TAG_LIST)) {
            ListTag list = data.getList("ProjectileAllowedBreakBlocks", Tag.TAG_STRING);
            for (Tag t : list) {
                String s = t.getAsString().trim();
                if (!s.isEmpty()) {
                    rules.add(s);
                }
            }
        } else if (data.contains("ProjectileAllowedBreakBlocks", Tag.TAG_STRING)) {
            String value = data.getString("ProjectileAllowedBreakBlocks").trim();
            if (value.isEmpty()) {
                return false;
            }
            if (value.startsWith("[") && value.endsWith("]")) {
                value = value.substring(1, value.length() - 1);
            }
            for (String s : value.split(",")) {
                String trimmed = s.trim();
                if (!trimmed.isEmpty()) {
                    rules.add(trimmed);
                }
            }
        }
        if (rules.isEmpty()) {
            return false;
        }
        boolean hasAny = false;
        for (String r : rules) {
            if (r.equalsIgnoreCase("any")) {
                hasAny = true;
                break;
            }
        }
        if (hasAny) {
            for (String rule : rules) {
                String r = rule.trim();
                if (!r.startsWith("!"))
                    continue;
                String clean = r.substring(1).trim();
                boolean matches = false;
                if (clean.startsWith("#")) {
                    ResourceLocation tagLoc = ResourceLocation.tryParse(clean.substring(1));
                    if (tagLoc != null) {
                        matches = state.is(TagKey.create(Registries.BLOCK, tagLoc));
                    }
                } else {
                    ResourceLocation ruleLoc = ResourceLocation.tryParse(clean);
                    matches = ruleLoc != null && ruleLoc.equals(blockId);
                }
                if (matches) {
                    return false;
                }
            }
            return true;
        } else {
            for (String rule : rules) {
                String r = rule.trim();
                boolean negated = r.startsWith("!");
                String clean = negated ? r.substring(1).trim() : r;
                boolean matches = false;
                if (clean.startsWith("#")) {
                    ResourceLocation tagLoc = ResourceLocation.tryParse(clean.substring(1));
                    if (tagLoc != null) {
                        matches = state.is(TagKey.create(Registries.BLOCK, tagLoc));
                    }
                } else {
                    ResourceLocation ruleLoc = ResourceLocation.tryParse(clean);
                    matches = ruleLoc != null && ruleLoc.equals(blockId);
                }
                if (matches) {
                    return !negated;
                }
            }
            return false;
        }
    }

    public void setBreakableBlocks(String... rules) {
        if (rules == null || rules.length == 0) {
            this.getPersistentData().remove("ProjectileAllowedBreakBlocks");
            return;
        }
        CompoundTag data = this.getPersistentData();
        ListTag list = new ListTag();
        for (String rule : rules) {
            if (rule != null && !rule.trim().isEmpty()) {
                list.add(StringTag.valueOf(rule.trim()));
            }
        }
        data.put("ProjectileAllowedBreakBlocks", list);
    }

    public void handleBulletBreak() {
        if (!this.level().isClientSide) {
            this.entityData.set(ID_IMPACTED, true);
        }
        this.spent = true;
    }

    private void discardWithSmoke(ServerLevel serverWorld) {
        serverWorld.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        discard();
    }

    protected float[] hexToRGB(int hexColor) {
        if (hexColor == 0) {
            return new float[] { 1.0F, 1.0F, 1.0F };
        }
        return new float[] { ((hexColor >> 16) & 0xFF) / 255.0F, ((hexColor >> 8) & 0xFF) / 255.0F,
                (hexColor & 0xFF) / 255.0F };
    }

    protected float[] varyRGB(RandomSource random, int hexColor) {
        float[] rgb = hexToRGB(hexColor);
        float rVariation = random.nextFloat() * 0.3F - 0.15F;
        float gVariation = random.nextFloat() * 0.3F - 0.15F;
        float bVariation = random.nextFloat() * 0.3F - 0.15F;
        return new float[] { Mth.clamp(rgb[0] + rVariation, 0.0F, 1.0F), Mth.clamp(rgb[1] + gVariation, 0.0F, 1.0F),
                Mth.clamp(rgb[2] + bVariation, 0.0F, 1.0F) };
    }

    protected boolean shouldMaintainNoGravity() {
        if (this.inGround) {
            return false;
        }
        if (this.hasImpacted()) {
            return false;
        }
        if (this.piercedCount < this.pierceLevel) {
            return true;
        }
        return hasInitialNoGravity() && !this.hasImpacted();
    }

    public int getPiercingLevel() {
        return this.pierceLevel;
    }

    public int getPiercedCount() {
        return this.piercedCount;
    }

    public void setPiercedCount(int count) {
        this.piercedCount = Math.max(0, count);
        this.getPersistentData().putInt("PiercedCount", this.piercedCount);
    }

    public void resetPiercedCount() {
        this.piercedCount = 0;
        this.getPersistentData().putInt("PiercedCount", 0);
    }

    public void setPiercingLevel(int level) {
        this.pierceLevel = Math.max(0, level);
        this.getPersistentData().putInt("PierceLevel", this.pierceLevel);
        this.entityData.set(ID_PIERCING, this.pierceLevel);
    }

    protected void applyKnockback(LivingEntity target) {
        double knockbackResistance = target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        double knockbackFactor = 1.0 - Math.min(knockbackResistance, 1.0);
        if (knockbackFactor <= 0)
            return;
        float baseKnockback = this.bulletKnockback;
        int knockbackLevel = EnchantmentHelper.getTagEnchantmentLevel(Enchantments.KNOCKBACK, this.gunItem);
        if (knockbackLevel > 0) {
            baseKnockback += knockbackLevel * 0.8F;
        }
        float knockbackStrength = baseKnockback * 0.5F;
        if (this.isCritical()) {
            knockbackStrength += 0.6F;
        }
        if (knockbackStrength > 0.0F) {
            target.knockback(knockbackStrength * (float) knockbackFactor, -this.getDeltaMovement().x,
                    -this.getDeltaMovement().z);
        }
    }

    private void stopAfterPiercing() {
        ModProjectiles.reverseMovementAndRotation(this);
        this.setCritical(false);
    }

    private void handleShieldBlock(LivingEntity target, DamageSource source, float damage, Entity owner) {
        boolean canDisable = owner instanceof LivingEntity livingOwner
                && canDisableShield(target.getUseItem(), target, livingOwner);
        target.hurt(source, damage);
        if (canDisable) {
            ModProjectiles.handleBlocking(target, owner, this.gunItem, this.level(), this,
                    getShieldDisableCooldownTicks());
        } else {
            this.setCritical(false);
            this.playSound(getHitSound(), 1.0F, 1.0F);
            ModProjectiles.reverseMovementAndRotation(this);
        }
    }

    protected void applyHitEffects(Entity entity, EntityHitResult hitResult) {
    }

    protected void applyBlockHitEffects(BlockPos pos, BlockState state, BlockHitResult hitResult) {
    }

    public void initializeGunItem(@Nullable ItemStack gunItem) {
        this.gunItem = gunItem != null && !gunItem.isEmpty() ? gunItem.copy() : getDefaultGunItem();
        this.entityData.set(ID_GUN_ITEM, this.gunItem);
        this.getPersistentData().put("GunItem", this.gunItem.save(new CompoundTag()));
    }

    public void setGunItem(@Nullable ItemStack newGunItem) {
        this.gunItem = newGunItem != null && !newGunItem.isEmpty() ? newGunItem.copy() : getDefaultGunItem();
        if (!ItemStack.matches(this.entityData.get(ID_GUN_ITEM), this.gunItem)) {
            this.entityData.set(ID_GUN_ITEM, this.gunItem);
            this.getPersistentData().put("GunItem", this.gunItem.save(new CompoundTag()));
            updateGunEnchantmentData();
        }
    }

    @Nullable
    public ItemStack getGunItem() {
        return this.gunItem.copy();
    }

    protected void initializeBulletItem() {
        ItemStack defaultBullet = getDefaultBulletItem();
        this.bulletItem = (defaultBullet != null && !defaultBullet.isEmpty()) ? defaultBullet.copy()
                : new ItemStack(BottomItems.BULLET.get());
    }

    public ItemStack getBulletItem() {
        return this.bulletItem.copy();
    }

    public void setBulletItem(ItemStack bulletItem) {
        this.bulletItem = (bulletItem != null && !bulletItem.isEmpty()) ? bulletItem.copy()
                : new ItemStack(BottomItems.BULLET.get());
    }

    public void updateGunEnchantmentData() {
        if (this.gunItem.isEmpty())
            return;
        int enchantPierce = EnchantmentHelper.getTagEnchantmentLevel(Enchantments.PIERCING, this.gunItem);
        this.pierceLevel = Math.max(this.pierceLevel, enchantPierce);
        this.entityData.set(ID_PIERCING, this.pierceLevel);
    }

    public void setBulletDamage(float damage) {
        this.bulletDamage = damage;
        this.getPersistentData().putFloat("BulletDamage", damage);
    }

    public void setBulletKnockback(float strength) {
        this.bulletKnockback = strength;
        this.getPersistentData().putFloat("BulletKnockback", strength);
    }

    public void setCritical(boolean critical) {
        this.entityData.set(ID_CRITICAL, critical);
        this.getPersistentData().putBoolean("IsCritical", critical);
    }

    public boolean isCritical() {
        return this.entityData.get(ID_CRITICAL);
    }

    public boolean hasImpacted() {
        return this.entityData.get(ID_IMPACTED);
    }

    public void activateIgnoreHits(UUID hitEntityId) {
        if (hitEntityId == null)
            return;
        this.lastHitEntityId = hitEntityId;
        this.ignoreHitTicks = getIgnoreHitTicks();
        this.entityData.set(ID_IGNORE_HIT_TICKS, this.ignoreHitTicks);
        this.getPersistentData().putInt("IgnoreHitTicks", this.ignoreHitTicks);
    }

    public int getIgnoreHitTicks() {
        return 10;
    }

    public int getShieldDisableCooldownTicks() {
        return 0;
    }

    public boolean canDisableShield(ItemStack shield, LivingEntity shieldHolder, Entity owner) {
        return false;
    }

    public void setColor(int color) {
        this.color = color;
        this.entityData.set(ID_COLOR, color);
        this.getPersistentData().putInt("Color", this.color);
    }

    public int getColor() {
        return this.entityData.get(ID_COLOR);
    }

    protected boolean shouldBreakOnEntityHit() {
        return true;
    }

    protected boolean shouldBreakOnBlockHit() {
        return false;
    }

    protected boolean shouldBreakOnPiercingExhausted() {
        return false;
    }

    public int getMaxBlockBreaks() {
        return 1;
    }

    protected boolean shouldBreakAfterMaxBlockBreaks() {
        return false;
    }

    public int getBrokenBlocksCount() {
        return this.brokenBlocksCount;
    }

    public void resetBrokenBlocksCount() {
        this.brokenBlocksCount = 0;
        this.getPersistentData().putInt("BrokenBlocksCount", 0);
    }

    public void setHitFace(Direction face) {
        this.hitFace = face;
    }

    public Direction getHitFace() {
        return hitFace;
    }
}
