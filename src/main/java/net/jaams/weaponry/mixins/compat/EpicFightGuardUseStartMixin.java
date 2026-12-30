package net.jaams.weaponry.mixins.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import yesman.epicfight.events.PlayerEvents;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;

import net.jaams.weaponry.util.ModTraits;

@Mixin(value = PlayerEvents.class, remap = false)
public abstract class EpicFightGuardUseStartMixin {
    @Inject(method = "itemUseStartEvent(Lnet/minecraftforge/event/entity/living/LivingEntityUseItemEvent$Start;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void jaams$allowOffhandGuard(LivingEntityUseItemEvent.Start event, CallbackInfo ci) {
        ItemStack stack = event.getItem();
        if (event.getEntity() instanceof Player player && stack == player.getOffhandItem()
                && ModTraits.isGuardItem(stack) && stack.getUseAnimation() == UseAnim.BLOCK) {
            ci.cancel();
        }
    }
}
