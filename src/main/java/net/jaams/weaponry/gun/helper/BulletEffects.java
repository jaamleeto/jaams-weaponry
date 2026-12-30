package net.jaams.weaponry.gun.helper;

import java.util.UUID;
import javax.annotation.Nullable;
import net.jaams.weaponry.configuration.common.ProjectileBulletConfig;
import net.jaams.weaponry.configuration.common.ProjectileBulletConfig.Handling;
import net.jaams.weaponry.init.ModItems;
import net.jaams.weaponry.util.ModUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class BulletEffects {
    private static final String MARK = "JaamsBulletMark";

    private BulletEffects() {
    }

    @Nullable
    public static Handling handling(ItemStack ammo) {
        if (ammo.isEmpty()) {
            return ProjectileBulletConfig.BULLET_HANDLING;
        }
        Item item = ammo.getItem();
        if (item == ModItems.BULLET.get() || item == ModItems.SHOTSHELL.get()) {
            return ProjectileBulletConfig.BULLET_HANDLING;
        }
        if (item == ModItems.FIRE_BULLET.get() || item == ModItems.FIRE_SHOTSHELL.get()) {
            return ProjectileBulletConfig.FIRE_BULLET_HANDLING;
        }
        if (item == ModItems.HEAVY_BULLET.get() || item == ModItems.HEAVY_SHOTSHELL.get()) {
            return ProjectileBulletConfig.HEAVY_BULLET_HANDLING;
        }
        if (item == ModItems.GLOWING_BULLET.get() || item == ModItems.GLOWING_SHOTSHELL.get()) {
            return ProjectileBulletConfig.GLOWING_BULLET_HANDLING;
        }
        if (item == ModItems.SHARP_BULLET.get() || item == ModItems.SHARP_SHOTSHELL.get()) {
            return ProjectileBulletConfig.SHARP_BULLET_HANDLING;
        }
        if (item == ModItems.ECHO_BULLET.get() || item == ModItems.ECHO_SHOTSHELL.get()) {
            return ProjectileBulletConfig.ECHO_BULLET_HANDLING;
        }
        return null;
    }

    public static double recoil(ItemStack ammo) {
        Handling handling = handling(ammo);
        return handling == null ? 1.0 : handling.recoil().get();
    }

    public static boolean isFriendly(@Nullable Entity owner, Entity entity) {
        if (owner == null) {
            return false;
        }
        return entity == owner || entity.isAlliedTo(owner)
                || (owner instanceof LivingEntity living && ModUtils.isAlliedEntity(living, entity));
    }

    public static boolean ready(LivingEntity target, String key, int ticks) {
        CompoundTag data = target.getPersistentData();
        long now = target.level().getGameTime();
        long last = data.getLong(key);
        if (data.contains(key) && now >= last && now - last < ticks) {
            return false;
        }
        data.putLong(key, now);
        return true;
    }

    public static void mark(LivingEntity target, @Nullable Entity owner, int ticks, double bonus) {
        if (owner == null || ticks <= 0 || bonus <= 0.0) {
            return;
        }
        long now = target.level().getGameTime();
        CompoundTag mark = new CompoundTag();
        mark.putUUID("Owner", owner.getUUID());
        mark.putLong("From", markBonus(target, owner) > 0.0 ? now : now + 1);
        mark.putLong("Until", now + ticks);
        mark.putDouble("Bonus", bonus);
        target.getPersistentData().put(MARK, mark);
    }

    public static double markBonus(Entity target, @Nullable Entity owner) {
        CompoundTag data = target.getPersistentData();
        if (owner == null || !data.contains(MARK)) {
            return 0.0;
        }
        CompoundTag mark = data.getCompound(MARK);
        UUID marker = mark.hasUUID("Owner") ? mark.getUUID("Owner") : null;
        long now = target.level().getGameTime();
        if (!owner.getUUID().equals(marker) || now < mark.getLong("From") || now > mark.getLong("Until")) {
            return 0.0;
        }
        return mark.getDouble("Bonus");
    }
}
