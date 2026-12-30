package net.jaams.weaponry.client.animation;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.jaams.weaponry.configuration.client.AssortedClientConfig;
import net.jaams.weaponry.data.GunItemData;
import net.jaams.weaponry.data.TraitModifierData;
import net.jaams.weaponry.handler.client.CameraKickHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class AssaultAnimations {
    public record Moment(GunAnimation.Frame frame, float weight) {
        public float freeWeight() {
            return this.frame.offX != 0.0F || this.frame.offY != 0.0F || this.frame.offZ != 0.0F ? this.weight : 0.0F;
        }
    }

    private static final class HandState {
        Item item;
        boolean slash;
        int startTick;
        boolean attacking;
        float charge;
        long chargeNanos;
    }

    private static final float CHARGE_RATE = 12.0F;
    private static final float BLOW = 0.12F;

    private static final Map<LivingEntity, HandState[]> STATES = new WeakHashMap<>();
    private static final AnimationTagCache<TraitModifierData.AssaultAnimationEntry> PARSED = new AnimationTagCache<>(
            TraitModifierData.AssaultAnimationEntry.class, "charge_pose");

    private AssaultAnimations() {
    }

    public static void start(LivingEntity entity, InteractionHand hand, boolean slash) {
        ItemStack stack = entity.getItemInHand(hand);
        if (stack.isEmpty() || !isEnabled(slash))
            return;
        AssaultAnimation.Settings settings = settings(stack, slash);
        HandState state = state(entity, hand);
        state.item = stack.getItem();
        state.slash = slash;
        state.startTick = entity.tickCount;
        state.attacking = true;
        CameraKickHandler.shake(entity, settings.cameraKick, settings.cameraRoll, settings.fovKick,
                settings.length() * BLOW / 20.0F);
    }

    public static boolean isActive(LivingEntity entity, InteractionHand hand) {
        return attackTicks(entity, hand, 0.0F) >= 0.0F || chargedTrait(entity, hand) != null;
    }

    public static boolean isThrust(LivingEntity entity, InteractionHand hand) {
        HandState[] states = STATES.get(entity);
        return states != null && states[hand.ordinal()].item != null && !states[hand.ordinal()].slash;
    }

    public static boolean isAttacking(LivingEntity entity, InteractionHand hand) {
        return attackTicks(entity, hand, 0.0F) >= 0.0F;
    }

    public static Moment moment(LivingEntity player, InteractionHand hand, float partialTick) {
        HandState[] states = STATES.get(player);
        Boolean charged = chargedTrait(player, hand);
        if (states == null && charged == null)
            return null;
        HandState state = state(player, hand);
        long now = System.nanoTime();
        float elapsed = Math.min(0.05F, (now - state.chargeNanos) / 1.0E9F);
        state.chargeNanos = now;
        state.charge = GunPose.approach(state.charge, charged != null ? 1.0F : 0.0F, CHARGE_RATE, elapsed);
        if (charged != null) {
            state.slash = charged;
            state.item = player.getItemInHand(hand).getItem();
        } else if (state.item == null || !player.getItemInHand(hand).is(state.item)) {
            state.charge = 0.0F;
            state.item = null;
            return null;
        }

        float ticks = attackTicks(player, hand, partialTick);
        if (ticks < 0.0F && state.charge <= 0.0F)
            return null;
        AssaultAnimation.Settings settings = settings(player.getItemInHand(hand), state.slash);
        float length = settings.length();
        GunAnimation.Frame frame = AssaultAnimation.sample(settings, Math.max(0.0F, ticks), length);
        if (charged != null && ticks < 0.0F) {
            float held = Math.min(1.0F, player.getTicksUsingItem() / 20.0F);
            float tremble = (float) Math.sin((player.tickCount + partialTick) * 2.3F) * held;
            frame.mainZ += 0.9F * tremble;
            frame.viewRoll += 0.7F * tremble;
            frame.viewZ += 0.03F * held;
        }
        return new Moment(frame, Math.max(state.charge, AssaultAnimation.weight(ticks, length)));
    }

    public static boolean replacesUseAnimation(ItemStack stack, boolean slash) {
        return isEnabled(slash) && settings(stack, slash).chargePose;
    }

    private static HandState state(LivingEntity entity, InteractionHand hand) {
        return STATES.computeIfAbsent(entity, e -> new HandState[] {new HandState(), new HandState()})[hand.ordinal()];
    }

    private static float attackTicks(LivingEntity entity, InteractionHand hand, float partialTick) {
        HandState[] states = STATES.get(entity);
        HandState state = states == null ? null : states[hand.ordinal()];
        if (state == null || !state.attacking)
            return -1.0F;
        ItemStack stack = entity.getItemInHand(hand);
        float ticks = entity.tickCount - state.startTick + partialTick;
        if (ticks < 0.0F || !stack.is(state.item) || ticks >= settings(stack, state.slash).length()) {
            state.attacking = false;
            return -1.0F;
        }
        return ticks;
    }

    private static Boolean chargedTrait(LivingEntity entity, InteractionHand hand) {
        if (!entity.isUsingItem() || entity.getUsedItemHand() != hand)
            return null;
        ItemStack stack = entity.getUseItem();
        CompoundTag tag = stack.getTag();
        if (tag == null)
            return null;
        if (tag.getBoolean("SlashAssaultCharging") && replacesUseAnimation(stack, true))
            return Boolean.TRUE;
        if (tag.getBoolean("PiercingAssaultCharging") && replacesUseAnimation(stack, false))
            return Boolean.FALSE;
        return null;
    }

    private static boolean isEnabled(boolean slash) {
        return slash ? AssortedClientConfig.SLASH_ASSAULT_ANIMATION.get()
                : AssortedClientConfig.PIERCING_ASSAULT_ANIMATION.get();
    }

    public static AssaultAnimation.Settings settings(ItemStack stack, boolean slash) {
        AssaultAnimation.Settings s = new AssaultAnimation.Settings(slash);
        if (!slash) {
            s.cameraKick = 1.8F;
            s.cameraRoll = 0.6F;
            s.fovKick = 0.05F;
        }
        apply(s, slash ? TraitModifierData.getSlashAssault(stack).map(data -> data.animation).orElse(null)
                : TraitModifierData.getPiercingAssault(stack).map(data -> data.animation).orElse(null));
        String key = slash ? "SlashAssaultAnimation" : "PiercingAssaultAnimation";
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(key, Tag.TAG_COMPOUND))
            apply(s, PARSED.get(tag.getCompound(key)));
        float power = AssortedClientConfig.ASSAULT_ANIMATION_POWER.get().floatValue();
        s.power *= power;
        s.viewPower *= power;
        return s;
    }

    private static void apply(AssaultAnimation.Settings s, TraitModifierData.AssaultAnimationEntry data) {
        if (data == null)
            return;
        s.duration = GunAnimations.or(data.duration, s.duration);
        s.power = GunAnimations.or(data.power, s.power);
        s.viewPower = GunAnimations.or(data.view_power, s.viewPower);
        s.cameraKick = GunAnimations.or(data.camera_kick, s.cameraKick);
        s.cameraRoll = GunAnimations.or(data.camera_roll, s.cameraRoll);
        s.fovKick = GunAnimations.or(data.fov_kick, s.fovKick);
        if (data.charge_pose != null)
            s.chargePose = data.charge_pose;
        List<GunItemData.KeyframeEntry> keyframes = data.keyframes;
        if (keyframes != null)
            s.keys = GunAnimations.keys(keyframes);
    }
}
