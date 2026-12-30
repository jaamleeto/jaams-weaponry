package net.jaams.weaponry.mixins.compat;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.jaams.weaponry.handler.behavior.item.ArmedMobGoal;

import yesman.epicfight.world.capabilities.entitypatch.MobPatch;
import yesman.epicfight.world.entity.ai.goal.CombatBehaviors;

@Mixin(value = CombatBehaviors.class, remap = false)
public abstract class EpicFightMobAttackMixin {
    @Shadow
    @Final
    private MobPatch<?> mobpatch;

    @Inject(method = {"selectRandomBehaviorSeries", "tryProceed"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void jaams$holdBack(CallbackInfoReturnable<CombatBehaviors.Behavior<?>> cir) {
        if (ArmedMobGoal.isInCharge(this.mobpatch.getOriginal())) {
            cir.setReturnValue(null);
        }
    }
}
