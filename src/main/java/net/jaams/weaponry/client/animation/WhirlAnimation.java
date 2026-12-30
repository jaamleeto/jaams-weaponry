package net.jaams.weaponry.client.animation;

import net.jaams.weaponry.client.animation.GunAnimation.Frame;

public final class WhirlAnimation {
    public static final float SPEED = 2.55F;
    public static final float OTHER_HAND = 0.25F;
    private static final float ENTER_RATE = 14.0F;
    private static final float LEAVE_RATE = 10.0F;
    private static final float ARM = -57.3F;
    private static final float ARM_SWING = 28.6F;
    private static final float ARM_YAW = 5.7F;

    private WhirlAnimation() {
    }

    public static float blend(float value, boolean active, float seconds) {
        return GunPose.approach(value, active ? 1.0F : 0.0F, active ? ENTER_RATE : LEAVE_RATE, seconds);
    }

    public static Frame sample(float turn) {
        Frame f = new Frame();
        float angle = turn * 2.0F * (float) Math.PI;
        float arc = (float) Math.sin(angle) * 0.2F;
        f.mainX = ARM + ARM_SWING * (float) Math.sin(angle);
        f.mainY = ARM_YAW;
        f.viewY = (float) Math.abs(Math.cos(angle)) * 0.08F;
        f.viewZ = arc;
        f.viewPitch = arc * 50.0F;
        f.viewRoll = arc * 2.0F;
        return f;
    }
}
