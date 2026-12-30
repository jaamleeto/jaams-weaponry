package net.jaams.weaponry.particle;

import net.jaams.weaponry.init.ModParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BulletImpactProvider implements ParticleProvider<SurfaceParticleData> {
    private static final int DUST = 8;

    @Override
    public Particle createParticle(SurfaceParticleData data, ClientLevel level, double x, double y, double z,
            double xSpeed, double ySpeed, double zSpeed) {
        Vec3 normal = Vec3.atLowerCornerOf(data.getFace().getNormal());
        BlockPos pos = BlockPos.containing(new Vec3(x, y, z).subtract(normal.scale(0.01D)));
        BlockState state = level.getBlockState(pos);
        RandomSource random = level.random;
        level.addParticle(new SurfaceParticleData(ModParticles.BULLET_MARK.get(), data.getSize(), data.getFace(),
                0xFFFFFF, 0), true, x, y, z, 0.0D, 0.0D, 0.0D);
        level.addParticle(new SurfaceParticleData(ModParticles.IMPACT_WAVE.get(), data.getSize() + 0.3F,
                data.getFace(), data.getColor(), 0), true, x, y, z, 0.0D, 0.0D, 0.0D);
        int color = data.getColor();
        AttachedParticleData spark = new AttachedParticleData(ModParticles.BULLET_SPARK.get(), 0.05F,
                (color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F);
        for (int i = 0; i < data.getSparks(); i++) {
            Vec3 way = away(normal, random, 0.22D);
            level.addParticle(spark, x, y, z, way.x, way.y + 0.05D, way.z);
        }
        if (!state.isAir()) {
            BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, state).setPos(pos);
            for (int i = 0; i < DUST; i++) {
                Vec3 way = away(normal, random, 2.5D);
                level.addParticle(dust, x + normal.x * 0.05D, y + normal.y * 0.05D, z + normal.z * 0.05D, way.x, way.y,
                        way.z);
            }
        }
        for (int i = 0; i < 3; i++) {
            Vec3 way = away(normal, random, 0.04D);
            level.addParticle(ParticleTypes.SMOKE, x + normal.x * 0.05D, y + normal.y * 0.05D, z + normal.z * 0.05D,
                    way.x, way.y, way.z);
        }
        return null;
    }

    private static Vec3 away(Vec3 normal, RandomSource random, double speed) {
        return new Vec3(random.nextGaussian() * 0.45D, random.nextGaussian() * 0.45D, random.nextGaussian() * 0.45D)
                .add(normal.scale(0.5D + random.nextDouble())).scale(speed);
    }
}
