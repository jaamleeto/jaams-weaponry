package net.jaams.weaponry.handler.client;

import net.jaams.weaponry.client.animation.CameraKick;
import net.jaams.weaponry.configuration.client.CameraEffectsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class CameraKickHandler {
    private static final float SNEAKING = 0.7F;
    private static final CameraKick KICK = new CameraKick();
    private static double fov = 70.0D;

    public static void recoil(float degrees) {
        LocalPlayer player = Minecraft.getInstance().player;
        float strength = degrees * CameraEffectsConfig.RECOIL_STRENGTH.get().floatValue();
        if (player == null || strength == 0.0F)
            return;
        if (player.isCrouching())
            strength *= SNEAKING;
        RandomSource random = player.getRandom();
        float sideways = strength * CameraEffectsConfig.RECOIL_SIDEWAYS.get().floatValue()
                * (random.nextFloat() * 2.0F - 1.0F);
        KICK.addAim(strength, sideways, CameraEffectsConfig.RECOIL_RECOVERY.get().floatValue(), System.nanoTime());
    }

    public static void shake(LivingEntity entity, float pitch, float roll, float fov, float delaySeconds) {
        Minecraft minecraft = Minecraft.getInstance();
        float strength = CameraEffectsConfig.CAMERA_KICK.get().floatValue();
        if (entity != minecraft.player || strength == 0.0F)
            return;
        float side = minecraft.player.getRandom().nextBoolean() ? 1.0F : -1.0F;
        KICK.addShake(pitch * strength, roll * strength * side, fov * strength,
                System.nanoTime() + (long) (delaySeconds * 1.0E9F));
    }

    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START)
            return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            KICK.clear();
            return;
        }
        KICK.update(System.nanoTime());
        if (KICK.turnPitch != 0.0F || KICK.turnYaw != 0.0F) {
            player.setXRot(Mth.clamp(player.getXRot() - KICK.turnPitch, -90.0F, 90.0F));
            player.xRotO = Mth.clamp(player.xRotO - KICK.turnPitch, -90.0F, 90.0F);
            player.setYRot(player.getYRot() + KICK.turnYaw);
            player.yRotO += KICK.turnYaw;
        }
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (KICK.pitch != 0.0F || KICK.roll != 0.0F) {
            event.setPitch(event.getPitch() - KICK.pitch);
            event.setRoll(event.getRoll() + KICK.roll);
        }
    }

    public static double getFov() {
        return fov;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFinalFov(ViewportEvent.ComputeFov event) {
        if (event.usedConfiguredFov())
            fov = event.getFOV();
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (KICK.fov != 0.0F && event.usedConfiguredFov()) {
            double scale = Minecraft.getInstance().options.fovEffectScale().get();
            event.setFOV(event.getFOV() * (1.0D + KICK.fov * scale));
        }
    }
}
