package net.jaams.weaponry.compat.punchy;

import net.jaams.weaponry.client.animation.AssaultAnimations;
import net.jaams.weaponry.util.ModTraits;
import net.jaams.weaponry.client.animation.GunPose;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.jaams.weaponry.client.animation.GuardPose;
import net.jaams.weaponry.client.animation.WeaponGrip;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.jaams.weaponry.client.animation.HandHold;
import net.jaams.weaponry.client.animation.ChargePose;
import net.jaams.weaponry.client.animation.ChargeAnimations;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.jaams.weaponry.client.animation.GunAnimation;
import net.jaams.weaponry.client.animation.GunAnimations;
import net.jaams.weaponry.client.animation.ViewMotion;
import net.jaams.weaponry.configuration.client.AssortedClientConfig;
import net.jaams.weaponry.configuration.client.GunSystemClientConfig;
import net.jaams.weaponry.util.ModGuns;
import net.jaams.weaponry.util.ModTags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
final class PunchyItems {
    private enum Grip {
        GUN,
        CENTER,
        WORN,
        SPEAR,
        REVERSE,
        RING
    }

    private static final long CALM_NANOS = 200_000_000L;
    private static final int MIN_THROW_TICKS = 4;
    private static final long THROW_NANOS = (long) (ChargePose.THROW_TICKS * 50_000_000L);
    private static final long RELEASE_NANOS = (long) (ChargePose.RELEASE_TICKS * 50_000_000L);
    private static final Vector3f DAGGER_LIFT = new Vector3f(-0.28F, 1.0F, -0.38F);
    private static final float LIFT_RATE = 9.0F;
    private static final long LOOSE_NANOS = 150_000_000L;

    private static final float FORE_END = 0.5F;
    private static final float FORE_END_BELOW = 0.05F;
    private static final float PUMP_LENGTH = 0.14F;
    private static final float PALM = 0.56F;
    private static final float FIST = 0.5F;
    private static final float GRIP_Y = -0.125F;
    private static final float GRIP_Z = 0.09F;
    private static final float BOW_HOLD = 2.7F;
    private static final float TOUCH = 0.004F;
    private static final float INSIDE = 0.03F;
    private static final float STRING_INSIDE = 0.09F;
    private static final float BELOW = 0.75F;
    private static final float BEHIND = 0.25F;
    private static final long DRAWN_NANOS = 500_000_000L;
    private static final long GUARD_HOLD_NANOS = 150_000_000L;

    private static final long ARROW_NANOS = 300_000_000L;
    private static final long MISSING_NANOS = 1_500_000_000L;
    private static final long CARRY_NANOS = 4_000_000_000L;
    private static final long LATE_NANOS = 2_500_000_000L;
    private static final float NEAR = 0.10F;
    private static final int STEADY_FRAMES = 3;
    private static final long LOW_NANOS = 600_000_000L;
    private static final float LOW_RAISE_SECONDS = 0.25F;
    private static final long CONFIRM_NANOS = 500_000_000L;
    private static final long GONE_NANOS = 3_000_000_000L;
    private static final long CATCH_NANOS = 60_000_000_000L;
    private static final float DIP_SECONDS = 0.20F;
    private static final float RISE_SECONDS = 0.30F;
    private static final float DIP = 0.95F;
    private static final float CHANGE_SECONDS = 0.16F;
    private static final float SINK_RATE = 14.0F;

    private static final Vector3f[] THRUST_PALM = {new Vector3f(0.40F, -0.36F, -0.50F),
            new Vector3f(0.15F, -0.25F, -1.05F)};
    private static final Vector3f[] THRUST_ARM = {new Vector3f(-0.10F, 0.14F, -1.0F), new Vector3f(-0.16F, 0.22F, -1.0F)};
    private static final Vector3f[] THRUST_BLADE = {new Vector3f(-0.14F, 0.06F, -1.0F),
            new Vector3f(-0.18F, 0.14F, -1.0F)};

    private static final class Arm {
        final HandHold hold = new HandHold();
        long time;
        final Matrix4f restArm = new Matrix4f();
        final Matrix4f restItem = new Matrix4f();
        final Matrix4f arm = new Matrix4f();
        final Matrix4f item = new Matrix4f();
        boolean rested;
        boolean restedItem;
        boolean posesItem;
        final Matrix4f drawn = new Matrix4f();
        long busyTime;
        Item held = Items.AIR;
        ChargePose.Settings charge;
        ItemStack chargeStack = ItemStack.EMPTY;
        float chargeTicks;
        long throwTime;
        long thrownEnd;
        int slot;
        final Matrix4f pulled = new Matrix4f();
        long pullTime;
        Item pulledItem = Items.AIR;
        float loose = 1.0F;
        Item other = Items.AIR;
        boolean thrown;
        int throwCount;
        Item thrownItem = Items.AIR;
        long thrownTime;
        boolean flown;
        boolean dips;
        float low;
        boolean catches;
        Item carryItem = Items.AIR;
        ChargePose.Settings settings;
        ItemStack settingsOf;
        long settingsTime;
        float lift;
        long liftTime;
        float sink;
        long sinkTime;
        String action = "";
        float fade;
        final Matrix4f lastArm = new Matrix4f();
        final Matrix4f lastItem = new Matrix4f();
        final Matrix4f fadeArm = new Matrix4f();
        final Matrix4f fadeItem = new Matrix4f();
        boolean fadesItem;
        final Matrix4f asked = new Matrix4f();
        int askedFrame = -9;
        Item askedItem = Items.AIR;
        long carryTime;
        int steady;
        int near;
        boolean carried;
        int posedFrame = -9;
        boolean returns;
        long helpedTime;
        boolean hidden;

        boolean isThrowing(long now) {
            return this.throwTime != 0L && now - this.throwTime < THROW_NANOS + CONFIRM_NANOS;
        }

        boolean isLettingGo(long now) {
            return this.throwTime != 0L && this.thrown && now - this.throwTime < RELEASE_NANOS;
        }
    }

    private static final Arm[] ARMS = {new Arm(), new Arm()};
    private static final long[] GUARD_TIME = new long[2];
    private static final long[] GUARD_START = new long[2];
    private static long arrowTime;

    private record GripKey(BakedModel model, boolean leftArm, float along, float depth, boolean wing, boolean down,
            boolean handle) {
    }

    private static final int MAX_GRIPS = 256;
    private static final Map<GripKey, Held> GRIPS = new HashMap<>();

    private record Held(Vector3f point, Matrix4f turn) {
    }

