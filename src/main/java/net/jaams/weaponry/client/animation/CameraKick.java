package net.jaams.weaponry.client.animation;

import java.util.ArrayList;
import java.util.List;

public final class CameraKick {
    private static final float RISE = 0.07F;
    private static final float RECOVER = 0.45F;
    private static final float SHAKE_TIME = 0.55F;

    private record Aim(long start, float pitch, float yaw, float recovery) {
    }

    private record Shake(long start, float pitch, float roll, float fov) {
    }

    private final List<Aim> aims = new ArrayList<>();
    private final List<Shake> shakes = new ArrayList<>();
    private float lastPitch, lastYaw;
    public float turnPitch, turnYaw;
    public float pitch, roll, fov;

    public void addAim(float pitch, float yaw, float recovery, long nanos) {
        this.aims.add(new Aim(nanos, pitch, yaw, recovery));
    }

    public void addShake(float pitch, float roll, float fov, long nanos) {
        this.shakes.add(new Shake(nanos, pitch, roll, fov));
    }

    public void clear() {
        this.aims.clear();
        this.shakes.clear();
        this.lastPitch = this.lastYaw = this.turnPitch = this.turnYaw = this.pitch = this.roll = this.fov = 0.0F;
    }

    public void update(long nanos) {
        float aimPitch = 0.0F;
        float aimYaw = 0.0F;
        float donePitch = 0.0F;
        float doneYaw = 0.0F;
        for (Aim aim : this.aims) {
            float t = seconds(aim.start, nanos);
            float amount = climb(t, aim.recovery);
            aimPitch += aim.pitch * amount;
            aimYaw += aim.yaw * amount;
            if (t >= RISE + RECOVER) {
                donePitch += aim.pitch * amount;
                doneYaw += aim.yaw * amount;
            }
        }
        this.turnPitch = aimPitch - this.lastPitch;
        this.turnYaw = aimYaw - this.lastYaw;
        this.aims.removeIf(aim -> seconds(aim.start, nanos) >= RISE + RECOVER);
        this.lastPitch = aimPitch - donePitch;
        this.lastYaw = aimYaw - doneYaw;

        this.pitch = this.roll = this.fov = 0.0F;
        for (Shake shake : this.shakes) {
            float t = seconds(shake.start, nanos);
            if (t >= SHAKE_TIME)
                continue;
            float in = Math.min(1.0F, t / 0.03F);
            float fade = (float) Math.exp(-t * 8.0F) * (1.0F - t / SHAKE_TIME) * in;
            this.pitch += shake.pitch * fade * (float) Math.cos(t * 26.0F);
            this.roll += shake.roll * fade * (float) Math.cos(t * 19.0F);
            this.fov += shake.fov * fade;
        }
        this.shakes.removeIf(shake -> seconds(shake.start, nanos) >= SHAKE_TIME);
    }

    private static float climb(float t, float recovery) {
        if (t < RISE) {
            float x = 1.0F - t / RISE;
            return 1.0F - x * x;
        }
        return 1.0F - recovery * GunAnimation.smooth((t - RISE) / RECOVER);
    }

    private static float seconds(long start, long nanos) {
        return Math.max(0L, nanos - start) / 1.0E9F;
    }
}
