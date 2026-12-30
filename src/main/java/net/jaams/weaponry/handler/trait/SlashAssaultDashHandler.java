package net.jaams.weaponry.handler.trait;

import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import net.jaams.weaponry.util.ModUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SlashAssaultDashHandler {
    private static final int CUT_TICKS = 20;

    private static final Map<UUID, List<SlashAssaultDashHandler>> ACTIVE = new ConcurrentHashMap<>();

    private final Level level;
    private final AssaultDashPathHandler path;
    private final double reach;
    private final Runnable firstHit;
    private final Consumer<LivingEntity> cut;
    private final Set<LivingEntity> marked = new LinkedHashSet<>();
    private int ticks;

    private SlashAssaultDashHandler(LivingEntity player, Vec3 direction, double reach, Runnable firstHit,
            Consumer<LivingEntity> cut) {
        this.level = player.level();
        this.path = new AssaultDashPathHandler(player.getX(), player.getY(), player.getZ(), direction.x, direction.z);
        this.reach = reach;
        this.firstHit = firstHit;
        this.cut = cut;
    }

    public static void start(LivingEntity player, Vec3 direction, double reach, Runnable firstHit,
            Consumer<LivingEntity> cut) {
        if (!player.level().isClientSide()) {
            ACTIVE.computeIfAbsent(player.getUUID(), id -> new ArrayList<>())
                    .add(new SlashAssaultDashHandler(player, direction, reach, firstHit, cut));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player)
            tickAll(player);
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (!ACTIVE.isEmpty() && !(entity instanceof Player) && !entity.level().isClientSide())
            tickAll(entity);
    }

    private static void tickAll(LivingEntity player) {
        List<SlashAssaultDashHandler> dashes = ACTIVE.get(player.getUUID());
        if (dashes == null)
            return;
        for (Iterator<SlashAssaultDashHandler> iterator = dashes.iterator(); iterator.hasNext();) {
            if (iterator.next().tick(player))
                iterator.remove();
        }
        if (dashes.isEmpty())
            ACTIVE.remove(player.getUUID());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof Player) && !event.getLevel().isClientSide())
            ACTIVE.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ACTIVE.clear();
    }

    private boolean tick(LivingEntity player) {
        if (!player.isAlive() || player.level() != this.level)
            return true;
        if (this.path.advance(player.getX(), player.getY(), player.getZ()))
            markTargets(player);
        if (++this.ticks < CUT_TICKS)
            return false;
        for (LivingEntity target : this.marked) {
            if (target.isAlive() && target.level() == this.level)
                this.cut.accept(target);
        }
        return true;
    }

    private void markTargets(LivingEntity player) {
        double height = this.reach * 0.5D;
        AABB from = player.getBoundingBox().move(this.path.x(0.0D) - player.getX(), this.path.y(0.0D) - player.getY(),
                this.path.z(0.0D) - player.getZ());
        AABB area = from.minmax(player.getBoundingBox()).inflate(this.reach, height, this.reach);
        for (LivingEntity target : this.level.getEntitiesOfClass(LivingEntity.class, area,
                target -> canCut(player, target))) {
            if (this.marked.contains(target)
                    || !this.path.passes(target.getX(), target.getZ(), target.getBbWidth() * 0.5D, this.reach))
                continue;
            double part = this.path.nearest(target.getX(), target.getZ());
            Vec3 passing = new Vec3(this.path.x(part), this.path.y(part), this.path.z(part));
            if (target.getY() > passing.y + player.getBbHeight() + height
                    || target.getY() + target.getBbHeight() < passing.y - height
                    || !isInSight(player, passing.add(0.0D, player.getEyeHeight(), 0.0D), target))
                continue;
            this.marked.add(target);
            if (this.marked.size() == 1)
                this.firstHit.run();
        }
    }

    private static boolean canCut(LivingEntity player, LivingEntity target) {
        return target != player && target.isAlive() && !target.isSpectator()
                && !(target instanceof Player other && other.isCreative()) && !ModUtils.isAlliedEntity(player, target);
    }

    private boolean isInSight(LivingEntity player, Vec3 eyes, LivingEntity target) {
        for (Vec3 point : new Vec3[] {target.getBoundingBox().getCenter(), target.getEyePosition()}) {
            if (this.level.clip(new ClipContext(eyes, point, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                    player)).getType() == HitResult.Type.MISS)
                return true;
        }
        return false;
    }
}