    private static final List<Map<Item, Matrix4f>> SHIFTS = List.of(new HashMap<>(), new HashMap<>());

    private record Stance(Matrix4f arm, Matrix4f item) {
    }

    private static final Map<Item, Stance> STANCES = new HashMap<>();

    private static final Matrix4f[] GUN = {new Matrix4f(), new Matrix4f()};
    private static final int[] GUN_FRAME = {-9, -9};
    private static final Item[] GUN_ITEM = {Items.AIR, Items.AIR};
    private static final int[] DRAWN_FRAME = {-9, -9};

    private PunchyItems() {
    }

    @Nullable
    private static Grip gripOf(ItemStack stack) {
        if (ModGuns.isGun(stack))
            return Grip.GUN;
        if (stack.is(ModTags.TWINBLADES))
            return Grip.CENTER;
        if (stack.is(ModTags.GAUNTLETS) || stack.is(ModTags.KNUCKLES) || stack.is(ModTags.CLAWS)
                || stack.is(ModTags.KATARS))
            return Grip.WORN;
        if (stack.is(ModTags.REVERSE_DAGGERS))
            return Grip.REVERSE;
        if (stack.is(ModTags.RINGS))
            return Grip.RING;
        if (stack.is(ModTags.SPEARS) || stack.is(ModTags.ROYAL_SPEARS))
            return Grip.SPEAR;
        return null;
    }

    static boolean draw(Player player, InteractionHand hand, boolean leftArm, ItemStack stack, Matrix4f root,
            @Nullable Matrix4f placed, @Nullable Matrix4f arm, MultiBufferSource buffers, int light, int overlay, float partialTick) {
        Grip grip = gripOf(stack);
        Arm state = ARMS[hand.ordinal()];
        DRAWN_FRAME[hand.ordinal()] = PunchyAnimationCompat.frame();
        boolean on = state.hold.isOn();
        float side = leftArm ? -1.0F : 1.0F;
        PoseStack pose = new PoseStack();
        if (grip == Grip.WORN) {
            Matrix4f worn = on ? state.drawn : arm;
            place(pose, worn == null ? root : onArm(worn, side));
            wear(pose, stack);
        } else {
            boolean calm = !on && stack.is(state.held) && System.nanoTime() - state.busyTime > CALM_NANOS;
            if (grip == null) {
                place(pose, settle(state, stack, leftArm, root, placed, calm));
            } else {
                place(pose, grip == Grip.REVERSE && arm != null ? onArm(on ? state.drawn : arm, side) : root);
            }
            if (grip == Grip.GUN) {
                holdGun(pose, player, hand, stack, side, partialTick);
            } else if (grip == Grip.CENTER) {
                pose.translate(0.0F, -0.33F, 0.02F);
            } else if (grip == Grip.REVERSE) {
                pose.translate(0.0F, -0.66F, 0.1F);
                pose.mulPose(Axis.XP.rotationDegrees(5.0F));
            } else if (grip == Grip.RING) {
                pose.translate(0.0F, -0.2F, 0.08F);
                pose.mulPose(Axis.XP.rotationDegrees(-80.0F));
            } else if (grip == Grip.SPEAR) {
                pose.translate(0.0F, -AssortedClientConfig.PUNCHY_SPEAR_DROP.get().floatValue(), 0.026F);
            }
            Matrix4f live = pose.last().pose();
            if (on) {
                Matrix4f item = new Matrix4f(state.restedItem ? state.restItem : state.item);
                Vector3f palm = new Vector3f(side / 16.0F, -FIST, 0.0F);
                if (state.posesItem)
                    blend(item, state.item, state.hold.pose(), palm, palm);
                else if (!state.restedItem)
                    item.set(new Matrix4f(state.drawn).invertAffine().mul(live));
                Vector3f hold = state.drawn.transformPosition(palm);
                Matrix4f held = blend(new Matrix4f(live), new Matrix4f(state.drawn).mul(item), state.hold.hold(), hold,
                        hold);
                if (held.isFinite())
                    live = held;
                pose = new PoseStack();
                place(pose, live);
                if (grip == Grip.GUN)
                    GUN[hand.ordinal()].set(live);
            } else {
                if (arm != null && calm) {
                    state.restItem.set(new Matrix4f(arm).invertAffine().mul(live));
                    state.restedItem = true;
                }
                if (arm != null && calm && state.rested && isThrowable(player, hand, stack))
                    STANCES.put(stack.getItem(), new Stance(mirror(new Matrix4f(state.restArm), side),
                            mirror(new Matrix4f(state.restItem), side)));
                if (grip == null)
                    return false;
            }
        }
        render(player, stack, contextOf(leftArm), leftArm, pose, buffers, light, overlay);
        return true;
    }

    static boolean hides(Player player, InteractionHand hand, ItemStack drawn) {
        Arm state = ARMS[hand.ordinal()];
        if (!drawn.is(state.thrownItem) || state.isLettingGo(System.nanoTime()))
            return false;
        return state.flown || !player.getItemInHand(hand).is(state.thrownItem)
                && System.nanoTime() - state.thrownTime < GONE_NANOS;
    }

    private static boolean isThrowable(Player player, InteractionHand hand, ItemStack stack) {
        if (stack != player.getItemInHand(hand))
            return false;
        ChargePose.Settings settings = settingsOf(player, hand);
        return settings != null && settings.grip == null;
    }

    private static Matrix4f settle(Arm state, ItemStack stack, boolean leftArm, Matrix4f root, @Nullable Matrix4f placed,
            boolean calm) {
        Map<Item, Matrix4f> shifts = SHIFTS.get(leftArm ? 1 : 0);
        int frame = PunchyAnimationCompat.frame();
        if (placed != null) {
            if (calm && state.askedFrame == frame && stack.is(state.askedItem)) {
                Matrix4f shift = new Matrix4f(state.asked).invertAffine().mul(placed);
                if (shift.isFinite())
                    shifts.put(stack.getItem(), shift);
            }
            return placed;
        }
        state.asked.set(root);
        state.askedFrame = frame;
        state.askedItem = stack.getItem();
        Matrix4f shift = shifts.get(stack.getItem());
        return shift == null ? root : new Matrix4f(root).mul(shift);
    }

    private static Matrix4f mirror(Matrix4f place, float side) {
        return side > 0.0F ? place : place.scaleLocal(-1.0F, 1.0F, 1.0F).scale(-1.0F, 1.0F, 1.0F);
    }

