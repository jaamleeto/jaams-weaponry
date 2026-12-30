package net.jaams.weaponry.client.animation;

import net.jaams.weaponry.compat.epicfight.EpicFightCompat;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import net.jaams.weaponry.client.animation.AssaultAnimations.Moment;
import net.jaams.weaponry.configuration.client.AssortedClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class HumanoidPoser {
    private record Rig(ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm) {
    }

    private static final Set<EntityModel<?>> MOVED = Collections.newSetFromMap(new WeakHashMap<>());

    private HumanoidPoser() {
    }

    public static void restore(EntityModel<?> model) {
        if (!MOVED.remove(model))
            return;
        Rig rig = rig(model);
        if (rig != null) {
            rig.head.resetPose();
            rig.body.resetPose();
            rig.rightArm.resetPose();
            rig.leftArm.resetPose();
        }
    }

    public static void poseMob(Entity entity, EntityModel<?> model) {
        if (entity instanceof LivingEntity living && !(entity instanceof Player))
            pose(living, model);
    }

    public static void pose(LivingEntity entity, EntityModel<?> model) {
        Rig rig = rig(model);
        if (rig == null)
            return;
        float partialTick = Minecraft.getInstance().getFrameTime();
        HumanoidArm mainArm = entity.getMainArm();
        boolean busy = EpicFightCompat.hasEpicFightModel(entity) && EpicFightCompat.isAnimating(entity);
        boolean posed = false;
        for (InteractionHand hand : InteractionHand.values())
            posed |= apply(entity, rig, armOf(mainArm, hand), StanceAnimations.guard(entity, hand, busy),
                    0.0F);
        for (InteractionHand hand : InteractionHand.values())
            posed |= apply(entity, rig, armOf(mainArm, hand), StanceAnimations.whirl(entity, hand), 0.0F);
        for (InteractionHand hand : InteractionHand.values()) {
            GunPose pose = GunAnimations.updatePose(entity, hand, busy);
            if (pose.aim > 0.0F) {
                GunAnimation.Frame frame = GunAnimations.samplePose(entity, hand, partialTick);
                applyFrame(entity, rig, armOf(mainArm, hand), frame, pose.aim, pose.aim * pose.free,
                        frame.bodyYaw == 0.0F ? 0.0F : pose.aim, 1.0F, pose.follow);
                posed = true;
            }
        }
        if (AssortedClientConfig.ASSAULT_THIRD_PERSON.get()) {
            for (InteractionHand hand : InteractionHand.values())
                posed |= apply(entity, rig, armOf(mainArm, hand), AssaultAnimations.moment(entity, hand, partialTick),
                        0.6F);
        }
        if (!posed)
            return;
        MOVED.add(model);
        if (model instanceof HumanoidModel<?> humanoid)
            humanoid.hat.copyFrom(humanoid.head);
        if (model instanceof PlayerModel<?> player) {
            player.jacket.copyFrom(player.body);
            player.leftSleeve.copyFrom(player.leftArm);
            player.rightSleeve.copyFrom(player.rightArm);
        }
        if (model instanceof IllagerModel<?> illager) {
            ModelPart root = illager.root();
            if (root.hasChild("arms"))
                root.getChild("arms").visible = false;
            rig.rightArm.visible = true;
            rig.leftArm.visible = true;
        }
    }

    private static Rig rig(EntityModel<?> model) {
        if (model instanceof HumanoidModel<?> humanoid)
            return new Rig(humanoid.head, humanoid.body, humanoid.rightArm, humanoid.leftArm);
        if (model instanceof HierarchicalModel<?> other) {
            ModelPart root = other.root();
            if (root.hasChild("head") && root.hasChild("body") && root.hasChild("right_arm")
                    && root.hasChild("left_arm"))
                return new Rig(root.getChild("head"), root.getChild("body"), root.getChild("right_arm"),
                        root.getChild("left_arm"));
        }
        return null;
    }

    private static HumanoidArm armOf(HumanoidArm mainArm, InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? mainArm : mainArm.getOpposite();
    }

    private static boolean apply(LivingEntity entity, Rig rig, HumanoidArm arm, Moment moment, float follow) {
        if (moment == null)
            return false;
        applyFrame(entity, rig, arm, moment.frame(), moment.weight(), moment.freeWeight(), moment.weight(), follow,
                0.0F);
        return true;
    }

    private static void applyFrame(LivingEntity entity, Rig rig, HumanoidArm arm, GunAnimation.Frame frame,
            float weight, float freeWeight, float bodyWeight, float follow, float freeFollow) {
        float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        ModelPart itemArm = arm == HumanoidArm.RIGHT ? rig.rightArm : rig.leftArm;
        ModelPart freeArm = arm == HumanoidArm.RIGHT ? rig.leftArm : rig.rightArm;
        blendArm(itemArm, weight,
                frame.mainX * Mth.DEG_TO_RAD + rig.head.xRot * follow,
                side * frame.mainY * Mth.DEG_TO_RAD + rig.head.yRot * follow,
                side * frame.mainZ * Mth.DEG_TO_RAD);
        if (freeWeight > 0.0F) {
            blendArm(freeArm, freeWeight,
                    frame.offX * Mth.DEG_TO_RAD + rig.head.xRot * freeFollow,
                    side * frame.offY * Mth.DEG_TO_RAD + rig.head.yRot * freeFollow,
                    side * frame.offZ * Mth.DEG_TO_RAD);
        }
        if (bodyWeight > 0.0F) {
            float bodyYaw = side * frame.bodyYaw * Mth.DEG_TO_RAD;
            float shoulderX = Mth.cos(bodyYaw) * 5.0F;
            float shoulderZ = Mth.sin(bodyYaw) * 5.0F;
            rig.body.yRot = Mth.lerp(bodyWeight, rig.body.yRot, bodyYaw);
            rig.rightArm.x = Mth.lerp(bodyWeight, rig.rightArm.x, -shoulderX);
            rig.rightArm.z = Mth.lerp(bodyWeight, rig.rightArm.z, shoulderZ);
            rig.leftArm.x = Mth.lerp(bodyWeight, rig.leftArm.x, shoulderX);
            rig.leftArm.z = Mth.lerp(bodyWeight, rig.leftArm.z, -shoulderZ);
        }
        rig.rightArm.z += frame.push * weight;
        rig.leftArm.z += frame.push * weight;
        rig.head.xRot += frame.headPitch * Mth.DEG_TO_RAD * weight;
        if (!entity.isPassenger())
            lean(rig, frame.lean * Mth.DEG_TO_RAD * weight);
    }

    private static void lean(Rig rig, float angle) {
        if (angle == 0.0F)
            return;
        float before = rig.body.xRot;
        float after = before + angle;
        float cos = Mth.cos(before) - Mth.cos(after);
        float sin = Mth.sin(before) - Mth.sin(after);
        rig.body.xRot = after;
        rig.body.y += 12.0F * cos;
        rig.body.z += 12.0F * sin;
        rig.head.y += 12.0F * cos;
        rig.head.z += 12.0F * sin;
        rig.rightArm.y += 10.0F * cos;
        rig.rightArm.z += 10.0F * sin;
        rig.leftArm.y += 10.0F * cos;
        rig.leftArm.z += 10.0F * sin;
    }

    private static void blendArm(ModelPart arm, float blend, float xRot, float yRot, float zRot) {
        arm.xRot = Mth.rotLerp(blend, arm.xRot * Mth.RAD_TO_DEG, xRot * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
        arm.yRot = Mth.rotLerp(blend, arm.yRot * Mth.RAD_TO_DEG, yRot * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
        arm.zRot = Mth.rotLerp(blend, arm.zRot * Mth.RAD_TO_DEG, zRot * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
    }
}
