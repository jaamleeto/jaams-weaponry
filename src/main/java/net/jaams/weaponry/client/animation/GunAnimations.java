package net.jaams.weaponry.client.animation;

import net.minecraft.world.entity.Mob;
import net.jaams.weaponry.configuration.common.MobBehaviorConfig;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

import net.jaams.weaponry.configuration.client.GunSystemClientConfig;
import net.jaams.weaponry.configuration.common.GunSystemCommonConfig;
import net.jaams.weaponry.data.GunItemData;
import net.jaams.weaponry.gun.helper.GunShootHelper;
import net.jaams.weaponry.handler.client.CameraKickHandler;
import net.jaams.weaponry.util.ModGuns;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class GunAnimations {
    private static final class State {
        final Item[] gun = new Item[2];
        final int[] startTick = new int[2];
        final int[] duration = new int[2];
        final GunPose[] pose = {new GunPose(), new GunPose()};
        final GunPose[] view = {new GunPose(), new GunPose()};
    }

    private static final Map<LivingEntity, State> STATES = new WeakHashMap<>();

    private static final float AIM_RATE = 15.0F;
    private static final float AIM_RATE_SWING = 7.2F;
    private static final String ANIMATION_TAG = "GunAnimation";
    private static final AnimationTagCache<GunItemData.AnimationEntry> PARSED = new AnimationTagCache<>(
            GunItemData.AnimationEntry.class, "two_handed");

    private GunAnimations() {
    }

    public static void start(LivingEntity entity, InteractionHand hand, int duration) {
        if (!GunSystemClientConfig.GUN_SHOT_ANIMATION.get())
            return;
        State state = STATES.computeIfAbsent(entity, e -> new State());
        int i = hand.ordinal();
        state.gun[i] = entity.getItemInHand(hand).getItem();
        state.startTick[i] = entity.tickCount;
        state.duration[i] = duration;
        GunAnimation.Settings settings = settings(entity.getItemInHand(hand));
        CameraKickHandler.shake(entity, settings.cameraKick, settings.cameraRoll, settings.fovKick, 0.0F);
    }

    public static float shotTicks(LivingEntity entity, InteractionHand hand, float partialTick) {
        State state = STATES.get(entity);
        int i = hand.ordinal();
        if (state == null || state.gun[i] == null)
            return -1.0F;
        float ticks = entity.tickCount - state.startTick[i] + partialTick;
        if (ticks < 0.0F || ticks >= state.duration[i] || !entity.getItemInHand(hand).is(state.gun[i])) {
            state.gun[i] = null;
            return -1.0F;
        }
        return ticks;
    }

    public static boolean isShooting(LivingEntity entity, InteractionHand hand) {
        return shotTicks(entity, hand, 0.0F) >= 0.0F;
    }

    public static GunPose pose(LivingEntity entity, InteractionHand hand) {
        return STATES.computeIfAbsent(entity, e -> new State()).pose[hand.ordinal()];
    }

    public static GunAnimation.Settings contextSettings(LivingEntity player, InteractionHand hand, ItemStack stack) {
        return settings(stack).inContext(isOtherHandFree(player, hand), isLoaded(player, stack),
                player.isSprinting(), isShooting(player, hand))
                .scaled(GunSystemClientConfig.GUN_SHOT_ANIMATION_POWER.get().floatValue());
    }

    public static GunPose updatePose(LivingEntity player, InteractionHand hand, boolean busy) {
        GunPose pose = pose(player, hand);
        if (!GunSystemClientConfig.GUN_AIMING_POSE.get()) {
            pose.reset();
            return pose;
        }
        ItemStack stack = player.getItemInHand(hand);
        boolean posed = hasPose(stack) && (player instanceof Player || ModGuns.isGun(stack));
        GunAnimation.Settings target = posed ? contextSettings(player, hand, stack) : null;
        pose.update(target, target == null ? 0.0F : getAimGoal(player, hand, stack, target, busy),
                isOtherHandFree(player, hand), player.swinging ? AIM_RATE_SWING : AIM_RATE,
                GunSystemClientConfig.GUN_AIMING_POSE_BLEND.get(), System.nanoTime());
        return pose;
    }

    public static GunAnimation.Settings restingPose(LivingEntity entity, InteractionHand hand) {
        return settings(entity.getItemInHand(hand)).inContext(isOtherHandFree(entity, hand), true, false, true);
    }

    public static GunAnimation.Frame samplePose(LivingEntity player, InteractionHand hand, float partialTick) {
        GunPose pose = pose(player, hand);
        ItemStack stack = player.getItemInHand(hand);
        return hasPose(stack) ? sample(player, hand, pose.apply(contextSettings(player, hand, stack)), partialTick)
                : GunAnimation.sample(pose.apply(new GunAnimation.Settings()), -1.0F, 0.0F);
    }

    private static float getAimGoal(LivingEntity player, InteractionHand hand, ItemStack stack, GunAnimation.Settings target,
            boolean busy) {
        if (player.isVisuallySwimming() || player.isFallFlying() || player.isSleeping() || player.isAutoSpinAttack())
            return 0.0F;
        if (player.isUsingItem() && (player.getUsedItemHand() == hand
                || player.getUseItem().getUseAnimation() != UseAnim.BLOCK))
            return 0.0F;
        if (isShooting(player, hand))
            return 1.0F;
        if (!(player instanceof Player) && !(player instanceof Mob mob && mob.isAggressive()))
            return 0.0F;
        if (busy || player.swinging && (player.swingingArm == hand || isOtherHandFree(player, hand)))
            return 0.0F;
        if (target.emptyPose == null && !isLoaded(player, stack))
            return 0.0F;
        float cooldown = player instanceof Player user
                ? Mth.clamp(user.getCooldowns().getCooldownPercent(stack.getItem(), 0.0F), 0.0F, 1.0F)
                : 0.0F;
        if (GunSystemClientConfig.GUN_COOLDOWN_THIRD_PERSON_ANIMATION.get())
            return 1.0F - cooldown;
        return cooldown > 0.001F ? 0.0F : 1.0F;
    }

    public static boolean isOtherHandFree(LivingEntity entity, InteractionHand hand) {
        return entity.getItemInHand(other(hand)).isEmpty();
    }

    public static InteractionHand other(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    public static GunAnimation.Frame sample(LivingEntity entity, InteractionHand hand, GunAnimation.Settings settings,
            float partialTick) {
        float ticks = shotTicks(entity, hand, partialTick);
        State state = STATES.get(entity);
        return GunAnimation.sample(settings, ticks, state == null ? 0 : state.duration[hand.ordinal()]);
    }

    public static GunPose updateView(LivingEntity player, InteractionHand hand, ItemStack stack) {
        GunPose view = STATES.computeIfAbsent(player, e -> new State()).view[hand.ordinal()];
        GunAnimation.Settings target = contextSettings(player, hand, stack);
        boolean ready = target.emptyPose != null || isShooting(player, hand) || isLoaded(player, stack);
        view.update(target, ready ? 1.0F : 0.0F, isOtherHandFree(player, hand), 10.0F,
                GunSystemClientConfig.GUN_AIMING_POSE_BLEND.get(), System.nanoTime());
        return view;
    }

    public static boolean hasPose(ItemStack stack) {
        if (stack.isEmpty())
            return false;
        CompoundTag tag = stack.getTag();
        GunItemData.AnimationEntry own = stackAnimation(tag);
        Boolean forced = own == null ? null : parsePose(own.pose);
        if (forced == null && tag != null)
            forced = parsePose(tag.getString("GunPose"));
        if (forced != null)
            return forced;
        if (stack.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(stack))
            return false;
        GunItemData.AnimationEntry data = GunItemData.getAnimationData(stack);
        forced = data == null ? null : parsePose(data.pose);
        if (forced == null)
            forced = parsePose(GunItemData.getGunData(stack).gun_pose);
        return forced != null ? forced : ModGuns.getGunType(stack) != null;
    }

    private static Boolean parsePose(String value) {
        if ("NONE".equalsIgnoreCase(value))
            return Boolean.FALSE;
        return "AIM".equalsIgnoreCase(value) || poseName(value) != null ? Boolean.TRUE : null;
    }

    private static String poseName(String value) {
        String name = value == null ? "" : value.toUpperCase(Locale.ROOT);
        return GunAnimation.POSES.contains(name) ? name : null;
    }

    public static boolean isLoaded(LivingEntity player, ItemStack stack) {
        ModGuns.GunType type = ModGuns.getGunType(stack);
        if (type == null || player instanceof Player user && user.isCreative()
                || !(player instanceof Player) && !MobBehaviorConfig.GUN_MOBS_NEED_AMMO.get())
            return true;
        GunItemData.GunEntry data = GunItemData.getGunData(stack);
        return GunShootHelper.getPreferredSourceWithPriority(player, stack,
                GunShootHelper.getFinalAmmoSource(stack, "GunAmmoFromGun",
                        GunSystemCommonConfig.GUN_AMMO_FROM_GUN::get, data.ammo_from_gun),
                GunShootHelper.getFinalAmmoSource(stack, "GunAmmoFromHand",
                        GunSystemCommonConfig.GUN_AMMO_FROM_HAND::get, data.ammo_from_hand),
                GunShootHelper.getFinalAmmoSource(stack, "GunAmmoFromPlayerInventory",
                        GunSystemCommonConfig.GUN_AMMO_FROM_PLAYER_INVENTORY::get, data.ammo_from_player_inventory),
                getAmmoConsumption(stack, type), type).hasEnough();
    }

    private static int getAmmoConsumption(ItemStack stack, ModGuns.GunType type) {
        return GunShootHelper.getAmmoConsumption(stack, () -> switch (type) {
            case SCATTERGUN -> GunSystemCommonConfig.GUN_SCATTERGUN_SHOOT_AMMO_CONSUMPTION.get();
            case SHOTGUN -> GunSystemCommonConfig.GUN_SHOTGUN_SHOOT_AMMO_CONSUMPTION.get();
            case REVOLVER -> GunSystemCommonConfig.GUN_REVOLVER_SHOOT_AMMO_CONSUMPTION.get();
            case PEPPERBOX -> GunSystemCommonConfig.GUN_PEPPERBOX_SHOOT_AMMO_CONSUMPTION.get();
            case GUN -> 1;
            default -> GunSystemCommonConfig.GUN_PISTOL_SHOOT_AMMO_CONSUMPTION.get();
        });
    }

    private static GunItemData.AnimationEntry stackAnimation(CompoundTag tag) {
        return tag != null && tag.contains(ANIMATION_TAG, Tag.TAG_COMPOUND)
                ? PARSED.get(tag.getCompound(ANIMATION_TAG))
                : null;
    }

    public static GunAnimation.Settings settings(ItemStack stack) {
        GunItemData.AnimationEntry data = GunItemData.getAnimationData(stack);
        CompoundTag tag = stack.getTag();
        GunItemData.AnimationEntry own = stackAnimation(tag);

        String preset = own != null && own.preset != null ? own.preset : data != null ? data.preset : null;
        if (preset == null) {
            ModGuns.GunType type = ModGuns.getGunType(stack);
            preset = type == null ? "GUN" : type.name();
        }
        GunAnimation.Settings s = GunAnimation.preset(preset.toUpperCase(Locale.ROOT));
        setPose(s, GunItemData.getGunData(stack).gun_pose);
        apply(s, data);
        if (tag != null) {
            setPose(s, tag.getString("GunPose"));
            setAction(s, tag.getString("GunShot"));
        }
        apply(s, own);
        return s;
    }

    private static void apply(GunAnimation.Settings s, GunItemData.AnimationEntry data) {
        if (data == null)
            return;
        setPose(s, data.pose);
        if (data.empty_pose != null)
            s.emptyPose = poseName(data.empty_pose);
        if (data.sprint_pose != null)
            s.sprintPose = poseName(data.sprint_pose);
        if (isList(data.main_arm, 3)) {
            s.mainX = data.main_arm.get(0);
            s.mainY = data.main_arm.get(1);
            s.mainZ = data.main_arm.get(2);
        }
        if (isList(data.off_arm, 3)) {
            s.offX = data.off_arm.get(0);
            s.offY = data.off_arm.get(1);
            s.offZ = data.off_arm.get(2);
            s.movesFreeHand = true;
        }
        if (isList(data.one_hand_arm, 3)) {
            s.oneX = data.one_hand_arm.get(0);
            s.oneY = data.one_hand_arm.get(1);
            s.oneZ = data.one_hand_arm.get(2);
        }
        if (isList(data.view_position, 2)) {
            s.restX = data.view_position.get(0);
            s.restY = data.view_position.get(1);
        }
        if (data.two_handed != null)
            s.twoHanded = data.two_handed;
        s.movesFreeHand |= s.twoHanded;
        s.bodyYaw = or(data.body_yaw, s.bodyYaw);
        s.gunPitch = or(data.gun_pitch, s.gunPitch);
        s.gunRoll = or(data.gun_roll, s.gunRoll);
        s.modelAngle = or(data.model_angle, s.modelAngle);
        s.recoil = or(data.recoil, s.recoil);
        s.recoilYaw = or(data.recoil_yaw, s.recoilYaw);
        s.recoilTicks = or(data.recoil_ticks, s.recoilTicks);
        s.lower = or(data.lower, s.lower);
        s.duration = or(data.duration, s.duration);
        s.viewKick = or(data.view_kick, s.viewKick);
        s.viewRise = or(data.view_rise, s.viewRise);
        s.viewPitch = or(data.view_pitch, s.viewPitch);
        s.cameraKick = or(data.camera_kick, s.cameraKick);
        s.cameraRoll = or(data.camera_roll, s.cameraRoll);
        s.fovKick = or(data.fov_kick, s.fovKick);
        s.oneRecoil = or(data.one_hand_recoil, s.oneRecoil);
        if (data.keyframes != null) {
            s.keys = keys(data.keyframes);
            s.setAction(GunAnimation.Action.NONE);
            for (GunAnimation.Key key : s.keys)
                s.movesFreeHand |= key.values[GunAnimation.Key.OFF] != 0.0F || key.values[GunAnimation.Key.OFF + 1] != 0.0F
                        || key.values[GunAnimation.Key.OFF + 2] != 0.0F;
        }
        setAction(s, data.action);
        GunAnimation.Action oneHanded = actionName(data.one_hand_action);
        if (oneHanded != null)
            s.oneAction = oneHanded;
    }

    private static void setPose(GunAnimation.Settings s, String value) {
        String name = poseName(value);
        if (name != null)
            s.pose(name);
    }

    private static void setAction(GunAnimation.Settings s, String value) {
        GunAnimation.Action action = actionName(value);
        if (action != null)
            s.setAction(action);
    }

    private static GunAnimation.Action actionName(String value) {
        for (GunAnimation.Action action : GunAnimation.Action.values()) {
            if (action.name().equalsIgnoreCase(value))
                return action;
        }
        return null;
    }

    static GunAnimation.Key[] keys(List<GunItemData.KeyframeEntry> entries) {
        return entries.stream().filter(Objects::nonNull).map(entry -> {
            GunAnimation.Key key = new GunAnimation.Key();
            key.time = Mth.clamp(entry.time, 0.0F, 1.0F);
            put(key, GunAnimation.Key.MAIN, entry.main_arm);
            put(key, GunAnimation.Key.OFF, entry.off_arm);
            put(key, GunAnimation.Key.VIEW_OFFSET, entry.view_offset);
            put(key, GunAnimation.Key.VIEW_ROTATION, entry.view_rotation);
            key.values[GunAnimation.Key.BODY] = entry.body_yaw;
            key.values[GunAnimation.Key.TOSS] = entry.toss;
            key.values[GunAnimation.Key.SPIN] = entry.spin;
            key.values[GunAnimation.Key.ROLL] = entry.roll;
            return key;
        }).sorted((a, b) -> Float.compare(a.time, b.time)).toArray(GunAnimation.Key[]::new);
    }

    private static void put(GunAnimation.Key key, int index, List<Float> values) {
        if (isList(values, 3)) {
            for (int i = 0; i < 3; i++)
                key.values[index + i] = values.get(i);
        }
    }

    private static boolean isList(List<Float> values, int size) {
        return values != null && values.size() == size && values.stream().noneMatch(Objects::isNull);
    }

    static float or(Float value, float fallback) {
        return value != null ? value : fallback;
    }
}
