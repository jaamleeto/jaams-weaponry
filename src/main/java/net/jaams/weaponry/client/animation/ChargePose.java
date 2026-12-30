package net.jaams.weaponry.client.animation;

import java.util.List;
import java.util.Locale;

public final class ChargePose {
    public static final List<String> POSES = List.of("SPEAR", "KNIFE", "STAR", "GIANT_STAR", "RING", "BOOMERANG", "AXE", "SIDE", "STONE",
            "SHARD", "SLINGSHOT",
            "BOW", "SHORT_BOW", "LONG_BOW", "COMPOUND_BOW", "ROYAL_BOW", "CROSSBOW", "HEAVY_CROSSBOW", "ROYAL_CROSSBOW",
            "STAKE_CROSSBOW", "NONE");

    public static final float THROW_TICKS = 5.0F;
    public static final float RELEASE_TICKS = 1.4F;

    public static final class Settings {
        public String pose;
        public float[] hand = {0.36F, -0.17F, -0.76F};
        public float[] arm = {-0.05F, 0.80F, -0.60F};
        public float[] point = {-0.10F, 0.90F, -0.42F};
        public float[] flat = {1.0F, 0.0F, 0.0F};
        public float[] fromPoint;
        public float[] pull = {0.10F, 0.09F, 0.16F};
        public float[] throwHand = {0.06F, -0.24F, -0.98F};
        public float[] throwArm = {-0.20F, 0.22F, -1.0F};
        public float[] throwPoint = {-0.10F, 0.10F, -1.0F};
        public float slide;
        public float depth = WeaponGrip.DEPTH;
        public float along;
        public boolean wing;
        public boolean down;
        public float shake;
        public float ticks = 12.0F;

        public float[] grip;
        public float[] string;
        public float[] stages = {0.58F, 1.0F};
        public float[] pullArm = {0.52F, 0.30F, -0.80F};
        public float size = 1.0F;
        public float[] pullPlace = {0.0F, -0.09F};
        public boolean pullOver;
        public float weight;
        public int pulls = 1;
        public float[] helpHand;

        private Settings(String pose) {
            this.pose = pose;
        }
    }

    public static final class Frame {
        public final float[] hand = new float[3];
        public final float[] arm = new float[3];
        public final float[] point = new float[3];
        public float charge;
        public float string;
    }

    private ChargePose() {
    }

    public static String name(String pose) {
        String name = pose == null ? "" : pose.trim().toUpperCase(Locale.ROOT);
        return POSES.contains(name) ? name : null;
    }