    private static void render(Player player, ItemStack stack, ItemDisplayContext context, boolean leftArm,
            PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Minecraft.getInstance().getItemRenderer().renderStatic(player, stack, context, leftArm, pose, buffers,
                player.level(), light, overlay, player.getId() + context.ordinal());
    }

    static Matrix4f blend(Matrix4f from, Matrix4f to, float weight) {
        return blend(from, to, weight, from.transformPosition(new Vector3f(0.0F, -PALM, 0.0F)),
                to.transformPosition(new Vector3f(0.0F, -PALM, 0.0F)));
    }

    private static Matrix4f blend(Matrix4f from, Matrix4f to, float weight, Vector3f start, Vector3f finish) {
        Vector3f center = from.invertAffine(new Matrix4f()).transformPosition(new Vector3f(start))
                .lerp(to.invertAffine(new Matrix4f()).transformPosition(new Vector3f(finish)), weight);
        Vector3f size = from.getScale(new Vector3f()).lerp(to.getScale(new Vector3f()), weight);
        Quaternionf turn = from.getUnnormalizedRotation(new Quaternionf())
                .slerp(to.getUnnormalizedRotation(new Quaternionf()), weight);
        return from.translationRotateScale(new Vector3f(start).lerp(finish, weight), turn, size)
                .translate(center.negate());
    }

    private static void place(PoseStack pose, Matrix4f matrix) {
        pose.mulPoseMatrix(matrix);
        pose.last().normal().mul(new Matrix3f().set(matrix.getUnnormalizedRotation(new Quaternionf())));
    }

    private static Matrix4f onArm(Matrix4f arm, float side) {
        return new Matrix4f(arm).rotateZ((float) Math.PI).rotateX((float) -Math.PI / 2.0F).rotateY((float) Math.PI)
                .translate(side / 16.0F, 0.125F, -0.625F);
    }

    private static void wear(PoseStack pose, ItemStack stack) {
        if (stack.is(ModTags.GAUNTLETS)) {
            pose.translate(0.0F, -0.125F, 0.134F);
            pose.scale(1.08F, 1.08F, 1.08F);
            pose.translate(0.0F, 0.125F, -0.134F);
            return;
        }
        if (stack.is(ModTags.KNUCKLES)) {
            pose.translate(0.0F, -0.23F, 0.24F);
        } else if (stack.is(ModTags.CLAWS)) {
            pose.translate(0.0F, -0.26F, 0.22F);
            pose.scale(1.2F, 1.2F, 1.0F);
        } else {
            pose.translate(0.0F, -0.18F, 0.16F);
        }
        pose.mulPose(Axis.XP.rotationDegrees(-80.0F));
    }

    private static void holdGun(PoseStack pose, Player player, InteractionHand hand, ItemStack stack, float side,
            float partialTick) {
        GunAnimation.Settings settings = GunAnimations.contextSettings(player, hand, stack);
        pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
        GUN[hand.ordinal()].set(pose.last().pose());
        GUN_FRAME[hand.ordinal()] = PunchyAnimationCompat.frame();
        GUN_ITEM[hand.ordinal()] = stack.getItem();
        if (!GunSystemClientConfig.GUN_SHOT_ANIMATION.get()) {
            pose.mulPose(Axis.XP.rotationDegrees(-settings.modelAngle));
            return;
        }
        GunAnimation.Frame frame = GunAnimations.sample(player, hand, settings, partialTick);
        pose.mulPose(Axis.YP.rotationDegrees(side * frame.roll));
        pose.mulPose(Axis.XP.rotationDegrees(frame.itemX2));
        boolean longGun = settings.modelAngle == 0.0F;
        ViewMotion.turnAround(pose, Axis.XP, frame.spin, 0.0F, longGun ? 0.08F : -0.1F, longGun ? 0.09F : -0.04F);
    }

    static boolean isGuarding(Player player, InteractionHand hand) {
        long now = System.nanoTime();
        ItemStack stack = player.getItemInHand(hand);
        if (!ModTraits.isGuardStanceItem(stack) && !ModTraits.isParryGuardItem(stack))
            return false;
        int index = hand.ordinal();
        boolean blocks = player.isUsingItem() && player.getUsedItemHand() == hand;
        if (blocks) {
            GUARD_TIME[index] = now;
            if (GUARD_START[index] == 0L)
                GUARD_START[index] = now;
        } else if (now - GUARD_TIME[index] >= GUARD_HOLD_NANOS) {
            GUARD_START[index] = 0L;
        }
        return blocks || now - GUARD_TIME[index] < GUARD_HOLD_NANOS;
    }

    static boolean hidesArrow() {
        return System.nanoTime() - arrowTime < ARROW_NANOS;
    }

    static float sink(Player player, InteractionHand hand, long since) {
        Arm state = ARMS[hand.ordinal()];
        long now = System.nanoTime();
        float seconds = (now - state.sinkTime) / 1.0E9F;
        state.sinkTime = now;
        boolean missing = isLongGun(player.getItemInHand(hand)) && now - since < MISSING_NANOS
                && !PunchyAnimationCompat.isLeaving(hand)
                && PunchyAnimationCompat.frame() - DRAWN_FRAME[hand.ordinal()] > 2;
        state.sink = seconds > 0.5F ? 0.0F
                : GunPose.approach(state.sink, missing ? 1.0F : 0.0F, SINK_RATE, Math.min(seconds, 0.05F));
        return state.sink;
    }

