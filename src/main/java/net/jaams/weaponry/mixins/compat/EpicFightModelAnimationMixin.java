package net.jaams.weaponry.mixins.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.jaams.weaponry.compat.epicfight.EpicFightCompat;
import net.minecraft.world.entity.LivingEntity;

import yesman.epicfight.api.animation.Pose;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.client.renderer.patched.entity.PatchedEntityRenderer;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@Mixin(value = PatchedEntityRenderer.class, remap = false)
public abstract class EpicFightModelAnimationMixin {
    @Unique
    private LivingEntityPatch<?> jaams$renderingPatch;

    @Unique
    private float jaams$renderingPartialTicks;

    @Inject(method = "setArmaturePose", at = @At("HEAD"), remap = false)
    private void jaams$captureRenderContext(LivingEntityPatch<?> entitypatch, Armature armature, float partialTicks,
            CallbackInfo ci) {
        this.jaams$renderingPatch = entitypatch;
        this.jaams$renderingPartialTicks = partialTicks;
    }

    @Redirect(method = "setArmaturePose", at = @At(value = "INVOKE", target = "Lyesman/epicfight/api/model/Armature;setPose(Lyesman/epicfight/api/animation/Pose;)V"), remap = false)
    private void jaams$redirectArmatureSetPose(Armature armature, Pose pose) {
        LivingEntityPatch<?> entitypatch = this.jaams$renderingPatch;
        if (entitypatch != null) {
            jaams$applyAnimationPose(entitypatch, armature, this.jaams$renderingPartialTicks, pose);
        }
        armature.setPose(pose);
    }

    @Unique
    private void jaams$applyAnimationPose(LivingEntityPatch<?> entitypatch, Armature armature, float partialTicks,
            Pose pose) {
        if (entitypatch == null || pose == null)
            return;
        LivingEntity entity = entitypatch.getOriginal();
        if (entity != null) {
            EpicFightCompat.applyProceduralPoses(armature, pose, entity, partialTicks, false);
        }
    }
}
