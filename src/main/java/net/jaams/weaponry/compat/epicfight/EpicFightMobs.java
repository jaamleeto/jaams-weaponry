package net.jaams.weaponry.compat.epicfight;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;

import yesman.epicfight.api.animation.types.EntityState;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

public final class EpicFightMobs {
    private EpicFightMobs() {
    }

    public static boolean isLoaded() {
        return ModList.get() != null && ModList.get().isLoaded("epicfight");
    }

    public static boolean isActing(LivingEntity mob) {
        if (mob == null || !isLoaded())
            return false;
        try {
            return Impl.isActing(mob);
        } catch (LinkageError | RuntimeException e) {
            return false;
        }
    }

    private static final class Impl {
        static boolean isActing(LivingEntity mob) {
            LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(mob, LivingEntityPatch.class);
            if (patch == null)
                return false;
            EntityState state = patch.getEntityState();
            return state.inaction() || state.attacking();
        }
    }
}
