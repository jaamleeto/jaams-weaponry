package net.jaams.weaponry.mixins.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.jaams.weaponry.compat.punchy.PunchyAnimationCompat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArrowRenderer.class)
public abstract class ArrowRendererMixin {
    @Inject(method = "render(Lnet/minecraft/world/entity/projectile/AbstractArrow;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
    private void jaams$hideDrawnArrow(AbstractArrow arrow, float yaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (PunchyAnimationCompat.hidesFlyingArrow()) {
            ci.cancel();
        }
    }
}
