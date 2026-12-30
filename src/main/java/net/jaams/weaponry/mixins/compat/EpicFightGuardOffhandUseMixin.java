package net.jaams.weaponry.mixins.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

import net.jaams.weaponry.util.ModTraits;

@Mixin(Minecraft.class)
public abstract class EpicFightGuardOffhandUseMixin {
    @Shadow public LocalPlayer player;
    @Shadow public MultiPlayerGameMode gameMode;

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void jaams$useOffhandGuard(CallbackInfo ci) {
        if (player == null || gameMode == null || player.isUsingItem() || gameMode.isDestroying()
                || player.isHandsBusy() || player.getMainHandItem().isEmpty()
                || !ModTraits.isGuardItem(player.getOffhandItem())) {
            return;
        }
        InteractionResult result = gameMode.useItem(player, InteractionHand.OFF_HAND);
        if (result.consumesAction()) {
            if (result.shouldSwing()) {
                player.swing(InteractionHand.OFF_HAND);
            }
            ci.cancel();
        }
    }
}
