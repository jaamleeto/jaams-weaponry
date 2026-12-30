package net.jaams.weaponry.mixins.client;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Entity.class)
public abstract class LocalPlayerRandomMixin {
    // Entity.getRandomX and other effect helpers read the final field directly.
    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;create()Lnet/minecraft/util/RandomSource;"))
    private RandomSource jaamsWeaponry$createEntityRandom() {
        return (Object) this instanceof LocalPlayer ? RandomSource.createThreadSafe() : RandomSource.create();
    }
}
