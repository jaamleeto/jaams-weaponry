package net.jaams.weaponry.client.animation;

import net.minecraft.world.entity.LivingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.jaams.weaponry.configuration.client.AssortedClientConfig;
import net.jaams.weaponry.configuration.client.GunSystemClientConfig;
import net.jaams.weaponry.util.ModGuns;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ViewMotion {
    private ViewMotion() {
    }

    public static boolean apply(PoseStack poseStack, LivingEntity player, InteractionHand hand, float side,
            float partialTick) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty())
            return false;
        return ModGuns.isGun(stack) ? applyGun(poseStack, player, hand, stack, side, partialTick)
                : applyAssault(poseStack, player, hand, side, partialTick);
    }

    public static boolean applyToArm(PoseStack poseStack, Player player, InteractionHand hand, float side,
            float partialTick) {
        AssaultAnimations.Moment whirl = StanceAnimations.whirl(player, hand);
        if (whirl == null)
            return apply(poseStack, player, hand, side, partialTick);
        GunAnimation.Frame frame = whirl.frame();
        float weight = whirl.weight();
        poseStack.translate(0.0F, frame.viewY * weight, (frame.viewZ * 0.6F - 0.1F) * weight);
        poseStack.mulPose(Axis.XP.rotationDegrees(frame.viewPitch * 1.5F * weight));
        return true;
    }

    public static boolean isBusy(Player player, InteractionHand hand) {
        return GunSystemClientConfig.GUN_SHOT_ANIMATION.get() && GunAnimations.isShooting(player, hand)
                || AssortedClientConfig.ASSAULT_FIRST_PERSON.get() && AssaultAnimations.isActive(player, hand)
                || AssortedClientConfig.WHIRLING_STRIKE_ARM_ANIMATION.get()
                        && StanceAnimations.isWhirling(player, hand);
    }

    private static boolean applyGun(PoseStack poseStack, LivingEntity player, InteractionHand hand, ItemStack stack,
            float side, float partialTick) {
        if (!GunSystemClientConfig.GUN_SHOT_ANIMATION.get())
            return false;
        GunPose view = GunAnimations.updateView(player, hand, stack);
        GunAnimation.Settings settings = view.apply(GunAnimations.contextSettings(player, hand, stack));
        float ready = view.aim;
        float hang = 1.0F - ready;
        poseStack.translate(side * settings.restX * ready, settings.restY * ready - 0.07F * hang, 0.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(settings.gunPitch * 0.6F * ready - 10.0F * hang));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * 7.0F * hang));
        GunAnimation.Frame frame = GunAnimations.sample(player, hand, settings, partialTick);
        poseStack.translate(side * frame.viewX, frame.viewY, frame.viewZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(side * frame.viewYaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(frame.viewPitch));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * frame.viewRoll));
        turnAround(poseStack, Axis.ZP, side * settings.gunRoll * ready, side * -0.11F, 0.22F, 0.0F);
        return true;
    }

    private static boolean applyAssault(PoseStack poseStack, LivingEntity player, InteractionHand hand, float side,
            float partialTick) {
        if (!AssortedClientConfig.ASSAULT_FIRST_PERSON.get())
            return false;
        AssaultAnimations.Moment moment = AssaultAnimations.moment(player, hand, partialTick);
        if (moment == null)
            return false;
        GunAnimation.Frame frame = moment.frame();
        float weight = moment.weight();
        side *= weight;
        poseStack.translate(side * frame.viewX, frame.viewY * weight, frame.viewZ * weight);
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * frame.viewTilt));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * frame.viewYaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(frame.viewPitch * weight));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * frame.viewRoll));
        return true;
    }

    public static void turnAround(PoseStack poseStack, Axis axis, float degrees, float x, float y, float z) {
        if (degrees == 0.0F)
            return;
        poseStack.translate(x, y, z);
        poseStack.mulPose(axis.rotationDegrees(degrees));
        poseStack.translate(-x, -y, -z);
    }
}
