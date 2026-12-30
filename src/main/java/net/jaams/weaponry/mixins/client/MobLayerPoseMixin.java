package net.jaams.weaponry.mixins.client;

import net.jaams.weaponry.client.animation.HumanoidPoser;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderLayer.class)
public abstract class MobLayerPoseMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Redirect(method = "coloredCutoutModelCopyLayerRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V"), require = 0)
    private static void jaams$poseLayer(EntityModel model, Entity entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
        HumanoidPoser.restore(model);
        model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        HumanoidPoser.poseMob(entity, model);
    }
}