    public static Settings preset(String pose) {
        Settings s = new Settings(pose);
        switch (pose) {
            case "SPEAR" -> {
                s.hand = v(0.36F, -0.07F, -1.00F);
                s.arm = v(-0.02F, 0.86F, -0.50F);
                s.point = v(-0.30F, 0.06F, -1.0F);
                s.pull = v(0.08F, 0.07F, 0.36F);
                s.throwHand = v(0.12F, -0.16F, -1.05F);
                s.throwPoint = v(-0.12F, -0.04F, -1.0F);
                s.along = WeaponGrip.SHAFT;
            }
            case "KNIFE" -> {
                s.hand = v(0.30F, -0.24F, -0.72F);
                s.arm = v(0.02F, 0.80F, -0.58F);
                s.point = v(-0.40F, 0.16F, -1.0F);
                s.flat = v(0.75F, -0.24F, -0.35F);
                s.throwHand = v(0.10F, -0.20F, -1.02F);
                s.throwPoint = v(-0.12F, 0.06F, -1.0F);
                s.depth = 0.10F;
            }
            case "SHARD" -> {
                s.hand = v(0.23F, -0.25F, -0.86F);
                s.arm = v(0.02F, 0.80F, -0.58F);
                s.point = v(-0.40F, 0.16F, -1.0F);
                s.flat = v(0.75F, -0.24F, -0.35F);
                s.pull = v(0.17F, 0.10F, 0.30F);
                s.fromPoint = v(-0.30F, 0.08F, -1.0F);
                s.throwHand = v(0.10F, -0.20F, -1.02F);
                s.throwPoint = v(-0.12F, 0.06F, -1.0F);
                s.down = true;
                s.depth = -0.03F;
            }
            case "STAR" -> {
                s.hand = v(0.27F, -0.19F, -0.84F);
                s.arm = v(-0.10F, 0.74F, -0.66F);
                s.point = v(-0.12F, 0.86F, -0.50F);
                s.flat = v(-0.80F, 0.0F, 0.60F);
                s.pull = v(0.10F, 0.09F, 0.16F);
                s.depth = -0.06F;
                s.throwHand = v(0.08F, -0.26F, -1.02F);
                s.throwArm = v(-0.16F, 0.16F, -1.0F);
                s.throwPoint = v(-0.06F, 0.04F, -1.0F);
            }
            case "GIANT_STAR" -> {
                s.hand = v(0.28F, -0.38F, -1.22F);
                s.arm = v(0.0F, 0.90F, -0.40F);
                s.point = v(0.24F, 0.85F, 0.50F);
                s.flat = v(1.0F, 0.0F, -0.65F);
                s.pull = v(0.05F, 0.08F, 0.16F);
                s.throwHand = v(0.08F, -0.26F, -1.02F);
                s.throwPoint = v(-0.12F, 0.02F, -1.0F);
                s.depth = 0.29F;
            }
            case "RING", "BOOMERANG" -> {
                s.hand = v(0.05F, -0.27F, -0.72F);
                s.arm = v(-0.86F, 0.28F, -0.60F);
                s.point = v(-0.55F, 0.16F, -0.80F);
                s.flat = v(0.10F, 1.0F, 0.62F);
                s.pull = v(-0.12F, 0.04F, 0.14F);
                s.depth = 0.06F;
                if (pose.equals("BOOMERANG")) {
                    s.hand = v(0.13F, -0.30F, -0.86F);
                    s.point = v(-0.75F, 0.45F, -0.45F);
                    s.flat = v(0.10F, 0.60F, 1.0F);
                    s.wing = true;
                }
                s.throwHand = v(0.34F, -0.20F, -0.98F);
                s.throwArm = v(0.10F, 0.20F, -1.0F);
                s.throwPoint = v(0.35F, 0.05F, -1.0F);
            }
            case "AXE" -> {
                s.hand = v(0.28F, -0.40F, -1.18F);
                s.arm = v(0.0F, 0.90F, -0.40F);
                s.point = v(0.24F, 0.85F, 0.50F);
                s.flat = v(1.0F, 0.0F, -0.35F);
                s.pull = v(0.05F, 0.08F, 0.16F);
                s.throwHand = v(0.08F, -0.26F, -1.02F);
                s.throwPoint = v(-0.12F, 0.02F, -1.0F);
                s.depth = 0.13F;
            }
            case "SIDE" -> {
                s.hand = v(0.34F, -0.27F, -0.82F);
                s.arm = v(0.18F, 0.72F, -0.66F);
                s.point = v(-0.50F, 0.80F, -0.30F);
                s.flat = v(0.50F, 0.35F, 0.80F);
                s.pull = v(0.10F, 0.09F, 0.16F);
                s.throwPoint = v(-0.80F, 0.20F, -0.60F);
            }
            case "SLINGSHOT" -> {
                s.hand = v(0.07F, -0.72F, -1.00F);
                s.arm = v(-0.22F, 0.60F, -0.78F);
                s.point = v(-0.05F, 1.0F, -0.12F);
                s.flat = v(-0.10F, 0.0F, 1.0F);
                s.pull = v(-0.03F, 0.10F, 0.05F);
                s.throwHand = v(0.08F, -0.66F, -1.06F);
                s.throwArm = v(-0.22F, 0.54F, -0.82F);
                s.throwPoint = v(-0.04F, 0.92F, -0.42F);
                s.helpHand = v(-0.11F, 0.04F, 0.05F);
                s.pullArm = v(0.62F, 0.45F, -0.66F);
                s.ticks = 20.0F;
            }
            case "BOW" -> {
                bow(s, 25.0F, v(0.42F, 1.0F, 0.0F), 6.6F, 9.25F, 10.25F, 10.50F);
                s.stages = new float[] {0.65F, 0.9F};
                s.hand = v(0.24F, -0.28F, -1.16F);
                s.arm = v(-0.24F, 0.26F, -0.94F);
                s.point = v(-0.13F, 0.05F, -1.0F);
                s.pull = v(-0.03F, 0.15F, 0.03F);
                s.pullArm = v(0.72F, 0.42F, -0.55F);
                s.size = 0.80F;
            }
            case "SHORT_BOW" -> {
                bow(s, 20.0F, v(1.0F, 0.30F, 0.0F), 6.3F, 9.50F, 10.0F, 11.0F);
                s.hand = v(0.06F, -0.27F, -0.90F);
            }
            case "LONG_BOW" -> {
                bow(s, 35.0F, v(1.0F, 0.0F, 0.0F), 7.3F, 9.25F, 10.0F, 10.50F);
                s.stages = new float[] {0.65F, 0.9F};
                s.hand = v(0.05F, -0.32F, -1.02F);
            }
            case "COMPOUND_BOW" -> {
                bow(s, 40.0F, v(0.10F, 1.0F, 0.0F), 4.0F, 10.50F, 11.0F, 11.0F);
                s.hand = v(0.20F, -0.17F, -1.12F);
                s.size = 0.90F;
                s.pulls = 2;
                s.weight = 1.0F;
                s.throwHand = v(0.20F, -0.10F, -1.15F);
                s.throwArm = s.arm;
                s.throwPoint = v(-0.02F, 0.20F, -1.0F);
            }
            case "ROYAL_BOW" -> {
                bow(s, 25.0F, v(0.90F, 1.0F, 0.0F), 5.9F, 9.50F, 10.0F, 11.0F);
                s.hand = v(0.12F, -0.40F, -1.0F);
                s.pull = v(0.0F, 0.20F, -0.02F);
            }
            case "CROSSBOW" -> crossbow(s, v(1.0F, 0.0F, 0.0F), 6.0F, 10.50F, 11.50F, 12.50F);
            case "HEAVY_CROSSBOW" -> {
                crossbow(s, v(1.0F, 0.0F, 0.0F), 6.4F, 9.05F, 9.45F, 10.70F);
                s.hand = v(0.07F, -0.17F, -0.98F);
                s.size = 0.80F;
                s.pulls = 2;
                s.weight = 1.3F;
                s.throwHand = v(0.08F, -0.27F, -0.94F);
                s.throwArm = s.arm;
                s.throwPoint = v(0.0F, 0.45F, -1.0F);
            }
            case "ROYAL_CROSSBOW" -> {
                crossbow(s, v(1.0F, 0.22F, 0.0F), 6.0F, 8.75F, 9.25F, 10.50F);
                s.hand = v(0.10F, -0.18F, -1.08F);
            }
            case "STAKE_CROSSBOW" -> {
                crossbow(s, v(1.0F, -0.16F, 0.0F), 6.2F, 9.75F, 10.75F, 12.50F);
                s.hand = v(0.06F, -0.14F, -1.06F);
                s.point = v(0.0F, 1.0F, -1.0F);
            }
            case "STONE" -> {
                s.hand = v(0.30F, -0.21F, -0.84F);
                s.pull = v(0.10F, 0.09F, 0.16F);
                s.depth = -0.05F;
                s.flat = v(0.60F, 0.0F, -1.0F);
            }
            default -> {
            }
        }
        return s;
    }