    static boolean hold(Player player, InteractionHand hand, boolean leftArm, float partialTick,
            @Nullable AssaultAnimations.Moment thrust, boolean occupied, boolean changing, boolean returned,
            Matrix4f out) {
        Arm state = ARMS[hand.ordinal()];
        ItemStack stack = player.getItemInHand(hand);
        float side = leftArm ? -1.0F : 1.0F;
        long now = System.nanoTime();
        float seconds = (now - state.time) / 1.0E9F;
        state.time = now;
        if (seconds > 0.5F || returned) {
            state.hold.clear();
            state.throwTime = 0L;
            state.charge = null;
            state.thrown = false;
            state.flown = false;
            state.dips = false;
            state.low = 0.0F;
            state.pullTime = 0L;
            state.helpedTime = 0L;
            state.rested = false;
            state.restedItem = false;
            state.returns = false;
        }
        if (returned)
            state.returns = true;
        else if (!PunchyAnimationCompat.isReturning())
            state.returns = false;
        boolean active = true;
        boolean carrying = isCarrying(player, hand);
        boolean follows = stack.isEmpty() && isSupporting(player, hand);
        String action = "";
        boolean charging = isCharging(player, hand);
        updateThrow(player, hand, stack, state, charging, now);
        if (state.isThrowing(now)) {
            charge(player, stack, leftArm, state, side, (now - state.throwTime) / 5.0E7F, 0.0F);
            action = "throw";
            state.thrownEnd = now;
        } else if (carrying) {
            carry(player, stack, side, partialTick, state, out);
        } else if (changing && !state.hold.isPosed() && !returned && !follows) {
            active = false;
        } else if (isGuarding(player, hand)) {
            guard(player, hand, leftArm, partialTick, side, state);
            action = "guard";
        } else if (charging) {
            state.charge = settingsOf(player, hand);
            if (!ItemStack.isSameItemSameTags(stack, state.chargeStack))
                state.chargeStack = stack.copyWithCount(1);
            state.chargeTicks = player.getTicksUsingItem() + partialTick;
            if (state.charge.grip != null)
                arrowTime = now;
            charge(player, stack, leftArm, state, side, -1.0F, player.tickCount + partialTick);
            action = "charge";
        } else if (isPulling(player, hand)) {
            pull(player, hand, side, partialTick, state);
            action = "pull";
            state.pulled.set(state.arm);
            state.pullTime = now;
            state.pulledItem = player.getItemInHand(GunAnimations.other(hand)).getItem();
        } else if (now - state.pullTime < LOOSE_NANOS * state.loose
                && player.getItemInHand(GunAnimations.other(hand)).is(state.pulledItem)) {
            state.arm.set(state.pulled).translateLocal(0.0F, 0.0F,
                    state.loose * ChargePose.recoil((now - state.pullTime) / 5.0E7F));
            state.posesItem = false;
            action = "pull";
        } else if (stack.isEmpty() && isSupporting(player, hand)) {
            active = support(player, hand, leftArm, partialTick, state);
            state.loose = 1.0F;
            action = "support";
        } else if (thrust != null) {
            thrust(player, stack, leftArm, thrust, side, state);
            action = "thrust";
        } else {
            active = false;
        }
        boolean other = !stack.is(state.held);
        if (active)
            change(state, action, side, other, Math.min(seconds, 0.05F));
        if (other) {
            state.rested &= state.isThrowing(now);
            state.restedItem = false;
            state.held = stack.getItem();
        }
        boolean helps = isHelping(player, hand);
        state.hidden = stack.isEmpty() && (hand == InteractionHand.OFF_HAND || helps);
        dip(state, stack, Math.min(seconds, 0.05F));
        float pace = state.charge != null ? 1.0F / (1.0F + 0.6F * state.charge.weight) : 1.0F;
        boolean hurry = (changing || occupied || other || player.swinging) && now - state.thrownEnd > CONFIRM_NANOS;
        state.hold.update(active, !state.hidden && hurry,
                Math.min(seconds, 0.05F) * pace);
        if (active && (returned || state.returns && action.equals("support"))) {
            state.hold.take();
            state.returns = false;
        }
        state.posedFrame = PunchyAnimationCompat.frame();

        if (state.hidden) {
            if (!state.hold.isPosed()) {
                state.hold.clear();
                if (helps ? isLeaving(player, hand) : !isPulling(player, hand))
                    return !helps && lower(state, now, out);
                out.translateLocal(0.0F, -1.5F, 0.0F);
                return true;
            }
            state.helpedTime = now;
            out.set(blend(new Matrix4f(state.arm).translateLocal(0.0F, -BELOW, BEHIND * state.loose), state.arm, state.hold.pose()));
            state.drawn.set(out);
            return out.isFinite();
        }
        state.helpedTime = 0L;
        float low = -DIP * HandHold.ease(state.low);
        if (!state.hold.isOn()) {
            if (occupied || changing || other || player.swinging || player.isUsingItem() || state.low > 0.0F)
                state.busyTime = now;
            if (now - state.busyTime > CALM_NANOS) {
                state.restArm.set(out);
                state.rested = true;
            }
            out.translateLocal(0.0F, low, 0.0F);
            return state.low > 0.0F;
        }
        Matrix4f posed = blend(new Matrix4f(state.rested ? state.restArm : out), state.arm, state.hold.pose());
        Matrix4f arm = new Matrix4f(out);
        blend(out, posed, state.hold.hold());
        if (!out.isFinite()) {
            out.set(arm);
            state.hold.clear();
            return false;
        }
        out.translateLocal(0.0F, low, 0.0F);
        state.drawn.set(out);
        return true;
    }

    private static boolean lower(Arm state, long now, Matrix4f out) {
        if (state.helpedTime == 0L)
            return false;
        float up = (now - state.helpedTime - LOW_NANOS) / 1.0E9F / LOW_RAISE_SECONDS;
        if (up >= 1.0F) {
            state.helpedTime = 0L;
            return false;
        }
        out.translateLocal(0.0F, -1.5F * (1.0F - HandHold.ease(up)), 0.0F);
        return true;
    }

    private static void dip(Arm state, ItemStack stack, float seconds) {
        if (!stack.is(state.thrownItem)) {
            state.flown = false;
            state.dips = false;
        }
        if (!state.dips) {
            state.low = Math.max(0.0F, state.low - seconds / RISE_SECONDS);
            return;
        }
        state.low = Math.min(1.0F, state.low + seconds / DIP_SECONDS);
        if (state.low >= 1.0F) {
            state.dips = false;
            state.flown = false;
        }
    }

    private static void change(Arm state, String action, float side, boolean other, float seconds) {
        if (!action.equals(state.action)) {
            boolean follows = action.equals("throw") && state.action.equals("charge");
            state.fade = state.hold.isPosed() && !state.action.isEmpty() && !action.isEmpty() && !follows ? 1.0F : 0.0F;
            state.fadeArm.set(state.lastArm);
            state.fadeItem.set(state.lastItem);
            state.fadesItem = state.posesItem && !other;
            state.action = action;
        }
        if (state.fade > 0.0F) {
            state.fade = Math.max(0.0F, state.fade - seconds / CHANGE_SECONDS);
            float weight = HandHold.ease(1.0F - state.fade);
            state.arm.set(blend(new Matrix4f(state.fadeArm), state.arm, weight));
            if (state.fadesItem && state.posesItem) {
                Vector3f fist = new Vector3f(side / 16.0F, -FIST, 0.0F);
                state.item.set(blend(new Matrix4f(state.fadeItem), state.item, weight, fist, fist));
            }
        }
        state.lastArm.set(state.arm);
        state.lastItem.set(state.item);
    }

