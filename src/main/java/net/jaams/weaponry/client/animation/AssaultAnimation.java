package net.jaams.weaponry.client.animation;

import net.jaams.weaponry.client.animation.GunAnimation.Frame;
import net.jaams.weaponry.client.animation.GunAnimation.Key;

public final class AssaultAnimation {
    public static final float SLASH_TICKS = 14.0F;
    public static final float THRUST_TICKS = 12.0F;
    private static final float ENTER = 1.0F;
    private static final float LEAVE = 4.0F;

    public static final class Settings {
        public final boolean slash;
        public float duration;
        public float power = 1.0F;
        public float viewPower = 1.0F;
        public float cameraKick = 1.2F, cameraRoll = 1.5F, fovKick = 0.035F;
        public boolean chargePose = true;
        public Key[] keys;

        public Settings(boolean slash) {
            this.slash = slash;
        }

        public float length() {
            if (duration > 0)
                return duration;
            return slash ? SLASH_TICKS : THRUST_TICKS;
        }
    }

    private static final int TIME = 0, EASE = 1, MAIN = 2, BODY = 5, LEAN = 6, WRIST = 7, SWAY = 8, TWIST = 9, VIEW = 10,
            VIEW_TILT = 13, VIEW_YAW = 14, VIEW_PITCH = 15, VIEW_ROLL = 16;
    private static final float S = 0, OUT = 1, IN = 2;

    private static final float[][] SLASH = {
        {0.00F, S,   -58, -44, 0,    -9, 1,     -30, 0, 0,     -0.26F, 0.06F, 0.02F,   0, 46, -38, 0},
        {0.10F, IN,  -60, -52, 0,    -12, 2,    -34, 0, 0,     -0.32F, 0.06F, 0.05F,   0, 58, -42, 0},
        {0.30F, OUT, -74, 44, 0,     10, 5,     -58, 0, 0,     0.02F, 0.12F, -0.18F,   -6, -44, -64, 40},
        {0.58F, S,   -68, 50, 0,     10, 4,     -56, 0, 0,     0.08F, 0.08F, -0.12F,   -6, -54, -60, 40},
        {1.00F, S,   -14, 6, 0,      0, 0,      0, 0, 0,       0, 0, 0,   0, 0, 0, 0},
    };
    private static final float[][] THRUST = {
        {0.00F, S,   16, 16, 0,      8, 0,      -6, 0, 0,      0.02F, 0.10F, 0.14F,   0, 6, -72, 0},
        {0.12F, IN,  24, 18, 0,      11, -1,    -8, 0, 0,      0.04F, 0.10F, 0.26F,   0, 6, -74, 0},
        {0.32F, OUT, -86, -8, 0,     -13, 8,    -82, 0, 0,     -0.22F, 0.15F, -0.46F,   0, 8, -76, 0},
        {0.56F, S,   -84, -8, 0,     -13, 7,    -80, 0, 0,     -0.22F, 0.14F, -0.40F,   0, 8, -75, 0},
        {1.00F, S,   -14, 0, 0,      0, 0,      0, 0, 0,       0, 0, 0,   0, 0, 0, 0},
    };

    private AssaultAnimation() {
    }

    public static float weight(float ticks, float length) {
        if (ticks < 0.0F || ticks >= length)
            return 0.0F;
        return Math.min(GunAnimation.smooth(ticks / ENTER), GunAnimation.smooth((length - ticks) / LEAVE));
    }

    public static Frame sample(Settings s, float ticks, float length) {
        Frame f = new Frame();
        float[][] rows = s.slash ? SLASH : THRUST;
        float u = length <= 0 ? 0.0F : Math.max(0.0F, Math.min(1.0F, ticks / length));
        int next = 1;
        while (next < rows.length - 1 && rows[next][TIME] <= u)
            next++;
        float[] a = rows[next - 1];
        float[] b = rows[next];
        float part = ease(b[EASE], Math.min(1.0F, (u - a[TIME]) / (b[TIME] - a[TIME])));
        float[] v = new float[a.length];
        for (int i = MAIN; i < v.length; i++)
            v[i] = a[i] + (b[i] - a[i]) * part;

        f.mainX = v[MAIN];
        f.mainY = v[MAIN + 1];
        f.mainZ = v[MAIN + 2];
        f.bodyYaw = v[BODY] * s.power;
        f.lean = v[LEAN] * s.power;
        f.headPitch = -f.lean * 0.3F;
        f.itemZ = v[SWAY];
        f.itemPitch = v[WRIST];
        f.itemRoll = v[TWIST];
        f.viewX = v[VIEW] * s.viewPower;
        f.viewY = v[VIEW + 1] * s.viewPower;
        f.viewZ = v[VIEW + 2] * s.viewPower;
        f.viewTilt = v[VIEW_TILT];
        f.viewYaw = v[VIEW_YAW];
        f.viewPitch = v[VIEW_PITCH];
        f.viewRoll = v[VIEW_ROLL];
        if (s.keys != null && ticks > 0.0F)
            GunAnimation.addKeys(f, s.keys, u);
        return f;
    }

    private static float ease(float kind, float x) {
        if (kind == OUT)
            return 1.0F - (1.0F - x) * (1.0F - x) * (1.0F - x);
        return kind == IN ? x * x : GunAnimation.smooth(x);
    }
}
