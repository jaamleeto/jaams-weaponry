package net.jaams.weaponry.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.Deque;
import net.jaams.weaponry.configuration.client.ProjectileClientConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SurfaceParticle extends TextureSheetParticle {
    public static class MarkProvider implements ParticleProvider<SurfaceParticleData> {
        private final SpriteSet sprites;

        public MarkProvider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SurfaceParticleData data, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed) {
            int seconds = ProjectileClientConfig.BULLET_MARK_SECONDS.get();
            if (seconds <= 0)
                return null;
            SurfaceParticle mark = new SurfaceParticle(level, x, y, z, data, this.sprites, true, seconds * 20);
            if (!MARKS.isEmpty() && MARKS.peekLast().level != level)
                MARKS.clear();
            MARKS.addLast(mark);
            while (MARKS.size() > ProjectileClientConfig.BULLET_MARK_LIMIT.get() || !MARKS.peekFirst().isAlive())
                MARKS.removeFirst().remove();
            return mark;
        }
    }

    public static class WaveProvider implements ParticleProvider<SurfaceParticleData> {
        private final SpriteSet sprites;

        public WaveProvider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SurfaceParticleData data, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed) {
            return new SurfaceParticle(level, x, y, z, data, this.sprites, false, WAVE_LIFE);
        }
    }

    private static final Deque<SurfaceParticle> MARKS = new ArrayDeque<>();
    private static final int WAVE_FRAMES = 6;
    private static final int WAVE_LIFE = 7;
    private static final int CHECK_TICKS = 5;
    private static int layer = 0;

    private final SpriteSet sprites;
    private final boolean mark;
    private final Direction face;
    private final BlockPos block;
    private final BlockState state;
    private final int turns;
    private final float strength;

    protected SurfaceParticle(ClientLevel level, double x, double y, double z, SurfaceParticleData data,
            SpriteSet sprites, boolean mark, int lifetime) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.mark = mark;
        this.face = data.getFace();
        this.quadSize = data.getSize();
        this.lifetime = lifetime;
        this.hasPhysics = false;
        this.xd = 0.0D;
        this.yd = 0.0D;
        this.zd = 0.0D;
        Vec3 normal = Vec3.atLowerCornerOf(this.face.getNormal());
        this.block = BlockPos.containing(new Vec3(x, y, z).subtract(normal.scale(0.01D)));
        this.state = level.getBlockState(this.block);
        layer = (layer + 1) % 16;
        double height = (mark ? 0.003D : 0.012D) + layer * 0.0004D;
        Vec3 place = mark ? onPixels(new Vec3(x, y, z)) : new Vec3(x, y, z);
        this.setPos(place.x + normal.x * height, place.y + normal.y * height, place.z + normal.z * height);
        this.setSize(this.quadSize * 2.0F, this.quadSize * 2.0F);
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (mark) {
            this.turns = this.random.nextInt(4);
            this.strength = 0.85F + this.random.nextFloat() * 0.15F;
            this.pickSprite(sprites);
        } else {
            this.turns = 0;
            this.strength = 1.0F;
            this.rCol = Mth.lerp(0.45F, (data.getColor() >> 16 & 255) / 255.0F, 1.0F);
            this.gCol = Mth.lerp(0.45F, (data.getColor() >> 8 & 255) / 255.0F, 1.0F);
            this.bCol = Mth.lerp(0.45F, (data.getColor() & 255) / 255.0F, 1.0F);
            this.setSprite(sprites.get(0, WAVE_FRAMES - 1));
        }
        this.alpha = this.strength;
    }

    private Vec3 onPixels(Vec3 point) {
        VoxelShape shape = this.state.getShape(this.level, this.block);
        AABB box = shape.isEmpty() ? new AABB(this.block) : shape.bounds().move(this.block);
        Direction.Axis axis = this.face.getAxis();
        return new Vec3(axis == Direction.Axis.X ? point.x : onPixels(point.x, box.minX, box.maxX),
                axis == Direction.Axis.Y ? point.y : onPixels(point.y, box.minY, box.maxY),
                axis == Direction.Axis.Z ? point.z : onPixels(point.z, box.minZ, box.maxZ));
    }

    private double onPixels(double value, double min, double max) {
        double pixel = Math.round(value * 16.0D) / 16.0D;
        return max - min < this.quadSize * 2.0D ? (min + max) * 0.5D
                : Mth.clamp(pixel, min + this.quadSize, max - this.quadSize);
    }

    @Override
    public void tick() {
        if (this.age++ >= this.lifetime || this.mark && this.age % CHECK_TICKS == 0
                && this.level.getBlockState(this.block) != this.state) {
            this.remove();
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        float progress = Mth.clamp((this.age + partialTick) / this.lifetime, 0.0F, 1.0F);
        if (this.mark) {
            this.alpha = this.strength * Math.min(1.0F, (1.0F - progress) * 4.0F);
        } else {
            int frame = Math.min(WAVE_FRAMES - 1, (int) (progress * WAVE_FRAMES));
            this.setSprite(this.sprites.get(frame, WAVE_FRAMES - 1));
            this.alpha = 1.0F - progress * progress * 0.7F;
        }
        Vec3 eye = camera.getPosition();
        float x = (float) (this.x - eye.x);
        float y = (float) (this.y - eye.y);
        float z = (float) (this.z - eye.z);
        int light = this.getLightColor(partialTick);
        float[] u = { this.getU0(), this.getU0(), this.getU1(), this.getU1() };
        float[] v = { this.getV0(), this.getV1(), this.getV1(), this.getV0() };
        for (int i = 0; i < 8; i++) {
            int corner = i < 4 ? i : 7 - i;
            float a = corner < 2 ? -this.quadSize : this.quadSize;
            float b = corner == 0 || corner == 3 ? this.quadSize : -this.quadSize;
            int at = (corner + this.turns) % 4;
            float px = this.face.getAxis() == Direction.Axis.X ? x : x + a;
            float py = this.face.getAxis() == Direction.Axis.Y ? y : y + b;
            float pz = switch (this.face.getAxis()) {
                case X -> z + a;
                case Y -> z + b;
                case Z -> z;
            };
            buffer.vertex(px, py, pz).uv(u[at], v[at]).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(light)
                    .endVertex();
        }
    }

    @Override
    public int getLightColor(float partialTick) {
        return this.mark ? LevelRenderer.getLightColor(this.level, this.block.relative(this.face)) : 15728880;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
