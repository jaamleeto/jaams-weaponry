package net.jaams.weaponry.handler.client;

import net.jaams.weaponry.particle.BulletImpactProvider;
import net.jaams.weaponry.particle.SurfaceParticle;
import net.jaams.weaponry.particle.BulletSparkParticle;
import net.jaams.weaponry.particle.BulletTrailParticle;
import net.jaams.weaponry.init.ModParticles;
import net.jaams.weaponry.particle.AttachedParticle;
import net.jaams.weaponry.particle.CustomExplosionParticle;
import net.jaams.weaponry.particle.CustomFlashParticle;
import net.jaams.weaponry.particle.CustomHitParticle;
import net.jaams.weaponry.particle.CustomSkullParticle;
import net.jaams.weaponry.particle.CustomSmokeParticle;
import net.jaams.weaponry.particle.MiniSweepParticle;
import net.jaams.weaponry.particle.SmallWaveParticle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ParticleRegisterHandler {
    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.CUSTOM_EXPLOSION_PARTICLE.get(), CustomExplosionParticle.CustomExplosionParticleProvider::new);
        event.registerSpriteSet(ModParticles.CUSTOM_SKULL_PARTICLE.get(), CustomSkullParticle.CustomSkullParticleProvider::new);
        event.registerSpriteSet(ModParticles.CUSTOM_FLASH_PARTICLE.get(), CustomFlashParticle.CustomFlashParticleProvider::new);
        event.registerSpriteSet(ModParticles.SMALL_WAVE_PARTICLE.get(), SmallWaveParticle.SmallWaveParticleProvider::new);
        event.registerSpriteSet(ModParticles.CUSTOM_HIT_PARTICLE.get(), CustomHitParticle.CustomHitParticleProvider::new);
        event.registerSpriteSet(ModParticles.MINI_SWEEP_PARTICLE.get(), MiniSweepParticle.MiniSweepParticleProvider::new);
        event.registerSpriteSet(ModParticles.CUSTOM_SMOKE_PARTICLE.get(), CustomSmokeParticle.CustomSmokeParticleProvider::new);
        event.registerSpriteSet(ModParticles.FLASH_STAR.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.FLASH_SPARK.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.FLASH_CROSS.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.FLASH_BURST.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.FLASH_SPRAY.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.FLASH_RING.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.ASSAULT_SLASH.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.ASSAULT_PIERCE.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.AFTER_STRIKE.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.DECAPITATION.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.GUARD_STANCE.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.HARVEST_SWEEP.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.WILD_SWEEP.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.GIANT_SHURIKEN.get(), AttachedParticle.Provider::new);
        event.registerSpriteSet(ModParticles.BULLET_TRAIL.get(), BulletTrailParticle.Provider::new);
        event.registerSpriteSet(ModParticles.BULLET_SPARK.get(), BulletSparkParticle.Provider::new);
        event.registerSpriteSet(ModParticles.BULLET_MARK.get(), SurfaceParticle.MarkProvider::new);
        event.registerSpriteSet(ModParticles.IMPACT_WAVE.get(), SurfaceParticle.WaveProvider::new);
        event.registerSpecial(ModParticles.BULLET_IMPACT.get(), new BulletImpactProvider());
    }
}
