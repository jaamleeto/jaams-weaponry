package net.jaams.weaponry.client.animation;

import java.util.Map;
import java.util.WeakHashMap;

import net.jaams.weaponry.client.animation.AssaultAnimations.Moment;
import net.jaams.weaponry.configuration.client.AssortedClientConfig;
import net.jaams.weaponry.util.ModTraits;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class StanceAnimations {
    private static final class Stance {
        Item item;
        float blend;
        float turn;
        boolean both;
        long nanos;

        float step() {
            long now = System.nanoTime();
            float elapsed = (now - this.nanos) / 1.0E9F;
            this.nanos = now;
            if (elapsed > 0.5F)
                this.blend = 0.0F;
            return Math.min(elapsed, 0.05F);
        }
    }

    private static final float GUARD_RATE = 14.0F;
    private static final Map<LivingEntity, Stance[]> WHIRLS = new WeakHashMap<>();
    private static final Map<LivingEntity, Stance[]> GUARDS = new WeakHashMap<>();

    private StanceAnimations() {
    }

    public static Moment whirl(LivingEntity entity, InteractionHand hand) {
        if (!AssortedClientConfig.WHIRLING_STRIKE_ARM_ANIMATION.get())
            return null;
        ItemStack stack = entity.getItemInHand(hand);
        boolean active = isWhirling(entity, hand);
        Stance stance = stance(WHIRLS, entity, hand, stack, active);
        if (stance == null)
            return null;
        if (active)
            stance.both = isWhirling(entity, GunAnimations.other(hand));
        float seconds = stance.step();
        stance.blend = WhirlAnimation.blend(stance.blend, active, seconds);
        stance.turn = (stance.turn + WhirlAnimation.SPEED * seconds) % 1.0F;
        if (stance.blend <= 0.0F) {
            stance.turn = 0.0F;
            return null;
        }
        float turn = stance.turn;
        if (stance.both && hand == InteractionHand.OFF_HAND)
            turn += WhirlAnimation.OTHER_HAND;
        return new Moment(WhirlAnimation.sample(turn), stance.blend);
    }

    public static boolean isWhirling(LivingEntity entity, InteractionHand hand) {
        ItemStack stack = entity.getItemInHand(hand);
        if (!entity.isUsingItem() || !ModTraits.isWhirlingStrikeItem(stack)
                || !ModTraits.isWhirlingStrikeItem(entity.getUseItem()))
            return false;
        return !(entity instanceof Player player && player.getCooldowns().isOnCooldown(stack.getItem()));
    }

    public static Moment guard(LivingEntity entity, InteractionHand hand, boolean busy) {
        if (entity instanceof Player)
            return null;
        ItemStack stack = entity.getItemInHand(hand);
        boolean active = !busy && entity.isUsingItem() && entity.getUsedItemHand() == hand
                && (ModTraits.isGuardStanceItem(stack) || ModTraits.isParryGuardItem(stack))
                && !AssaultAnimations.isActive(entity, hand);
        Stance stance = stance(GUARDS, entity, hand, stack, active);
        if (stance == null)
            return null;
        stance.blend = GunPose.approach(stance.blend, active ? 1.0F : 0.0F, GUARD_RATE, stance.step());
        if (stance.blend <= 0.0F)
            return null;
        GunAnimation.Frame frame = new GunAnimation.Frame();
        frame.mainX = -54.0F;
        frame.mainY = -30.0F;
        return new Moment(frame, stance.blend);
    }

    private static Stance stance(Map<LivingEntity, Stance[]> stances, LivingEntity entity, InteractionHand hand,
            ItemStack stack, boolean active) {
        Stance[] both = stances.get(entity);
        if (both == null) {
            if (!active)
                return null;
            both = new Stance[] {new Stance(), new Stance()};
            stances.put(entity, both);
        }
        Stance stance = both[hand.ordinal()];
        if (active) {
            stance.item = stack.getItem();
        } else if (stance.item == null || !stack.is(stance.item)) {
            stance.item = null;
            stance.blend = 0.0F;
            return null;
        }
        return stance;
    }
}
