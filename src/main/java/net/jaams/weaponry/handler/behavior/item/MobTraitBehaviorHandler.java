package net.jaams.weaponry.handler.behavior.item;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.jaams.weaponry.compat.epicfight.EpicFightMobs;
import net.jaams.weaponry.compat.guardvillagers.GuardVillagersCompat;
import net.jaams.weaponry.configuration.common.MobBehaviorConfig;
import net.jaams.weaponry.configuration.common.TraitsConfig;
import net.jaams.weaponry.handler.trait.GuardStanceHandler;
import net.jaams.weaponry.handler.trait.ParryGuardHandler;
import net.jaams.weaponry.util.ModGuns;
import net.jaams.weaponry.util.ModTraits;
import net.jaams.weaponry.util.ModUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MobTraitBehaviorHandler {
    public interface SlashAssault {
        void jaams$slash(LivingEntity user, InteractionHand hand);
        float jaams$slashReach();
    }

    public interface PiercingAssault {
        void jaams$pierce(LivingEntity user, InteractionHand hand);
        float jaams$pierceReach();
    }

    public enum Mode {
        NONE, CHARGE, DASH, GUARD, WHIRL
    }

    private static class State {
        Mode mode = Mode.NONE;
        InteractionHand hand = InteractionHand.MAIN_HAND;
        boolean slash;
        long until;
        long nextAssault, nextGuard, nextWhirl;
        boolean raised;
        boolean acting;
    }

    private static final String SLASH_CHARGE = "SlashAssaultCharging";
    private static final String PIERCE_CHARGE = "PiercingAssaultCharging";
    private static final int DASH_TICKS = 9;
    private static final double DASH_LENGTH = 5.0D;
    private static final double GUARD_DISTANCE = 4.0D;
    private static final double RANGED_THREAT_DISTANCE = 20.0D;
    private static final int THINK_TICKS = 3;

    private static final Map<UUID, State> STATES = new HashMap<>();

    public static boolean tryExecute(Mob mob, long tick) {
        State state = STATES.get(mob.getUUID());
        if (state != null && state.mode != Mode.NONE) {
            tickMode(mob, state, tick);
            return true;
        }
        if (EpicFightMobs.isActing(mob)) {
            if (state != null)
                state.acting = true;
            return false;
        }
        boolean freed = state != null && state.acting;
        if (freed)
            state.acting = false;
        if (!freed && (tick + mob.getId()) % THINK_TICKS != 0 || !hasTrait(mob))
            return false;
        if (state == null) {
            state = new State();
            STATES.put(mob.getUUID(), state);
            clearCharges(mob);
        }
        LivingEntity target = mob.getTarget();
        if (!isValid(mob, target) || mob.isUsingItem() || mob.isPassenger() || mob.isNoAi()
                || ModUtils.hasRestrictedEffect(mob) || ModGuns.isGun(mob.getMainHandItem())
                || !mob.getSensing().hasLineOfSight(target))
            return false;
        double distance = mob.distanceTo(target) - target.getBbWidth() * 0.5D;
        return tryWhirl(mob, state, distance, tick) || tryGuard(mob, target, state, distance, tick)
                || tryAssault(mob, target, state, distance, tick);
    }

    public static Mode getMode(Mob mob) {
        State state = STATES.get(mob.getUUID());
        return state == null ? Mode.NONE : state.mode;
    }

    public static boolean isHoldingBack(Mob mob) {
        Mode mode = getMode(mob);
        return mode == Mode.GUARD || mode == Mode.CHARGE;
    }

    private static boolean tryWhirl(Mob mob, State state, double distance, long tick) {
        if (!MobBehaviorConfig.TRAIT_MOBS_WHIRL.get() || !TraitsConfig.WHIRLING_STRIKE.get()
                || tick < state.nextWhirl)
            return false;
        InteractionHand hand = findHand(mob, ModTraits::isWhirlingStrikeItem);
        if (hand == null || distance > TraitsConfig.WHIRLING_STRIKE_BASE_ATTACK_RANGE.get() + 0.5D)
            return false;
        mob.startUsingItem(hand);
        return begin(mob, state, Mode.WHIRL, hand, tick + between(mob, MobBehaviorConfig.TRAIT_MOBS_WHIRL_MIN_TICKS.get(),
                MobBehaviorConfig.TRAIT_MOBS_WHIRL_MAX_TICKS.get()));
    }

    private static boolean tryGuard(Mob mob, LivingEntity target, State state, double distance, long tick) {
        if (!MobBehaviorConfig.TRAIT_MOBS_GUARD.get() || tick < state.nextGuard
                || GuardVillagersCompat.isSpawnEquipmentHandled(mob.getType()))
            return false;
        InteractionHand hand = findHand(mob, stack -> ModTraits.isGuardStanceItem(stack)
                || ModTraits.isParryGuardItem(stack));
        if (hand == null || !isThreatened(mob, target, distance))
            return false;
        boolean parry = !ModTraits.isGuardStanceItem(mob.getItemInHand(hand));
        int ticks = parry ? MobBehaviorConfig.TRAIT_MOBS_PARRY_TICKS.get()
                : between(mob, MobBehaviorConfig.TRAIT_MOBS_GUARD_MIN_TICKS.get(),
                        MobBehaviorConfig.TRAIT_MOBS_GUARD_MAX_TICKS.get());
        mob.startUsingItem(hand);
        return begin(mob, state, Mode.GUARD, hand, tick + ticks);
    }

    private static boolean tryAssault(Mob mob, LivingEntity target, State state, double distance, long tick) {
        if (!MobBehaviorConfig.TRAIT_MOBS_ASSAULT.get() || tick < state.nextAssault || !mob.onGround()
                || mob.isInWater())
            return false;
        InteractionHand hand = findHand(mob, stack -> ModTraits.isSlashAssaultItem(stack)
                || ModTraits.isPiercingAssaultItem(stack));
        if (hand == null)
            return false;
        ItemStack stack = mob.getItemInHand(hand);
        boolean slash = ModTraits.isSlashAssaultItem(stack);
        double near = slash ? 2.5D : 0.0D;
        double far = slash ? DASH_LENGTH + slashReach(stack) * 0.5D : pierceReach(stack);
        if (distance < near || distance > far || Math.abs(target.getY() - mob.getY()) > 1.6D
                || !isSafeDash(mob, target, slash ? DASH_LENGTH : 3.0D))
            return false;
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean(slash ? SLASH_CHARGE : PIERCE_CHARGE, true);
        state.slash = slash;
        mob.startUsingItem(hand);
        return begin(mob, state, Mode.CHARGE, hand, tick + MobBehaviorConfig.TRAIT_MOBS_ASSAULT_CHARGE_TICKS.get());
    }

    private static boolean isThreatened(Mob mob, LivingEntity target, double distance) {
        if (!isLookingAt(target, mob))
            return false;
        if (distance <= GUARD_DISTANCE)
            return target.swinging || mob.hurtTime > 0 || mob.getRandom().nextFloat() < 0.12F;
        if (distance > RANGED_THREAT_DISTANCE)
            return false;
        ItemStack used = target.getUseItem();
        return used.getItem() instanceof ProjectileWeaponItem || used.getItem() instanceof TridentItem
                || ModGuns.isGun(target.getMainHandItem()) && mob.getRandom().nextFloat() < 0.15F;
    }

    private static boolean isLookingAt(LivingEntity viewer, LivingEntity other) {
        Vec3 way = other.getEyePosition().subtract(viewer.getEyePosition());
        return way.lengthSqr() < 1.0E-4D || viewer.getViewVector(1.0F).dot(way.normalize()) > 0.75D;
    }

    private static boolean isSafeDash(Mob mob, LivingEntity target, double length) {
        Vec3 way = new Vec3(target.getX() - mob.getX(), 0.0D, target.getZ() - mob.getZ());
        if (way.lengthSqr() < 1.0E-4D)
            return true;
        way = way.normalize();
        for (double step = 1.0D; step <= length; step++) {
            BlockPos pos = BlockPos.containing(mob.getX() + way.x * step, mob.getY() + 0.1D, mob.getZ() + way.z * step);
            boolean ground = false;
            for (int down = 0; down <= 3 && !ground; down++) {
                BlockPos below = pos.below(down);
                if (!mob.level().getFluidState(below).isEmpty())
                    return false;
                ground = !mob.level().getBlockState(below).getCollisionShape(mob.level(), below).isEmpty();
            }
            if (!ground)
                return false;
        }
        return true;
    }

    private static boolean begin(Mob mob, State state, Mode mode, InteractionHand hand, long until) {
        state.mode = mode;
        state.hand = hand;
        state.until = until;
        raise(mob, state);
        return true;
    }

    private static void raise(Mob mob, State state) {
        if (!mob.isAggressive()) {
            mob.setAggressive(true);
            state.raised = true;
        }
    }

    private static void tickMode(Mob mob, State state, long tick) {
        LivingEntity target = mob.getTarget();
        boolean cancel = !isValid(mob, target) || ModUtils.hasRestrictedEffect(mob);
        if (!cancel)
            raise(mob, state);
        if (!cancel && state.mode != Mode.DASH)
            face(mob, target);
        switch (state.mode) {
            case CHARGE -> {
                if (cancel || !mob.isUsingItem()) {
                    clearCharges(mob);
                    end(mob, state);
                } else if (tick >= state.until) {
                    assault(mob, state, tick);
                }
            }
            case DASH -> {
                if (tick >= state.until)
                    end(mob, state);
            }
            case GUARD -> {
                if (!mob.isUsingItem()) {
                    if (mob.getPersistentData().getBoolean(ParryGuardHandler.PARRY_SUCCESS_KEY))
                        ParryGuardHandler.onParryGuardStopped(mob, mob.getItemInHand(state.hand));
                    addGuardCooldown(mob, cooldown(mob, MobBehaviorConfig.TRAIT_MOBS_GUARD_COOLDOWN_TICKS.get()));
                    end(mob, state);
                } else if (cancel || tick >= state.until) {
                    releaseGuard(mob, state, cancel);
                }
            }
            case WHIRL -> {
                if (cancel || tick >= state.until || !mob.isUsingItem()) {
                    state.nextWhirl = tick + cooldown(mob, MobBehaviorConfig.TRAIT_MOBS_WHIRL_COOLDOWN_TICKS.get());
                    end(mob, state);
                }
            }
            default -> {
            }
        }
    }

    private static void assault(Mob mob, State state, long tick) {
        clearCharges(mob);
        mob.stopUsingItem();
        state.mode = Mode.DASH;
        state.until = tick + DASH_TICKS;
        state.nextAssault = tick + cooldown(mob, MobBehaviorConfig.TRAIT_MOBS_ASSAULT_COOLDOWN_TICKS.get());
        mob.getNavigation().stop();
        ItemStack stack = mob.getItemInHand(state.hand);
        if (state.slash) {
            ((SlashAssault) (Object) stack).jaams$slash(mob, state.hand);
        } else {
            ((PiercingAssault) (Object) stack).jaams$pierce(mob, state.hand);
        }
    }

    private static void releaseGuard(Mob mob, State state, boolean cancel) {
        ItemStack stack = mob.getUseItem();
        addGuardCooldown(mob, cooldown(mob, MobBehaviorConfig.TRAIT_MOBS_GUARD_COOLDOWN_TICKS.get()));
        state.mode = Mode.NONE;
        if (!cancel) {
            if (ModTraits.isGuardStanceItem(stack)) {
                GuardStanceHandler.onGuardStanceStopped(mob, stack);
                mob.swing(state.hand);
            } else {
                ParryGuardHandler.onParryGuardStopped(mob, stack);
            }
        }
        end(mob, state);
    }

    private static void end(Mob mob, State state) {
        state.mode = Mode.NONE;
        if (mob.isUsingItem())
            mob.stopUsingItem();
        if (state.raised) {
            state.raised = false;
            if (mob.getTarget() == null)
                mob.setAggressive(false);
        }
    }

    static void face(Mob mob, LivingEntity target) {
        mob.getLookControl().setLookAt(target, 60.0F, 60.0F);
        mob.lookAt(target, 25.0F, 60.0F);
        mob.yBodyRot = mob.getYRot();
    }

    public static void addGuardCooldown(LivingEntity entity, int ticks) {
        GuardVillagersCompat.setGuardShieldCooldown(entity, ticks);
        State state = STATES.get(entity.getUUID());
        if (state != null)
            state.nextGuard = Math.max(state.nextGuard, entity.level().getGameTime() + ticks);
    }

    public static void breakGuard(LivingEntity defender, ItemStack stack) {
        if (GuardVillagersCompat.isSpawnEquipmentHandled(defender.getType())) {
            GuardVillagersCompat.disableGuardShield(defender, stack);
            return;
        }
        InteractionHand hand = defender.getUsedItemHand();
        stack.hurtAndBreak(3, defender, broken -> broken.broadcastBreakEvent(hand));
        defender.stopUsingItem();
        addGuardCooldown(defender, 100);
        Level level = defender.level();
        level.playSound(null, defender.getX(), defender.getY(), defender.getZ(), SoundEvents.SHIELD_BREAK,
                defender.getSoundSource(), 1.0F, 1.0F);
    }

    public static void removeState(Mob mob) {
        State state = STATES.remove(mob.getUUID());
        if (state != null && state.mode == Mode.CHARGE)
            clearCharges(mob);
    }

    private static void clearCharges(Mob mob) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = mob.getItemInHand(hand);
            CompoundTag tag = stack.getTag();
            if (tag == null || !tag.contains(SLASH_CHARGE) && !tag.contains(PIERCE_CHARGE))
                continue;
            tag.remove(SLASH_CHARGE);
            tag.remove(PIERCE_CHARGE);
            if (tag.isEmpty())
                stack.setTag(null);
        }
    }

    private static boolean isValid(Mob mob, LivingEntity target) {
        return target != null && target != mob && target.isAlive() && target.level() == mob.level();
    }

    private static boolean hasTrait(Mob mob) {
        return findHand(mob, stack -> ModTraits.isSlashAssaultItem(stack) || ModTraits.isPiercingAssaultItem(stack)
                || ModTraits.isGuardStanceItem(stack) || ModTraits.isParryGuardItem(stack)
                || ModTraits.isWhirlingStrikeItem(stack)) != null;
    }

    private static InteractionHand findHand(Mob mob, Predicate<ItemStack> test) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = mob.getItemInHand(hand);
            if (!stack.isEmpty() && test.test(stack))
                return hand;
        }
        return null;
    }

    private static double slashReach(ItemStack stack) {
        return ((SlashAssault) (Object) stack).jaams$slashReach();
    }

    private static double pierceReach(ItemStack stack) {
        return ((PiercingAssault) (Object) stack).jaams$pierceReach();
    }

    private static int between(Mob mob, int min, int max) {
        return min + mob.getRandom().nextInt(Math.max(1, max - min + 1));
    }

    private static int cooldown(Mob mob, int ticks) {
        Difficulty difficulty = mob.level().getDifficulty();
        double scale = difficulty == Difficulty.HARD ? 0.75D : difficulty == Difficulty.NORMAL ? 1.0D : 1.5D;
        return (int) (ticks * scale * (0.8D + mob.getRandom().nextDouble() * 0.4D));
    }
}
