package net.jaams.weaponry.init;

import net.jaams.weaponry.particle.TrailParticleData;
import net.jaams.weaponry.particle.SurfaceParticleData;
import com.mojang.serialization.Codec;
import net.jaams.weaponry.particle.AttachedParticleData;
import net.jaams.weaponry.particle.CustomExplosionParticleData;
import net.jaams.weaponry.particle.CustomFlashParticleData;
import net.jaams.weaponry.particle.CustomHitParticleData;
import net.jaams.weaponry.particle.CustomSkullParticleData;
import net.jaams.weaponry.particle.CustomSmokeParticleData;
import net.jaams.weaponry.particle.MiniSweepParticleData;
import net.jaams.weaponry.particle.SmallWaveParticleData;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "jaams_weaponry");
    public static final RegistryObject<ParticleType<CustomExplosionParticleData>> CUSTOM_EXPLOSION_PARTICLE = PARTICLES.register("custom_explosion", () ->
        new ParticleType<CustomExplosionParticleData>(false, CustomExplosionParticleData.DESERIALIZER) {
            @Override
            public Codec<CustomExplosionParticleData> codec() {
                return CustomExplosionParticleData.CODEC;
            }
        }
    );
    public static final RegistryObject<ParticleType<CustomSkullParticleData>> CUSTOM_SKULL_PARTICLE = PARTICLES.register("custom_skull", () ->
        new ParticleType<CustomSkullParticleData>(false, CustomSkullParticleData.DESERIALIZER) {
            @Override
            public Codec<CustomSkullParticleData> codec() {
                return CustomSkullParticleData.CODEC;
            }
        }
    );
    public static final RegistryObject<ParticleType<CustomFlashParticleData>> CUSTOM_FLASH_PARTICLE = PARTICLES.register("custom_flash", () ->
        new ParticleType<CustomFlashParticleData>(false, CustomFlashParticleData.DESERIALIZER) {
            @Override
            public Codec<CustomFlashParticleData> codec() {
                return CustomFlashParticleData.CODEC;
            }
        }
    );
    public static final RegistryObject<ParticleType<SmallWaveParticleData>> SMALL_WAVE_PARTICLE = PARTICLES.register("small_wave", () ->
        new ParticleType<SmallWaveParticleData>(false, SmallWaveParticleData.DESERIALIZER) {
            @Override
            public Codec<SmallWaveParticleData> codec() {
                return SmallWaveParticleData.CODEC;
            }
        }
    );
    public static final RegistryObject<ParticleType<CustomHitParticleData>> CUSTOM_HIT_PARTICLE = PARTICLES.register("custom_hit", () ->
        new ParticleType<CustomHitParticleData>(false, CustomHitParticleData.DESERIALIZER) {
            @Override
            public Codec<CustomHitParticleData> codec() {
                return CustomHitParticleData.CODEC;
            }
        }
    );
    public static final RegistryObject<ParticleType<MiniSweepParticleData>> MINI_SWEEP_PARTICLE = PARTICLES.register("mini_sweep", () ->
        new ParticleType<MiniSweepParticleData>(false, MiniSweepParticleData.DESERIALIZER) {
            @Override
            public Codec<MiniSweepParticleData> codec() {
                return MiniSweepParticleData.CODEC;
            }
        }
    );
    public static final RegistryObject<ParticleType<CustomSmokeParticleData>> CUSTOM_SMOKE_PARTICLE = PARTICLES.register("custom_smoke", () ->
        new ParticleType<CustomSmokeParticleData>(false, CustomSmokeParticleData.DESERIALIZER) {
            @Override
            public Codec<CustomSmokeParticleData> codec() {
                return CustomSmokeParticleData.CODEC;
            }
        }
    );

    public static final RegistryObject<AttachedParticleData.Type> FLASH_STAR = flash("flash_star");
    public static final RegistryObject<AttachedParticleData.Type> FLASH_SPARK = flash("flash_spark");
    public static final RegistryObject<AttachedParticleData.Type> FLASH_CROSS = flash("flash_cross");
    public static final RegistryObject<AttachedParticleData.Type> FLASH_BURST = flash("flash_burst");
    public static final RegistryObject<AttachedParticleData.Type> FLASH_SPRAY = flash("flash_spray");
    public static final RegistryObject<AttachedParticleData.Type> FLASH_RING = flash("flash_ring");
    public static final RegistryObject<AttachedParticleData.Type> ASSAULT_SLASH = cut("assault_slash");
    public static final RegistryObject<AttachedParticleData.Type> ASSAULT_PIERCE = cut("assault_pierce");

    public static final RegistryObject<AttachedParticleData.Type> AFTER_STRIKE = cut("after_strike");
    public static final RegistryObject<AttachedParticleData.Type> DECAPITATION = cut("decapitation");
    public static final RegistryObject<AttachedParticleData.Type> GUARD_STANCE = cut("guard_stance");
    public static final RegistryObject<AttachedParticleData.Type> HARVEST_SWEEP = cut("harvest_sweep");
    public static final RegistryObject<AttachedParticleData.Type> WILD_SWEEP = cut("wild_sweep");
    public static final RegistryObject<AttachedParticleData.Type> GIANT_SHURIKEN = cut("giant_shuriken");

    public static final RegistryObject<TrailParticleData.Type> BULLET_TRAIL = PARTICLES.register("bullet_trail",
            TrailParticleData.Type::new);
    public static final RegistryObject<AttachedParticleData.Type> BULLET_SPARK = PARTICLES.register("bullet_spark",
            () -> new AttachedParticleData.Type(4, false));
    public static final RegistryObject<SurfaceParticleData.Type> BULLET_IMPACT = PARTICLES.register("bullet_impact",
            SurfaceParticleData.Type::new);
    public static final RegistryObject<SurfaceParticleData.Type> BULLET_MARK = PARTICLES.register("bullet_mark",
            SurfaceParticleData.Type::new);
    public static final RegistryObject<SurfaceParticleData.Type> IMPACT_WAVE = PARTICLES.register("impact_wave",
            SurfaceParticleData.Type::new);

    private static RegistryObject<AttachedParticleData.Type> flash(String name) {
        return PARTICLES.register(name, () -> new AttachedParticleData.Type(5, true));
    }

    private static RegistryObject<AttachedParticleData.Type> cut(String name) {
        return PARTICLES.register(name, () -> new AttachedParticleData.Type(8, false));
    }

    public static void register(IEventBus eventBus) {
        PARTICLES.register(eventBus);
    }
}
