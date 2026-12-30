package net.jaams.weaponry.mixins.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.jaams.weaponry.util.ModTraits;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.UseAnim;

import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.MobPatch;

@Mixin(value = MobPatch.class, remap = false)
public abstract class EpicFightMobMotionMixin {
    @Inject(method = "commonAggressiveRangedMobUpdateMotion", at = @At("TAIL"), remap = false)
    private void jaams$doNotAimTraits(boolean considerInaction, CallbackInfo ci) {
        LivingEntityPatch<?> patch = (LivingEntityPatch<?>) (Object) this;
        LivingEntity mob = patch.getOriginal();
        if (!mob.isUsingItem() || !ModTraits.isHeldTraitItem(mob.getUseItem())) {
            return;
        }
        UseAnim animation = mob.getUseItem().getUseAnimation();
        if (animation == UseAnim.NONE || animation == UseAnim.BLOCK) {
            patch.currentCompositeMotion = patch.currentLivingMotion;
        }
    }
}
