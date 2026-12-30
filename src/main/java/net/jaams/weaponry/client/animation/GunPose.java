package net.jaams.weaponry.client.animation;

public final class GunPose {
    private static final float ALMOST_ZERO = 0.001F;
    private static final float MAX_STEP = 0.05F;
    private static final float FORGET_AFTER = 0.5F;
    private static final float ANGLE_RATE = 12.0F;

    public float aim;
    public float free;
    public float follow;
    private final float[] angles = new float[11];
    private long lastNanos;
    private boolean started;

    public void update(GunAnimation.Settings target, float aimGoal, boolean freeHand, float aimRate, boolean blend,
            long nanos) {
        float elapsed = this.started ? Math.max(0L, nanos - this.lastNanos) / 1.0E9F : Float.MAX_VALUE;
        this.started = true;
        this.lastNanos = nanos;
        float goal = target == null ? 0.0F : aimGoal;
        if (!blend || elapsed > FORGET_AFTER) {
            this.aim = goal;
            snap(target, freeHand);
            return;
        }
        if (this.aim <= ALMOST_ZERO)
            snap(target, freeHand);
        float step = Math.min(elapsed, MAX_STEP);
        this.aim = approach(this.aim, goal, aimRate, step);
        if (target == null)
            return;
        this.free = approach(this.free, freeHand && target.movesFreeHand ? 1.0F : 0.0F, ANGLE_RATE, step);
        this.follow = approach(this.follow, target.twoHanded ? 1.0F : 0.0F, ANGLE_RATE, step);
        float[] goals = anglesOf(target);
        for (int i = 0; i < goals.length; i++)
            this.angles[i] = approach(this.angles[i], goals[i], ANGLE_RATE, step);
    }

    public void reset() {
        this.aim = 0.0F;
        this.started = false;
    }

    public GunAnimation.Settings apply(GunAnimation.Settings target) {
        GunAnimation.Settings s = target.copy();
        s.main(this.angles[0], this.angles[1], this.angles[2]);
        s.off(this.angles[3], this.angles[4], this.angles[5], target.twoHanded);
        s.bodyYaw = this.angles[6];
        s.gunPitch = this.angles[7];
        s.gunRoll = this.angles[8];
        s.restX = this.angles[9];
        s.restY = this.angles[10];
        return s;
    }

    private void snap(GunAnimation.Settings target, boolean freeHand) {
        if (target == null)
            return;
        this.free = freeHand && target.movesFreeHand ? 1.0F : 0.0F;
        this.follow = target.twoHanded ? 1.0F : 0.0F;
        System.arraycopy(anglesOf(target), 0, this.angles, 0, this.angles.length);
    }

    private static float[] anglesOf(GunAnimation.Settings s) {
        return new float[] {s.mainX, s.mainY, s.mainZ, s.offX, s.offY, s.offZ, s.bodyYaw, s.gunPitch,
                s.gunRoll, s.restX, s.restY};
    }

    public static float approach(float value, float goal, float rate, float seconds) {
        if (Math.abs(goal - value) < ALMOST_ZERO)
            return goal;
        return value + (goal - value) * (1.0F - (float) Math.exp(-seconds * rate));
    }
}