    static void onChange(Player player, InteractionHand hand, boolean empty) {
        Arm state = ARMS[hand.ordinal()];
        ItemStack stack = player.getItemInHand(hand);
        long now = System.nanoTime();
        state.catches = empty && !stack.isEmpty() && stack.is(state.thrownItem)
                && now - state.thrownTime < CATCH_NANOS && STANCES.containsKey(stack.getItem());
        if (state.catches) {
            state.flown = true;
            state.dips = true;
        }
        state.carryItem = stack.getItem();
        state.carryTime = state.catches ? now : 0L;
        state.steady = 0;
        state.near = 0;
        state.carried = false;
    }

    private static boolean wasCarried(InteractionHand hand) {
        long time = ARMS[hand.ordinal()].carryTime;
        return time != 0L && System.nanoTime() - time < CARRY_NANOS;
    }

    static boolean isCarrying(Player player, InteractionHand hand) {
        Arm state = ARMS[hand.ordinal()];
        return !state.carried && wasCarried(hand) && player.getItemInHand(hand).is(state.carryItem);
    }

    static void onFrame() {
        for (InteractionHand hand : InteractionHand.values()) {
            Arm state = ARMS[hand.ordinal()];
            if (state.carryTime == 0L || state.carried)
                continue;
            boolean drawn = PunchyAnimationCompat.frame() - DRAWN_FRAME[hand.ordinal()] <= 1;
            state.steady = drawn && !PunchyAnimationCompat.isChanging(hand) ? state.steady + 1 : 0;
            boolean late = System.nanoTime() - state.carryTime > LATE_NANOS;
            state.carried = state.steady >= STEADY_FRAMES || drawn && (late || state.near >= STEADY_FRAMES);
        }
    }

    private static void idle(Player player, float side, float partialTick, Matrix4f arm) {
        float time = player.tickCount + partialTick;
        float step = Mth.lerp(partialTick, player.walkDistO, player.walkDist) * (float) Math.PI;
        float walk = Mth.lerp(partialTick, player.oBob, player.bob);
        arm.translateLocal(0.004F * side * (float) Math.sin(time * 0.05F) + 0.15F * walk * (float) Math.sin(step),
                0.008F * (float) Math.sin(time * 0.09F) - 0.2F * walk * Math.abs((float) Math.cos(step)), 0.0F);
        if (player instanceof LocalPlayer local) {
            float turn = (float) Math.PI / 180.0F * 0.1F;
            arm.rotateLocalY((local.getViewYRot(partialTick) - Mth.lerp(partialTick, local.yBobO, local.yBob)) * turn);
            arm.rotateLocalX((local.getViewXRot(partialTick) - Mth.lerp(partialTick, local.xBobO, local.xBob)) * turn);
        }
    }

    private static void carry(Player player, ItemStack stack, float side, float partialTick, Arm state, Matrix4f live) {
        Stance stance = STANCES.get(stack.getItem());
        state.arm.set(mirror(new Matrix4f(stance.arm), side));
        state.item.set(mirror(new Matrix4f(stance.item), side));
        state.posesItem = true;
        Vector3f palm = new Vector3f(0.0F, -PALM, 0.0F);
        state.near = state.arm.transformPosition(new Vector3f(palm))
                .distance(live.transformPosition(new Vector3f(palm))) < NEAR ? state.near + 1 : 0;
        idle(player, side, partialTick, state.arm);
    }

    static void drawMissing(Player player, int light) {
        int frame = PunchyAnimationCompat.frame();
        for (InteractionHand hand : InteractionHand.values()) {
            Arm state = ARMS[hand.ordinal()];
            boolean throwing = state.isLettingGo(System.nanoTime());
            ItemStack stack = throwing ? state.chargeStack : player.getItemInHand(hand);
            if (!throwing && (!isCarrying(player, hand) || state.flown) || state.posedFrame != frame || DRAWN_FRAME[hand.ordinal()] == frame)
                continue;
            boolean leftArm = PunchyAnimationCompat.isLeftArm(player, hand);
            Matrix4f place = new Matrix4f(state.drawn).mul(state.item);
            if (!place.isFinite())
                continue;
            PoseStack pose = new PoseStack();
            place(pose, place);
            MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
            render(player, stack, contextOf(leftArm), leftArm, pose, buffers, light,
                    OverlayTexture.NO_OVERLAY);
            buffers.endBatch();
        }
    }

    static boolean isHolding(InteractionHand hand) {
        return ARMS[hand.ordinal()].hold.isPosed()
                && System.nanoTime() - ARMS[hand.ordinal()].time < DRAWN_NANOS;
    }

    @Nullable
    private static ChargePose.Settings settingsOf(Player player, InteractionHand hand) {
        Arm state = ARMS[hand.ordinal()];
        ItemStack stack = player.getItemInHand(hand);
        long now = System.nanoTime();
        if (state.settingsOf != stack || now - state.settingsTime > 50_000_000L) {
            state.settings = ChargeAnimations.settings(stack);
            state.settingsOf = stack;
            state.settingsTime = now;
        }
        return state.settings;
    }

    static boolean isMoving(InteractionHand hand) {
        return ARMS[hand.ordinal()].hold.isOn() && System.nanoTime() - ARMS[hand.ordinal()].time < DRAWN_NANOS;
    }

    static boolean isCharging(Player player, InteractionHand hand) {
        if (!ChargeAnimations.isCharging(player, hand))
            return false;
        ChargePose.Settings settings = settingsOf(player, hand);
        return settings != null && (settings.grip == null ? AssortedClientConfig.PUNCHY_CHARGE_ANIMATIONS
                : AssortedClientConfig.PUNCHY_BOW_ANIMATIONS).get();
    }

    static boolean isThrowing(Player player, InteractionHand hand) {
        Arm state = ARMS[hand.ordinal()];
        return isCharging(player, hand) || isPulling(player, hand) || state.isThrowing(System.nanoTime())
                && state.charge != null && state.charge.grip == null;
    }

    static boolean isDrawing(Player player, InteractionHand hand) {
        InteractionHand weapon = isCharging(player, hand) ? hand : GunAnimations.other(hand);
        if (!isCharging(player, weapon))
            return false;
        ChargePose.Settings settings = settingsOf(player, weapon);
        return settings != null && settings.grip != null;
    }

