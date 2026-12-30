package net.jaams.weaponry.compat.guardvillagers;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public class GuardVillagersCompat {
    public static final String MOD_ID = "guardvillagers";

    private static Boolean cache = null;

    public static boolean isLoaded() {
        if (cache == null) {
            cache = ModList.get() != null && ModList.get().isLoaded(MOD_ID);
        }
        return cache;
    }

    private static EntityType<?> entityType(String name) {
        if (!isLoaded())
            return null;
        return ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation.fromNamespaceAndPath(MOD_ID, name));
    }

    public static boolean isSpawnEquipmentHandled(EntityType<?> type) {
        return isLoaded() && type == entityType("guard");
    }

    public static void setGuardShieldCooldown(LivingEntity entity, int ticks) {
        if (!isLoaded() || entity == null) {
            return;
        }
        try {
            GuardVillagersImpl.setGuardShieldCooldown(entity, ticks);
        } catch (Throwable t) {
        }
    }

    public static void disableGuardShield(LivingEntity defender, ItemStack itemStack) {
        if (!isLoaded() || defender == null || itemStack == null) {
            return;
        }
        try {
            GuardVillagersImpl.disableGuardShield(defender, itemStack);
        } catch (Throwable t) {
        }
    }

    private static final class GuardVillagersImpl {
        static void setGuardShieldCooldown(LivingEntity entity, int ticks) {
            if (!(entity instanceof tallestegg.guardvillagers.entities.Guard guard)) {
                return;
            }
            if (guard.shieldCoolDown < ticks) {
                guard.shieldCoolDown = ticks;
            }
        }

        static void disableGuardShield(LivingEntity defender, ItemStack itemStack) {
            if (!(defender instanceof tallestegg.guardvillagers.entities.Guard guard)) {
                return;
            }
            if (guard.shieldCoolDown <= 0) {
                guard.shieldCoolDown = 100;
            }
            itemStack.hurtAndBreak(3, guard, p -> p.broadcastBreakEvent(guard.getUsedItemHand()));
            guard.stopUsingItem();
            guard.level().playSound(null, guard.getX(), guard.getY(), guard.getZ(), SoundEvents.SHIELD_BLOCK,
                    guard.getSoundSource(), 1.0F, 1.0F);
            guard.level().playSound(null, guard.getX(), guard.getY(), guard.getZ(), SoundEvents.SHIELD_BREAK,
                    guard.getSoundSource(), 1.0F, 1.0F);
        }
    }
}
