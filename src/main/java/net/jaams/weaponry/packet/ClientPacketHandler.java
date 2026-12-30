package net.jaams.weaponry.packet;

import net.jaams.weaponry.capability.aberration.AberrationProvider;
import net.jaams.weaponry.capability.amount.AmountProvider;
import net.jaams.weaponry.util.ModEnums;
import net.jaams.weaponry.client.animation.AssaultAnimations;
import net.jaams.weaponry.client.animation.GunAnimations;
import net.jaams.weaponry.handler.client.CameraKickHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientPacketHandler {
    public static void handleAmountPacket(int entityId, float damage) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null) {
            Entity entity = minecraft.level.getEntity(entityId);
            if (entity instanceof LivingEntity livingEntity) {
                livingEntity.getCapability(AmountProvider.AMOUNT).ifPresent((amount) -> {
                    amount.setDamage(damage);
                });
            }
        }
    }

    public static void handleGunShotAnimationPacket(int entityId, InteractionHand hand, int duration) {
        Level level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(entityId) instanceof LivingEntity shooter) {
            GunAnimations.start(shooter, hand, duration);
        }
    }

    public static void handleAssaultAnimationPacket(int entityId, InteractionHand hand, boolean slash) {
        Level level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(entityId) instanceof LivingEntity attacker) {
            AssaultAnimations.start(attacker, hand, slash);
        }
    }

    public static void handleVisualRecoilPacket(float xRotRecoilIntensity) {
        CameraKickHandler.recoil(xRotRecoilIntensity);
    }

    public static void handleAberrationPacket(int playerId, ModEnums.AberrationType effectType, double intensity,
            int duration) {
        Level level = Minecraft.getInstance().level;
        if (level != null) {
            Entity entity = level.getEntity(playerId);
            if (entity instanceof Player player) {
                player.getCapability(AberrationProvider.ABERRATION).ifPresent((aberration) -> {
                    aberration.setEffectType(effectType);
                    aberration.setIntensity(intensity);
                    aberration.setDuration(duration);
                });
            }
        }
    }
}