    private static boolean isPulling(Player player, InteractionHand hand) {
        InteractionHand weapon = GunAnimations.other(hand);
        ChargePose.Settings settings = settingsOf(player, weapon);
        if (settings == null)
            return false;
        if (settings.grip == null && settings.helpHand != null && ARMS[weapon.ordinal()].isThrowing(System.nanoTime()))
            return true;
        return isCharging(player, weapon) && (settings.grip != null || settings.helpHand != null);
    }

    static boolean lift(Player player, InteractionHand hand, boolean leftArm, Matrix4f out) {
        Arm state = ARMS[hand.ordinal()];
        long now = System.nanoTime();
        float seconds = (now - state.liftTime) / 1.0E9F;
        state.liftTime = now;
        boolean up = player.getItemInHand(hand).is(ModTags.REVERSE_DAGGERS);
        state.lift = seconds > 0.5F ? up ? 1.0F : 0.0F
                : GunPose.approach(state.lift, up ? 1.0F : 0.0F, LIFT_RATE, Math.min(seconds, 0.05F));
        float height = state.lift * AssortedClientConfig.PUNCHY_REVERSE_DAGGER_LIFT.get().floatValue();
        if (height <= 0.0F)
            return false;
        out.translateLocal((leftArm ? -1.0F : 1.0F) * DAGGER_LIFT.x * height, DAGGER_LIFT.y * height,
                DAGGER_LIFT.z * height);
        return true;
    }

    private static void updateThrow(Player player, InteractionHand hand, ItemStack stack, Arm state, boolean charging,
            long now) {
        boolean stays = player.getInventory().selected == state.slot
                && player.getItemInHand(GunAnimations.other(hand)).is(state.other);
        if (charging) {
            if (state.throwTime != 0L && state.thrown)
                reload(state, stack);
            state.throwTime = 0L;
            state.thrown = false;
            state.slot = player.getInventory().selected;
            state.other = player.getItemInHand(GunAnimations.other(hand)).getItem();
            state.throwCount = stack.getCount();
        } else if (state.charge != null && state.throwTime == 0L) {
            boolean stocked = player.getAbilities().instabuild;
            boolean flies = state.charge.grip == null && ChargeAnimations.isThrown(state.chargeStack, state.chargeTicks);
            boolean kicks = state.chargeTicks >= MIN_THROW_TICKS && !isLoose(state.charge);
            if ((flies || kicks) && state.charge.throwHand != null && stays && (stack.isEmpty() || stack.is(state.held))) {
                state.throwTime = now;
                state.thrown = flies && !stocked;
                if (state.thrown) {
                    state.thrownItem = state.chargeStack.getItem();
                    state.thrownTime = now;
                }
            } else {
                state.charge = null;
            }
        } else if (state.throwTime != 0L) {
            long gone = now - state.throwTime;
            if (state.thrown && gone >= RELEASE_NANOS && stack.is(state.thrownItem))
                state.flown = true;
            boolean taken = !state.thrown || !stack.is(state.thrownItem) || stack.getCount() < state.throwCount;
            if (stays && gone < THROW_NANOS + (taken ? 0L : CONFIRM_NANOS))
                return;
            if (state.thrown)
                reload(state, stack);
            state.throwTime = 0L;
            state.thrown = false;
            state.charge = null;
        }
    }

    private static boolean isLoose(ChargePose.Settings settings) {
        return settings.grip == null && !settings.pose.equals("SLINGSHOT");
    }

    private static void reload(Arm state, ItemStack stack) {
        state.flown = stack.is(state.thrownItem);
        state.dips = state.flown;
    }

    private static void charge(Player player, ItemStack stack, boolean leftArm, Arm state, float side, float released,
            float time) {
        ChargePose.Settings settings = state.charge;
        ChargePose.Frame frame = ChargePose.sample(settings, state.chargeTicks, released, time);
        if (settings.grip != null) {
            draw(player, stack, leftArm, side, settings, frame, state);
            return;
        }
        pose(state, gripPoint(player, stack.isEmpty() ? state.chargeStack : stack, leftArm, settings.along, settings.depth,
                settings.wing, settings.down, false), settings.slide, side, new Vector3f(frame.hand), new Vector3f(frame.arm), new Vector3f(frame.point),
                new Vector3f(settings.flat[0] * side, settings.flat[1], settings.flat[2]));
    }

    private static void draw(Player player, ItemStack stack, boolean leftArm, float side, ChargePose.Settings settings,
            ChargePose.Frame frame, Arm state) {
        Vector3f place = new Vector3f(frame.hand[0] * side, frame.hand[1], frame.hand[2]);
        Matrix4f model = display(player, stack, leftArm);
        Vector3f size = model.getScale(new Vector3f()).mul(settings.size);
        Vector3f way = way(frame, side);
        Vector3f limb = limb(settings, way, side);
        Vector3f arm = new Vector3f(frame.arm[0] * side, frame.arm[1], frame.arm[2]);
        Vector3f out = limb.cross(way, new Vector3f()).normalize().mul(-side);
        if (settings.pullOver) {
            point(state.arm, place, arm);
            aside(player, state.arm, place, out, size.z / 32.0F + TOUCH, side, true);
        } else {
            Vector3f hold = new Vector3f(limb).mul(-BOW_HOLD / 16.0F * size.x).add(place);
            point(state.arm, hold, arm);
            aside(player, state.arm, hold, out, -size.z / 32.0F - INSIDE, side, true);
        }
        Vector3f x = new Vector3f(limb).sub(way).normalize();
        Vector3f y = new Vector3f(limb).add(way).normalize();
        axes(state.item, x, y, place).scale(size)
                .translate(0.5F - settings.grip[0] / 16.0F, settings.grip[1] / 16.0F - 0.5F, 0.0F)
                .mul(model.invertAffine());
        new Matrix4f(state.arm).invertAffine().mul(state.item, state.item);
        state.posesItem = true;
    }

    private static Matrix4f display(Player player, ItemStack stack, boolean leftArm) {
        ItemDisplayContext context = contextOf(leftArm);
        PoseStack pose = new PoseStack();
        Minecraft.getInstance().getItemRenderer()
                .getModel(stack, player.level(), player, player.getId() + context.ordinal())
                .applyTransform(context, pose, leftArm);
        return new Matrix4f(pose.last().pose());
    }

    private static Vector3f way(ChargePose.Frame frame, float side) {
        return new Vector3f(frame.point[0] * side, frame.point[1], frame.point[2]).normalize();
    }

    private static Vector3f limb(ChargePose.Settings settings, Vector3f way, float side) {
        Vector3f limb = new Vector3f(settings.flat[0] * side, settings.flat[1], settings.flat[2]);
        return new Vector3f(way).mul(-way.dot(limb)).add(limb).normalize();
    }