    private static void bow(Settings s, float ticks, float[] limb, float grip, float... string) {
        s.hand = v(0.18F, -0.14F, -1.02F);
        s.arm = v(-0.50F, 0.50F, -0.70F);
        s.point = v(-0.02F, 0.03F, -1.0F);
        s.flat = limb;
        s.pull = v(0.0F, 0.02F, -0.02F);
        s.throwHand = null;
        s.ticks = ticks;
        s.grip = new float[] {grip, grip};
        s.string = string;
        s.pullArm = v(0.24F, 0.40F, -0.88F);
    }

    private static void crossbow(Settings s, float[] limb, float grip, float... string) {
        bow(s, 25.0F, limb, grip, string);
        s.hand = v(0.07F, -0.20F, -1.10F);
        s.point = v(0.0F, 0.80F, -1.0F);
        s.pull = v(0.0F, 0.0F, 0.02F);
        s.arm = v(-0.62F, 0.42F, -0.66F);
        s.pullOver = true;
        s.pullPlace = new float[] {0.01F, 0.0F};
        s.pullArm = v(0.26F, 0.50F, -0.83F);
    }

    private static float[] v(float x, float y, float z) {
        return new float[] {x, y, z};
    }

    public static Frame sample(Settings s, float held, float released, float time) {
        Frame f = new Frame();
        float part = Math.max(0.0F, Math.min(1.0F, held / Math.max(1.0F, s.ticks)));
        int done = s.pulls > 1 && part >= s.stages[0] ? 1 : 0;
        float pull = s.pulls < 2 ? part
                : done == 0 ? part / s.stages[0] : (part - s.stages[0]) / Math.max(0.01F, 1.0F - s.stages[0]);
        if (s.string != null)
            f.string = string(s, part);
        f.charge = (done + smooth((float) Math.pow(pull, 1.0D + 0.7D * s.weight))) / Math.min(2, s.pulls);
        float effort = s.weight * (float) Math.sin(Math.PI * pull);
        float throwing = s.throwHand == null || released < 0.0F ? 0.0F : released / THROW_TICKS;
        throwing = 1.0F - (float) Math.pow(1.0F - Math.min(1.0F, throwing), 3.0D);
        float tremble = 0.004F * s.shake * smooth((part - 0.6F) / 0.4F) * (1.0F - throwing);
        for (int i = 0; i < 3; i++) {
            float wave = (float) Math.sin(time * (2.1F + 0.6F * i) + i);
            f.hand[i] = s.hand[i] + s.pull[i] * f.charge + tremble * wave;
            f.arm[i] = s.arm[i];
            f.point[i] = s.fromPoint == null ? s.point[i]
                    : s.fromPoint[i] + (s.point[i] - s.fromPoint[i]) * f.charge;
            if (i == 1) {
                f.hand[1] -= 0.055F * effort + 0.05F * s.weight * (1.0F - f.charge);
                f.point[1] -= 0.10F * effort;
            } else if (i == 2) {
                f.hand[2] += 0.05F * effort;
            }
            if (throwing > 0.0F) {
                f.hand[i] += (s.throwHand[i] - f.hand[i]) * throwing;
                f.arm[i] += (s.throwArm[i] - f.arm[i]) * throwing;
                f.point[i] += (s.throwPoint[i] - f.point[i]) * throwing;
            }
        }
        return f;
    }

