package net.jaams.weaponry.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.jaams.weaponry.client.animation.GunAnimation;
import net.jaams.weaponry.client.animation.GunAnimations;
import net.jaams.weaponry.compat.epicfight.EpicFightCompat;
import net.jaams.weaponry.handler.client.CameraKickHandler;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class AttachedParticle extends TextureSheetParticle {
    public static class Provider implements ParticleProvider<AttachedParticleData> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(AttachedParticleData data, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed) {
            return new AttachedParticle(level, x, y, z, data, this.sprites);
        }
    }

    private static final double HAND_FOV = 70.0D;
    private static final double MUZZLE_SIDE = 0.24D;
    private static final double MUZZLE_DOWN = 0.13D;
    private static final double WALL_MARGIN = 0.05D;
    private static final int SWEEP_LIFE = 6;

    private final AttachedParticleData data;
    private final SpriteSet sprites;
    private final boolean flash;
    private final int frames;
    private final LivingEntity owner;
    private final boolean mirrored;
    private int delay;

    protected AttachedParticle(ClientLevel level, double x, double y, double z, AttachedParticleData data,
            SpriteSet sprites) {
        super(level, x, y, z);
        this.data = data;
        this.sprites = sprites;
        AttachedParticleData.Type type = (AttachedParticleData.Type) data.getType();
        this.flash = type.isFlash();
        this.owner = data.getEntity() != AttachedParticleData.NO_ENTITY
                && level.getEntity(data.getEntity()) instanceof LivingEntity living ? living : null;
        this.frames = type.getFrames();
        this.lifetime = this.flash ? this.frames : SWEEP_LIFE;
        this.hasPhysics = false;
        this.quadSize = data.getSize();
        this.mirrored = this.owner != null ? getSide() < 0.0D : this.random.nextBoolean();
        this.delay = this.owner != null && !this.flash ? 2 : 0;
        this.rCol = (data.getColor() >> 16 & 255) / 255.0F;
        this.gCol = (data.getColor() >> 8 & 255) / 255.0F;
        this.bCol = (data.getColor() & 255) / 255.0F;
        if (!this.flash) {
            float grey = this.random.nextFloat() * 0.4F + 0.6F;
            this.rCol *= grey;
            this.gCol *= grey;
            this.bCol *= grey;
        }
        setSprite(sprites.get(0, this.frames - 1));
    }

    private InteractionHand getHand() {
        return this.data.isMainHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.delay > 0) {
            this.delay--;
        } else if (++this.age >= this.lifetime) {
            remove();
        }
        if (this.owner != null && this.owner.isRemoved())
            remove();
    }

    public boolean shouldCull() {
        return false;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        if (this.delay > 0)
            return;
        int frame = (int) ((this.age + partialTick) * this.frames / this.lifetime);
        setSprite(this.sprites.get(Mth.clamp(frame, 0, this.frames - 1), this.frames - 1));
        Vec3 eyes = camera.getPosition();
        Vec3 view = Vec3.directionFromRotation(camera.getXRot(), camera.getYRot());
        Vec3 side = Vec3.directionFromRotation(0.0F, camera.getYRot() + 90.0F);
        Vec3 up = side.cross(view);
        float size = this.quadSize;
        Vec3 center;
        if (this.owner == null) {
            center = new Vec3(this.x, this.y, this.z);
        } else if (this.owner == camera.getEntity() && !camera.isDetached()) {
            double zoom = Math.tan(CameraKickHandler.getFov() * 0.5D * Mth.DEG_TO_RAD)
                    / Math.tan(HAND_FOV * 0.5D * Mth.DEG_TO_RAD);
            double distance = this.data.getDistance();
            Vec3 offset = view.scale(distance);
            if (this.flash) {
                offset = offset.add(side.scale(getSide() * MUZZLE_SIDE * distance * zoom))
                        .add(up.scale(-MUZZLE_DOWN * distance * zoom));
            }
            double near = getFreePart(eyes, offset);
            center = eyes.add(offset.scale(near));
            size *= (float) (zoom * near);
        } else {
            center = this.flash ? getMuzzle(partialTick) : getFront(partialTick);
        }
        draw(buffer, center.subtract(eyes), side, up, size, partialTick);
    }

    private double getSide() {
        return this.data.isMainHand() == (this.owner.getMainArm() == HumanoidArm.RIGHT) ? 1.0D : -1.0D;
    }

    private double getFreePart(Vec3 eyes, Vec3 offset) {
        HitResult hit = this.level.clip(new ClipContext(eyes, eyes.add(offset), ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE, this.owner));
        if (hit.getType() == HitResult.Type.MISS)
            return 1.0D;
        double length = offset.length();
        return Mth.clamp((eyes.distanceTo(hit.getLocation()) - WALL_MARGIN) / length, 0.1D, 1.0D);
    }

    private Vec3 getMuzzle(float partialTick) {
        GunAnimation.Settings pose = GunAnimations.restingPose(this.owner, getHand());
        boolean level = EpicFightCompat.hasEpicFightModel(this.owner);
        float yaw = level ? Mth.rotLerp(partialTick, this.owner.yBodyRotO, this.owner.yBodyRot)
                : this.owner.getViewYRot(partialTick);
        Vec3 forward = Vec3.directionFromRotation(level ? 0.0F : this.owner.getViewXRot(partialTick), yaw);
        Vec3 right = Vec3.directionFromRotation(0.0F, yaw + 90.0F);
        Vec3 up = right.cross(forward);
        float[] muzzle = GunAnimation.muzzle(pose, this.data.getDistance() * 0.55F);
        double scale = this.owner.getBbHeight() / 1.8D;
        double side = EpicFightCompat.isRightArm(this.owner, getHand()) ? 1.0D : -1.0D;
        return this.owner.getPosition(partialTick).add(0.0D, this.owner.getEyeHeight() - 0.33D * scale, 0.0D)
                .add(right.scale(side * muzzle[0] * scale)).add(up.scale(-muzzle[1] * scale))
                .add(forward.scale(muzzle[2] * scale));
    }

    private Vec3 getFront(float partialTick) {
        Vec3 forward = Vec3.directionFromRotation(this.owner.getViewXRot(partialTick) * 0.6F,
                this.owner.getViewYRot(partialTick));
        return this.owner.getPosition(partialTick).add(0.0D, this.owner.getEyeHeight() - 0.35D, 0.0D)
                .add(forward.scale(this.data.getDistance()));
    }

    private void draw(VertexConsumer buffer, Vec3 center, Vec3 side, Vec3 up, float size, float partialTick) {
        Vector3f right = side.toVector3f().mul(size);
        Vector3f top = up.toVector3f().mul(size);
        float left = this.mirrored ? getU1() : getU0();
        float end = this.mirrored ? getU0() : getU1();
        int light = getLightColor(partialTick);
        corner(buffer, center, right, top, -1.0F, -1.0F, left, getV1(), light);
        corner(buffer, center, right, top, 1.0F, -1.0F, end, getV1(), light);
        corner(buffer, center, right, top, 1.0F, 1.0F, end, getV0(), light);
        corner(buffer, center, right, top, -1.0F, 1.0F, left, getV0(), light);
    }

    private void corner(VertexConsumer buffer, Vec3 center, Vector3f right, Vector3f top, float x, float y, float u,
            float v, int light) {
        buffer.vertex(center.x + right.x * x + top.x * y, center.y + right.y * x + top.y * y,
                center.z + right.z * x + top.z * y).uv(u, v).color(this.rCol, this.gCol, this.bCol, this.alpha)
                .uv2(light).endVertex();
    }

    @Override
    public int getLightColor(float partialTick) {
        return 15728880;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
