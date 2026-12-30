package net.jaams.weaponry.mixins.client;

import net.jaams.weaponry.client.animation.HumanoidPoser;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerModel.class, priority = 2000)
public abstract class PlayerModelPoseMixin {
    @Inject(method = "setupAnim", at = @At("HEAD"))
    private void jaams$restore(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (entity instanceof Player) {
            HumanoidPoser.restore((PlayerModel<?>) (Object) this);
        }
    }

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void jaams$pose(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (entity instanceof Player player) {
            HumanoidPoser.pose(player, (PlayerModel<?>) (Object) this);
        }
    }
}
