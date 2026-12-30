package net.jaams.weaponry.mixins.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.jaams.weaponry.client.animation.HumanoidPoser;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LivingEntityRenderer.class, priority = 2000)
public abstract class MobModelPoseMixin {
    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V"))
    private void jaams$restore(LivingEntity entity, float yaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int light, CallbackInfo ci) {
        if (!(entity instanceof Player)) {
            HumanoidPoser.restore(((LivingEntityRenderer<?, ?>) (Object) this).getModel());
        }
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V", shift = At.Shift.AFTER))
    private void jaams$pose(LivingEntity entity, float yaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int light, CallbackInfo ci) {
        HumanoidPoser.poseMob(entity, ((LivingEntityRenderer<?, ?>) (Object) this).getModel());
    }
}
