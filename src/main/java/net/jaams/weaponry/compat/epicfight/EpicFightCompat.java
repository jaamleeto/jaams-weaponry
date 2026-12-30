package net.jaams.weaponry.compat.epicfight;

import yesman.epicfight.api.utils.math.OpenMatrix4f;
import net.jaams.weaponry.client.animation.StanceAnimations;
import java.util.ArrayList;
import java.util.Optional;

import org.joml.Quaternionf;

import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;

import yesman.epicfight.api.animation.Joint;
import yesman.epicfight.api.animation.JointTransform;
import yesman.epicfight.api.animation.Pose;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.EntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

import net.jaams.weaponry.client.animation.AssaultAnimations;
import net.jaams.weaponry.client.animation.GunAnimation;
import net.jaams.weaponry.client.animation.GunAnimations;
import net.jaams.weaponry.client.animation.GunPose;
import net.jaams.weaponry.configuration.client.AssortedClientConfig;

public final class EpicFightCompat {
    public static final String MOD_ID = "epicfight";

    public enum Mode {
        NONE, VANILLA, EPICFIGHT
    }

    private EpicFightCompat() {
    }

    public static boolean isEpicFightLoaded() {
        return ModList.get() != null && ModList.get().isLoaded(MOD_ID);
    }

    public static boolean hasPatch(LivingEntity entity) {
        if (!isEpicFightLoaded() || entity == null) {
            return false;
        }
        try {
            return EpicFightImpl.getPatch(entity).isPresent();
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean hasCustomRender(LivingEntity entity) {
        if (!isEpicFightLoaded() || entity == null) {
            return false;
        }
        try {
            return EpicFightImpl.hasCustomRender(entity);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean hasEpicFightModel(LivingEntity entity) {
        return hasCustomRender(entity);
    }

    public static boolean isRightArm(LivingEntity entity, InteractionHand hand) {
        return (hand == InteractionHand.MAIN_HAND)
                == (hasEpicFightModel(entity) || entity.getMainArm() == HumanoidArm.RIGHT);
    }

    public static boolean isInaction(LivingEntity entity) {
        if (!isEpicFightLoaded() || entity == null) {
            return false;
        }
        try {
            return EpicFightImpl.inaction(entity);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isAttacking(LivingEntity entity) {
        if (!isEpicFightLoaded() || entity == null) {
            return false;
        }
        try {
            return EpicFightImpl.attacking(entity);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isAnimating(LivingEntity entity) {
        if (!isEpicFightLoaded() || entity == null) {
            return false;
        }
        try {
            return EpicFightImpl.inaction(entity) || EpicFightImpl.attacking(entity);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean canBasicAttack(LivingEntity entity) {
        if (!isEpicFightLoaded() || entity == null) {
            return true;
        }
        try {
            return EpicFightImpl.canBasicAttack(entity);
        } catch (Throwable t) {
            return true;
        }
    }

    public static boolean canUseSkill(LivingEntity entity) {
        if (!isEpicFightLoaded() || entity == null) {
            return true;
        }
        try {
            return EpicFightImpl.canUseSkill(entity);
        } catch (Throwable t) {
            return true;
        }
    }

    public static boolean canUseItem(LivingEntity entity) {
        if (!isEpicFightLoaded() || entity == null) {
            return true;
        }
        try {
            return EpicFightImpl.canUseItem(entity);
        } catch (Throwable t) {
            return true;
        }
    }

    public static boolean canSwitchHoldingItem(LivingEntity entity) {
        if (!isEpicFightLoaded() || entity == null) {
            return true;
        }
        try {
            return EpicFightImpl.canSwitchHoldingItem(entity);
        } catch (Throwable t) {
            return true;
        }
    }

    public static boolean isMovementLocked(LivingEntity entity) {
        if (!isEpicFightLoaded() || entity == null) {
            return false;
        }
        try {
            return EpicFightImpl.movementLocked(entity);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isTurnLocked(LivingEntity entity) {
        if (!isEpicFightLoaded() || entity == null) {
            return false;
        }
        try {
            return EpicFightImpl.turningLocked(entity);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isKnockedDown(LivingEntity entity) {
        if (!isEpicFightLoaded() || entity == null) {
            return false;
        }
        try {
            return EpicFightImpl.knockDown(entity);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isHurt(LivingEntity entity) {
        if (!isEpicFightLoaded() || entity == null) {
            return false;
        }
        try {
            return EpicFightImpl.hurt(entity);
        } catch (Throwable t) {
            return false;
        }
    }

    public static Mode getMode(Player player) {
        if (!isEpicFightLoaded() || player == null) {
            return Mode.NONE;
        }
        try {
            return EpicFightImpl.getMode(player);
        } catch (Throwable t) {
            return Mode.NONE;
        }
    }

    public static boolean isEpicFightMode(Player player) {
        return getMode(player) == Mode.EPICFIGHT;
    }

    public static boolean isVanillaMode(Player player) {
        return getMode(player) == Mode.VANILLA;
    }

    public static boolean isFirstPersonModelActive() {
        if (!isEpicFightLoaded()) {
            return false;
        }
        try {
            return EpicFightImpl.firstPersonModelActive();
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isVanillaModelActive() {
        if (!isEpicFightLoaded()) {
            return false;
        }
        try {
            return EpicFightImpl.vanillaModelActive();
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isEpicFightTooltipActive() {
        if (!isEpicFightLoaded()) {
            return false;
        }
        try {
            return EpicFightImpl.showAttributesInTooltip();
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean canRenderAnimatedFirstPerson(Player player) {
        if (!isEpicFightLoaded() || player == null) {
            return true;
        }
        try {
            if (!EpicFightImpl.firstPersonModelActive()) {
                return true;
            }
            return !isEpicFightMode(player) && EpicFightImpl.vanillaModelActive();
        } catch (Throwable t) {
            return true;
        }
    }

    public static float getStamina(Player player) {
        if (!isEpicFightLoaded() || player == null) {
            return 0.0F;
        }
        try {
            return EpicFightImpl.getStamina(player);
        } catch (Throwable t) {
            return 0.0F;
        }
    }

    public static float getMaxStamina(Player player) {
        if (!isEpicFightLoaded() || player == null) {
            return 0.0F;
        }
        try {
            return EpicFightImpl.getMaxStamina(player);
        } catch (Throwable t) {
            return 0.0F;
        }
    }

    public static boolean hasStamina(Player player, float amount) {
        if (!isEpicFightLoaded() || player == null) {
            return true;
        }
        try {
            return EpicFightImpl.hasStamina(player, amount);
        } catch (Throwable t) {
            return true;
        }
    }

    private static final class EpicFightImpl {
        static Optional<LivingEntityPatch<?>> getPatch(LivingEntity entity) {
            if (entity == null) {
                return Optional.empty();
            }
            return EpicFightCapabilities.getUnparameterizedEntityPatch(entity, LivingEntityPatch.class)
                    .map(patch -> (LivingEntityPatch<?>) patch);
        }

        static Optional<PlayerPatch<?>> getPlayerPatch(Player player) {
            if (player == null) {
                return Optional.empty();
            }
            return EpicFightCapabilities.getUnparameterizedEntityPatch(player, PlayerPatch.class)
                    .map(patch -> (PlayerPatch<?>) patch);
        }

        static boolean hasCustomRender(LivingEntity entity) {
            return getPatch(entity).map(EntityPatch::overrideRender).orElse(false);
        }

        static boolean inaction(LivingEntity entity) {
            return getPatch(entity).map(patch -> patch.getEntityState().inaction()).orElse(false);
        }

        static boolean attacking(LivingEntity entity) {
            return getPatch(entity).map(patch -> patch.getEntityState().attacking()).orElse(false);
        }

        static boolean canBasicAttack(LivingEntity entity) {
            return getPatch(entity).map(patch -> patch.getEntityState().canBasicAttack()).orElse(true);
        }

        static boolean canUseSkill(LivingEntity entity) {
            return getPatch(entity).map(patch -> patch.getEntityState().canUseSkill()).orElse(true);
        }

        static boolean canUseItem(LivingEntity entity) {
            return getPatch(entity).map(patch -> patch.getEntityState().canUseItem()).orElse(true);
        }

        static boolean canSwitchHoldingItem(LivingEntity entity) {
            return getPatch(entity).map(patch -> patch.getEntityState().canSwitchHoldingItem()).orElse(true);
        }

        static boolean movementLocked(LivingEntity entity) {
            return getPatch(entity).map(patch -> patch.getEntityState().movementLocked()).orElse(false);
        }

        static boolean turningLocked(LivingEntity entity) {
            return getPatch(entity).map(patch -> patch.getEntityState().turningLocked()).orElse(false);
        }

        static boolean knockDown(LivingEntity entity) {
            return getPatch(entity).map(patch -> patch.getEntityState().knockDown()).orElse(false);
        }

        static boolean hurt(LivingEntity entity) {
            return getPatch(entity).map(patch -> patch.getEntityState().hurt()).orElse(false);
        }

        static Mode getMode(Player player) {
            return getPlayerPatch(player)
                    .map(PlayerPatch::getPlayerMode)
                    .map(mode -> mode == PlayerPatch.PlayerMode.EPICFIGHT ? Mode.EPICFIGHT : Mode.VANILLA)
                    .orElse(Mode.NONE);
        }

        static boolean firstPersonModelActive() {
            return yesman.epicfight.config.ClientConfig.enableAnimatedFirstPersonModel;
        }

        static boolean vanillaModelActive() {
            return yesman.epicfight.config.ClientConfig.enableOriginalModel;
        }

        static boolean showAttributesInTooltip() {
            return yesman.epicfight.config.ClientConfig.showEpicFightAttributesInTooltip;
        }

        static float getStamina(Player player) {
            return getPlayerPatch(player).map(PlayerPatch::getStamina).orElse(0.0F);
        }

        static float getMaxStamina(Player player) {
            return getPlayerPatch(player).map(PlayerPatch::getMaxStamina).orElse(0.0F);
        }

        static boolean hasStamina(Player player, float amount) {
            return getPlayerPatch(player).map(patch -> patch.hasStamina(amount)).orElse(true);
        }
    }

    public static void applyProceduralPoses(Armature armature, Pose pose, LivingEntity player, float partialTicks,
            boolean firstPerson) {
        if (armature == null || pose == null || player == null)
            return;
        if (!armature.hasJoint("Arm_R") || !armature.hasJoint("Arm_L"))
            return;
        boolean busy = isAnimating(player);
        for (InteractionHand hand : InteractionHand.values()) {
            AssaultAnimations.Moment guard = StanceAnimations.guard(player, hand, busy);
            AssaultAnimations.Moment moment = guard != null ? guard : StanceAnimations.whirl(player, hand);
            if (moment != null) {
                jaams$applyFrame(armature, pose, player, hand, moment.frame(), moment.weight(), 0.0F);
            }
        }
        for (InteractionHand hand : InteractionHand.values()) {
            GunPose gun = GunAnimations.updatePose(player, hand, busy);
            if (gun.aim > 0.0F) {
                jaams$applyFrame(armature, pose, player, hand, GunAnimations.samplePose(player, hand, partialTicks),
                        gun.aim, gun.aim * gun.free);
            }
        }
        if (!(firstPerson ? AssortedClientConfig.ASSAULT_FIRST_PERSON : AssortedClientConfig.ASSAULT_THIRD_PERSON)
                .get())
            return;
        for (InteractionHand hand : InteractionHand.values()) {
            AssaultAnimations.Moment moment = AssaultAnimations.moment(player, hand, partialTicks);
            if (moment != null) {
                jaams$applyFrame(armature, pose, player, hand, moment.frame(), moment.weight(), moment.freeWeight());
            }
        }
    }

    private static void jaams$applyFrame(Armature armature, Pose pose, LivingEntity player, InteractionHand hand,
            GunAnimation.Frame frame, float weight, float freeWeight) {
        boolean right = isRightArm(player, hand);
        float side = right ? 1.0F : -1.0F;
        if (weight > 0.0F && !player.isBaby() && armature.hasJoint("Chest") && armature.hasJoint("Head"))
            jaams$straightenBody(armature, pose, frame.lean, side * frame.bodyYaw, weight);
        jaams$applyArm(armature, pose, right ? "_R" : "_L", weight, frame.mainX, side * frame.mainY,
                side * frame.mainZ);
        jaams$applyArm(armature, pose, right ? "_L" : "_R", freeWeight, frame.offX, side * frame.offY,
                side * frame.offZ);
    }

    private static void jaams$straightenBody(Armature armature, Pose pose, float lean, float yaw, float weight) {
        OpenMatrix4f[] world = armature.getPoseAsTransformMatrix(pose, false);
        Quaternionf head = jaams$rotationOf(armature, world, "Head");
        Quaternionf bind = jaams$computeBindChain(armature, "Chest");
        Quaternionf turned = jaams$rotationOf(armature, world, "Chest").mul(new Quaternionf(bind).conjugate());
        Quaternionf twist = jaams$normalized(new Quaternionf(0.0F, turned.y, 0.0F, turned.w));
        Quaternionf target = jaams$rotation(lean, yaw, 0.0F).mul(twist.conjugate()).mul(turned).mul(bind);
        jaams$turnJoint(armature, pose, world, "Chest", target, weight);
        jaams$turnJoint(armature, pose, armature.getPoseAsTransformMatrix(pose, false), "Head", head, 1.0F);
    }

    private static void jaams$applyArm(Armature armature, Pose pose, String side, float weight, float xRot, float yRot,
            float zRot) {
        if (weight <= 0.0F)
            return;
        Quaternionf turn = jaams$rotation(xRot, yRot, zRot);
        OpenMatrix4f[] before = armature.getPoseAsTransformMatrix(pose, false);
        for (String name : ARM_JOINTS) {
            String joint = name + side;
            if (!armature.hasJoint(joint))
                continue;
            Quaternionf target = name.equals("Shoulder")
                    ? jaams$rotationOf(armature, before, "Chest")
                            .mul(jaams$computeBindChain(armature, "Chest").conjugate())
                            .mul(jaams$computeBindChain(armature, joint))
                    : new Quaternionf(turn).mul(jaams$computeBindChain(armature, joint));
            Quaternionf blended = jaams$rotationOf(armature, before, joint).slerp(target, weight);
            jaams$turnJoint(armature, pose, armature.getPoseAsTransformMatrix(pose, false), joint, blended, 1.0F);
        }
    }

    private static final String[] ARM_JOINTS = {"Shoulder", "Arm", "Elbow", "Hand", "Tool"};

    private static void jaams$turnJoint(Armature armature, Pose pose, OpenMatrix4f[] world, String joint,
            Quaternionf target, float weight) {
        ArrayList<String> path = new ArrayList<>();
        armature.gatherAllJointsInPathToTerminal(joint, path);
        Quaternionf parent = path.size() < 2 ? new Quaternionf()
                : jaams$rotationOf(armature, world, path.get(path.size() - 2));
        Quaternionf goal = weight >= 1.0F ? target : jaams$rotationOf(armature, world, joint).slerp(target, weight);
        Quaternionf local = parent.mul(jaams$rotationOf(armature.searchJointByName(joint).getLocalTransform()))
                .conjugate().mul(goal).normalize();
        JointTransform base = pose.orElseEmpty(joint);
        pose.putJointData(joint, new JointTransform(base.translation(), local.conjugate(), base.scale()));
    }

    private static Quaternionf jaams$rotationOf(Armature armature, OpenMatrix4f[] world, String joint) {
        return jaams$rotationOf(world[armature.searchJointByName(joint).getId()]);
    }

    private static Quaternionf jaams$rotationOf(OpenMatrix4f matrix) {
        return jaams$normalized(matrix.toQuaternion()).conjugate();
    }

    private static Quaternionf jaams$rotation(float xRot, float yRot, float zRot) {
        return new Quaternionf().rotationZYX(zRot * Mth.DEG_TO_RAD, -yRot * Mth.DEG_TO_RAD, -xRot * Mth.DEG_TO_RAD);
    }

    private static Quaternionf jaams$normalized(Quaternionf rotation) {
        return rotation.lengthSquared() < 1.0E-6F ? new Quaternionf() : new Quaternionf(rotation).normalize();
    }

    private static Quaternionf jaams$computeBindChain(Armature armature, String jointName) {
        ArrayList<String> path = new ArrayList<>();
        armature.gatherAllJointsInPathToTerminal(jointName, path);
        Quaternionf chain = new Quaternionf();
        for (String name : path) {
            Joint joint = armature.searchJointByName(name);
            if (joint != null)
                chain.mul(jaams$rotationOf(joint.getLocalTransform()));
        }
        return chain;
    }
}
