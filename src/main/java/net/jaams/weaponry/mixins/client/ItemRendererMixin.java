package net.jaams.weaponry.mixins.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.jaams.weaponry.compat.punchy.PunchyAnimationCompat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void jaams$placeInPunchyHand(ItemStack stack, ItemDisplayContext context, boolean leftHand,
            PoseStack poseStack, MultiBufferSource buffers, int light, int overlay, BakedModel model, CallbackInfo ci) {
        if (PunchyAnimationCompat.drawInstead(stack, context, leftHand, poseStack, buffers, light, overlay)) {
            ci.cancel();
        }
    }
}
