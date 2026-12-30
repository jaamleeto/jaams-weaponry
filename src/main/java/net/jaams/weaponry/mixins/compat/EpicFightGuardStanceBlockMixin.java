package net.jaams.weaponry.mixins.compat;

import java.util.Map;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import yesman.epicfight.api.animation.LivingMotion;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.animation.ClientAnimator;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.jaams.weaponry.util.ModTraits;

@Mixin(value = ClientAnimator.class, remap = false)
public abstract class EpicFightGuardStanceBlockMixin {
    @Shadow
    public abstract LivingEntityPatch<?> getOwner();

    @Shadow
    @Final
    private Map<LivingMotion, AssetAccessor<? extends StaticAnimation>> compositeLivingAnimations;

    @Unique
    private AssetAccessor<? extends StaticAnimation> jaams$guardBlockAnimation(Player player, ItemStack useItem) {
        if (ModTraits.isParryGuardItem(useItem)
                || (player.getUsedItemHand() == InteractionHand.OFF_HAND && ModTraits.isGuardStanceItem(useItem))) {
            return Animations.BIPED_BLOCK;
        }
        return Animations.SWORD_GUARD;
    }

    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private void jaams$guardStanceShieldBlockPose(CallbackInfo ci) {
        LivingEntity original = this.getOwner().getOriginal();
        if (original instanceof Player player && player.isUsingItem()) {
            ItemStack useItem = player.getUseItem();
            if (ModTraits.isGuardPoseItem(useItem)) {
                this.compositeLivingAnimations.put(LivingMotions.BLOCK_SHIELD, this.jaams$guardBlockAnimation(player, useItem));
                this.getOwner().currentCompositeMotion = LivingMotions.BLOCK_SHIELD;
            }
        }
    }
}