    private static void aside(Player player, Matrix4f arm, Vector3f place, Vector3f way, float gap, float side,
            boolean flat) {
        if (flat)
            arm.rotateY(ChargePose.flat(arm.m00() * way.x + arm.m01() * way.y + arm.m02() * way.z,
                    arm.m20() * way.x + arm.m21() * way.y + arm.m22() * way.z));
        float[] axes = {arm.m00(), arm.m01(), arm.m02(), arm.m10(), arm.m11(), arm.m12(), arm.m20(), arm.m21(), arm.m22()};
        float[] shoulder = {arm.m30() - place.x, arm.m31() - place.y, arm.m32() - place.z};
        if (gap >= 0.0F && !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty())
            gap += 0.047F;
        float distance = ChargePose.clearance(axes, shoulder, new float[] {way.x, way.y, way.z}, side) + gap;
        arm.translateLocal(way.x * distance, way.y * distance, way.z * distance);
    }

    private static void pull(Player player, InteractionHand hand, float side, float partialTick, Arm state) {
        ItemStack weapon = player.getItemInHand(GunAnimations.other(hand));
        ChargePose.Settings settings = settingsOf(player, GunAnimations.other(hand));
        if (settings.grip == null) {
            help(player, GunAnimations.other(hand), settings, side, partialTick, state);
            return;
        }
        state.loose = 1.0F;
        ChargePose.Frame frame = ChargePose.sample(settings, player.getTicksUsingItem() + partialTick, -1.0F,
                player.tickCount + partialTick);
        float other = -side;
        Vector3f arm = new Vector3f(settings.pullArm[0] * other, settings.pullArm[1], settings.pullArm[2]);
        Vector3f way = way(frame, other);
        Vector3f size = display(player, weapon, other < 0.0F).getScale(new Vector3f()).mul(settings.size);
        Vector3f limb = limb(settings, way, other);
        Vector3f fingers = new Vector3f(way).mul(-frame.string / 16.0F * size.x)
                .add(new Vector3f(limb).mul(settings.pullPlace[0]))
                .add(frame.hand[0] * other, frame.hand[1] + settings.pullPlace[1], frame.hand[2]);
        point(state.arm, fingers, arm);
        if (settings.pullOver) {
            aside(player, state.arm, fingers, limb.cross(way).mul(other), size.z / 32.0F + TOUCH, side, true);
        } else {
            aside(player, state.arm, fingers, way.negate(), -STRING_INSIDE, side, false);
        }
        state.posesItem = false;
    }

    private static void help(Player player, InteractionHand weapon, ChargePose.Settings settings, float side,
            float partialTick, Arm state) {
        Arm first = ARMS[weapon.ordinal()];
        boolean charging = isCharging(player, weapon);
        ChargePose.Frame frame = ChargePose.sample(settings,
                charging ? player.getTicksUsingItem() + partialTick : first.chargeTicks,
                charging ? -1.0F : (System.nanoTime() - first.throwTime) / 5.0E7F, player.tickCount + partialTick);
        float other = -side;
        point(state.arm, new Vector3f((frame.hand[0] + settings.helpHand[0]) * other,
                frame.hand[1] + settings.helpHand[1], frame.hand[2] + settings.helpHand[2]),
                new Vector3f(settings.pullArm[0] * other, settings.pullArm[1], settings.pullArm[2]));
        state.loose = 0.25F;
        state.posesItem = false;
    }

    private static void guard(Player player, InteractionHand hand, boolean leftArm, float partialTick, float side,
            Arm state) {
        GuardPose guard = guardOf(player, hand, partialTick);
        ItemStack stack = player.getItemInHand(hand);
        pose(state, gripPoint(player, stack, leftArm, along(stack), WeaponGrip.DEPTH, false, false, true), 0.0F, side, new Vector3f(guard.palm), new Vector3f(guard.arm), new Vector3f(guard.blade),
                new Vector3f(guard.flat[0], guard.flat[1] * side, guard.flat[2] * side));
    }

    private static GuardPose guardOf(Player player, InteractionHand hand, float partialTick) {
        long start = GUARD_START[hand.ordinal()];
        return GuardPose.sample(gripOf(player.getItemInHand(hand)) == Grip.WORN,
                start == 0L ? 1.0F : (System.nanoTime() - start) / 1.0E9F,
                Mth.lerp(partialTick, player.walkDistO, player.walkDist) * (float) Math.PI,
                player.tickCount + partialTick);
    }

    private static void thrust(Player player, ItemStack stack, boolean leftArm, AssaultAnimations.Moment moment,
            float side, Arm state) {
        float reach = (16.0F - moment.frame().mainX) / 102.0F;
        float tremble = moment.frame().mainZ * 0.003F;
        Vector3f palm = between(THRUST_PALM, reach).add(tremble, 0.0F, 0.0F);
        pose(state, gripPoint(player, stack, leftArm, along(stack), WeaponGrip.DEPTH, false, false, true), 0.0F, side, palm, between(THRUST_ARM, reach), between(THRUST_BLADE, reach),
                new Vector3f(1.0F, 0.0F, 0.0F));
    }

    private static Vector3f between(Vector3f[] ends, float part) {
        return new Vector3f(ends[0]).lerp(ends[1], part);
    }

    private static float along(ItemStack stack) {
        Grip grip = gripOf(stack);
        return grip == Grip.SPEAR ? WeaponGrip.SHAFT : grip == Grip.CENTER ? 0.5F : 0.0F;
    }

    private static Held gripPoint(Player player, ItemStack stack, boolean leftArm, float along, float depth, boolean wing,
            boolean down, boolean handle) {
        Held usual = new Held(new Vector3f(0.0F, GRIP_Y, GRIP_Z), new Matrix4f());
        if (stack.isEmpty())
            return usual;
        ItemDisplayContext context = contextOf(leftArm);
        BakedModel model = Minecraft.getInstance().getItemRenderer().getModel(stack, player.level(), player,
                player.getId() + context.ordinal());
        GripKey key = new GripKey(model, leftArm, along, depth, wing, down, handle);
        Held held = GRIPS.get(key);
        if (held == null) {
            PoseStack pose = new PoseStack();
            BakedModel shown = model.applyTransform(context, pose, leftArm);
            Matrix4f display = pose.last().pose();
            Matrix4f turn = isSprite(shown) ? straight(display, down) : new Matrix4f();
            float[] corners = shown.isCustomRenderer() ? new float[0]
                    : corners(shown, new Matrix4f(turn).mul(display));
            float[] found = WeaponGrip.find(corners, along, handle ? WeaponGrip.middle(corners) : depth, wing);
            held = found == null ? usual : new Held(new Vector3f(found), turn);
            if (GRIPS.size() >= MAX_GRIPS)
                GRIPS.clear();
            GRIPS.put(key, held);
        }
        return held;
    }

