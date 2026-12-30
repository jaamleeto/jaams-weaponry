package net.jaams.weaponry.mixins.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

@Mixin(value = LivingEntityPatch.class, remap = false)
public abstract class EpicFightOffhandRenderMixin {
    @Inject(method = "isOffhandItemValid", at = @At("HEAD"), cancellable = true, remap = false)
    private void jaams$modOffhandItemsAlwaysValid(CallbackInfoReturnable<Boolean> cir) {
        LivingEntityPatch<?> patch = (LivingEntityPatch<?>) (Object) this;
        LivingEntity original = patch.getOriginal();
        if (original != null && jaams$isModItem(original.getOffhandItem())) {
            cir.setReturnValue(true);
        }
    }

    @Unique
    private static boolean jaams$isModItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return key != null && "jaams_weaponry".equals(key.getNamespace());
    }
}
