package net.jaams.weaponry.client.animation;

public final class GuardPose {
    private static final float SETTLE = 0.45F;

    public final float[] palm = new float[3];
    public final float[] arm = new float[3];
    public final float[] blade = new float[3];
    public final float[] flat = new float[3];

    private GuardPose() {
    }

    public static GuardPose sample(boolean worn, float seconds, float step, float time) {
        GuardPose p = new GuardPose();
        if (worn) {
            set(p.palm, 0.17F, -0.13F, -0.66F);
            set(p.arm, -0.30F, 0.88F, -0.40F);
            set(p.blade, -0.30F, 0.88F, -0.40F);
            set(p.flat, 1.0F, 0.0F, 0.0F);
        } else {
            set(p.palm, 0.40F, -0.33F, -0.80F);
            set(p.arm, -0.16F, 0.52F, -0.84F);
            set(p.blade, -1.0F, 0.36F, -0.12F);
            set(p.flat, 0.0F, 0.10F, 1.0F);
        }
        float part = Math.max(0.0F, Math.min(1.0F, seconds / SETTLE));
        float push = (1.0F - part) * (1.0F - part) * (float) Math.sin(Math.PI * Math.min(1.0F, part * 1.6F));
        float breath = (float) Math.sin(time * 0.09F);
        p.palm[0] += 0.008F * (float) Math.sin(step);
        p.palm[1] += 0.006F * breath - 0.010F * Math.abs((float) Math.cos(step)) + 0.05F * push;
        p.palm[2] -= 0.10F * push;
        p.blade[1] += 0.012F * breath + 0.12F * push;
        return p;
    }

    private static void set(float[] out, float x, float y, float z) {
        out[0] = x;
        out[1] = y;
        out[2] = z;
    }
}