    private static float string(Settings s, float part) {
        float place = s.string[0];
        float from = 0.0F;
        for (int i = 0; i < 2; i++) {
            float to = s.stages[i];
            float gone = Math.max(0.0F, Math.min(1.0F, (part - from) / Math.max(0.01F, to - from)));
            place += (s.string[i + 1] - s.string[i]) * (s.pulls > 1 ? smooth(gone) : gone);
            from = to;
        }
        return (place - s.grip[0]) * 1.414F;
    }

    public static float flat(float x, float z) {
        float angle = (float) Math.atan2(x, z);
        float quarter = (float) Math.PI / 2.0F;
        return angle - Math.round(angle / quarter) * quarter;
    }

    private static final float ARM_INSIDE = 1.25F / 16.0F;
    private static final float ARM_OUTSIDE = 3.25F / 16.0F;
    private static final float ARM_TOP = 2.25F / 16.0F;
    private static final float ARM_BOTTOM = -10.25F / 16.0F;
    private static final float ARM_DEPTH = 2.25F / 16.0F;

    public static float clearance(float[] axes, float[] shoulder, float[] way, float side) {
        float across = side * (axes[0] * way[0] + axes[1] * way[1] + axes[2] * way[2]);
        float along = axes[3] * way[0] + axes[4] * way[1] + axes[5] * way[2];
        float deep = axes[6] * way[0] + axes[7] * way[1] + axes[8] * way[2];
        float nearest = Math.min(-ARM_INSIDE * across, ARM_OUTSIDE * across)
                + Math.min(ARM_TOP * along, ARM_BOTTOM * along) - ARM_DEPTH * Math.abs(deep);
        return -nearest - (shoulder[0] * way[0] + shoulder[1] * way[1] + shoulder[2] * way[2]);
    }

    public static float recoil(float ticks) {
        return 0.09F * smooth(ticks / 2.5F);
    }

    public static float smooth(float t) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        return t * t * (3.0F - 2.0F * t);
    }
}
