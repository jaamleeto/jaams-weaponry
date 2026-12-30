package net.jaams.weaponry.particle;

import net.minecraft.client.Camera;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
public class BulletTrailParticle extends TextureSheetParticle {
    public static class Provider implements ParticleProvider<TrailParticleData> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(TrailParticleData data, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed) {
            return new BulletTrailParticle(level, x, y, z, xSpeed, data, this.sprites);
        }
    }

    private static final int SPRITES = 4;
    private static final float LIFE = 12.0F;
    private static final float HOT = 0.85F;
    private static final float COLORED = 0.18F;
    private static final float ENDED = 0.6F;

    private final SpriteSet sprites;
    private final float delay;
    private final int hotColor;
    private final int color;
    private final int endColor;

    protected BulletTrailParticle(ClientLevel level, double x, double y, double z, double xSpeed,
            TrailParticleData data, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.delay = (float) xSpeed;
        this.hasPhysics = false;
        this.quadSize = data.getSize();
        this.lifetime = Math.max(5, Math.round(data.getSize() * 10.0F * LIFE) + this.random.nextInt(3));
        this.color = data.getColor();
        this.endColor = data.getEndColor();
        boolean warm = (this.color >> 16 & 255) - (this.color & 255) > 60;
        this.hotColor = TrailParticleData.mix(this.color, warm ? 0xFFF0B4 : 0xFFFFFF, HOT);
        setSprite(sprites.get(0, SPRITES - 1));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed)
            setSprite(this.sprites.get(Math.min(SPRITES - 1, this.age * SPRITES / this.lifetime), SPRITES - 1));
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        if (this.age == 0 && partialTick < this.delay)
            return;
        float life = Mth.clamp((this.age + partialTick - this.delay) / this.lifetime, 0.0F, 1.0F);
        int now = life < COLORED ? TrailParticleData.mix(this.hotColor, this.color, life / COLORED)
                : TrailParticleData.mix(this.color, this.endColor, Math.min(1.0F, (life - COLORED) / (ENDED - COLORED)));
        this.rCol = (now >> 16 & 255) / 255.0F;
        this.gCol = (now >> 8 & 255) / 255.0F;
        this.bCol = (now & 255) / 255.0F;
        super.render(buffer, camera, partialTick);
    }

    @Override
    public float getQuadSize(float partialTick) {
        return this.quadSize * (1.0F - 0.45F * Mth.clamp((this.age + partialTick) / this.lifetime, 0.0F, 1.0F));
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
