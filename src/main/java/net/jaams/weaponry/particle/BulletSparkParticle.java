package net.jaams.weaponry.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BulletSparkParticle extends TextureSheetParticle {
    public static class Provider implements ParticleProvider<AttachedParticleData> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(AttachedParticleData data, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed) {
            return new BulletSparkParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, data, this.sprites);
        }
    }

    private static final int LAST_SPRITE = 3;

    private final SpriteSet sprites;

    protected BulletSparkParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed,
            double zSpeed, AttachedParticleData data, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        this.gravity = 0.7F;
        this.friction = 0.92F;
        this.quadSize = data.getSize() * (0.7F + this.random.nextFloat() * 0.6F);
        this.lifetime = 6 + this.random.nextInt(8);
        float white = this.random.nextInt(3) == 0 ? 0.8F : 0.15F;
        this.rCol = Mth.lerp(white, (data.getColor() >> 16 & 255) / 255.0F, 1.0F);
        this.gCol = Mth.lerp(white, (data.getColor() >> 8 & 255) / 255.0F, 1.0F);
        this.bCol = Mth.lerp(white, (data.getColor() & 255) / 255.0F, 1.0F);
        this.setSprite(sprites.get(0, LAST_SPRITE));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed)
            this.setSprite(this.sprites.get(Math.min(LAST_SPRITE, this.age * 4 / this.lifetime), LAST_SPRITE));
    }

    @Override
    public float getQuadSize(float partialTick) {
        return this.quadSize * (1.0F - 0.7F * Mth.clamp((this.age + partialTick) / this.lifetime, 0.0F, 1.0F));
    }

    @Override
    public int getLightColor(float partialTick) {
        return 15728880;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
}