    private static boolean isSprite(BakedModel model) {
        if (model.isCustomRenderer())
            return false;
        for (BakedQuad quad : model.getQuads(null, null, RandomSource.create(42L))) {
            if (isWhole(quad))
                return true;
        }
        return false;
    }

    private static boolean isWhole(BakedQuad quad) {
        return quad.getDirection().getAxis() == Direction.Axis.Z && span(quad, 0) > 0.99F && span(quad, 1) > 0.99F;
    }

    private static float span(BakedQuad quad, int axis) {
        int[] data = quad.getVertices();
        int stride = data.length / 4;
        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            float value = Float.intBitsToFloat(data[i * stride + axis]);
            min = Math.min(min, value);
            max = Math.max(max, value);
        }
        return max - min;
    }

    private static Matrix4f straight(Matrix4f display, boolean down) {
        float half = (float) Math.sqrt(0.5D) * (down ? -1.0F : 1.0F);
        Matrix4f turn = new Matrix4f(0.0F, half, half, 0.0F, 0.0F, half, -half, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
                0.0F, 1.0F);
        return turn.rotate(display.getUnnormalizedRotation(new Quaternionf()).conjugate());
    }

    private static float[] corners(BakedModel model, Matrix4f display) {
        RandomSource random = RandomSource.create(42L);
        List<BakedQuad> quads = new ArrayList<>(model.getQuads(null, null, random));
        for (Direction direction : Direction.values())
            quads.addAll(model.getQuads(null, direction, random));
        float[] corners = new float[quads.size() * 12];
        int size = 0;
        for (BakedQuad quad : quads) {
            int[] data = quad.getVertices();
            int stride = data.length / 4;
            if (isWhole(quad))
                continue;
            for (int i = 0; i < 4; i++) {
                Vector3f corner = display.transformPosition(new Vector3f(
                        Float.intBitsToFloat(data[i * stride]) - 0.5F, Float.intBitsToFloat(data[i * stride + 1]) - 0.5F,
                        Float.intBitsToFloat(data[i * stride + 2]) - 0.5F));
                corners[size++] = corner.x;
                corners[size++] = corner.y;
                corners[size++] = corner.z;
            }
        }
        return Arrays.copyOf(corners, size);
    }

    private static ItemDisplayContext contextOf(boolean leftArm) {
        return leftArm ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
    }

    private static void pose(Arm state, Held grip, float slide, float side, Vector3f palm, Vector3f arm, Vector3f blade, Vector3f flat) {
        Vector3f hold = new Vector3f(palm.x * side, palm.y, palm.z);
        point(state.arm, hold, new Vector3f(arm.x * side, arm.y, arm.z));
        Vector3f y = new Vector3f(blade.x * side, blade.y, blade.z).normalize();
        Vector3f x = new Vector3f(y).mul(-y.dot(flat)).add(flat).normalize();
        Vector3f fist = state.arm.transformPosition(new Vector3f(side / 16.0F, -FIST, 0.0F));
        axes(state.item, x, y, fist).translate(0.0F, slide, 0.0F)
                .translate(grip.point.negate(new Vector3f())).mul(grip.turn);
        new Matrix4f(state.arm).invertAffine().mul(state.item, state.item);
        state.posesItem = true;
    }

    private static void point(Matrix4f out, Vector3f palm, Vector3f way) {
        Vector3f y = new Vector3f(way).normalize().negate();
        Vector3f shoulder = new Vector3f(y).mul(PALM).add(palm);
        axes(out, y.cross(new Vector3f(0.0F, -1.0F, 0.0F), new Vector3f()).normalize(), y, shoulder);
    }

    private static Matrix4f axes(Matrix4f out, Vector3f x, Vector3f y, Vector3f origin) {
        Vector3f z = x.cross(y, new Vector3f()).normalize();
        return out.set(x.x, x.y, x.z, 0.0F, y.x, y.y, y.z, 0.0F, z.x, z.y, z.z, 0.0F, origin.x, origin.y, origin.z, 1.0F);
    }

    static boolean isSupporting(Player player, InteractionHand freeHand) {
        return isHelping(player, freeHand) && !PunchyAnimationCompat.isLeaving(GunAnimations.other(freeHand))
                && !isLeaving(player, freeHand);
    }

    private static boolean isLeaving(Player player, InteractionHand hand) {
        return PunchyAnimationCompat.isLeaving(hand) || player.getItemInHand(hand).isEmpty()
                && PunchyAnimationCompat.frame() - DRAWN_FRAME[hand.ordinal()] <= 2;
    }

    private static boolean isHelping(Player player, InteractionHand freeHand) {
        return AssortedClientConfig.PUNCHY_SUPPORT_HAND.get() && player.getItemInHand(freeHand).isEmpty()
                && isLongGun(player.getItemInHand(GunAnimations.other(freeHand)));
    }

    private static boolean isLongGun(ItemStack gun) {
        if (!ModGuns.isGun(gun))
            return false;
        GunAnimation.Settings settings = GunAnimations.settings(gun);
        return settings.twoHanded && settings.modelAngle == 0.0F;
    }

    private static boolean support(Player player, InteractionHand freeHand, boolean leftArm, float partialTick, Arm state) {
        InteractionHand hand = GunAnimations.other(freeHand);
        if (PunchyAnimationCompat.frame() - GUN_FRAME[hand.ordinal()] > 2 && (!state.returns
                || !player.getItemInHand(hand).is(GUN_ITEM[hand.ordinal()]) || PunchyAnimationCompat.isChanging(hand)))
            return false;
        GunAnimation.Settings settings = GunAnimations.contextSettings(player, hand, player.getItemInHand(hand));
        GunAnimation.Frame frame = GunAnimations.sample(player, hand, settings, partialTick);
        Vector3f palm = GUN[hand.ordinal()].transformPosition(new Vector3f(0.0F,
                FORE_END - PUMP_LENGTH * frame.slide, -FORE_END_BELOW));
        point(state.arm, palm, new Vector3f(leftArm ? 0.45F : -0.45F, 0.38F, -0.81F));
        state.posesItem = false;
        return true;
    }
}
