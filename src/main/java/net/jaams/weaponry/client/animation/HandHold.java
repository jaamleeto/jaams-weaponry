package net.jaams.weaponry.client.animation;

public final class HandHold {
    private static final float IN_SECONDS = 0.22F;
    private static final float OUT_SECONDS = 0.30F;
    private static final float TAKE_SECONDS = 0.14F;
    private static final float LEAVE_SECONDS = 0.30F;
    private static final float LET_GO = 0.45F;
    private static final float HURRY_SECONDS = 0.15F;

    private float pose;
    private float hold;

    public void update(boolean active, boolean hurry, float seconds) {
        if (active) {
            this.hold = Math.min(1.0F, this.hold + seconds / TAKE_SECONDS);
            this.pose = Math.min(1.0F, this.pose + seconds / IN_SECONDS);
        } else if (hurry) {
            this.hold = Math.max(0.0F, this.hold - seconds / HURRY_SECONDS);
            if (this.hold <= 0.0F)
                this.pose = 0.0F;
        } else {
            this.pose = Math.max(0.0F, this.pose - seconds / OUT_SECONDS);
            if (this.pose < LET_GO)
                this.hold = Math.max(0.0F, this.hold - seconds / LEAVE_SECONDS);
        }
    }

    public void take() {
        this.pose = 1.0F;
        this.hold = 1.0F;
    }

    public void clear() {
        this.pose = 0.0F;
        this.hold = 0.0F;
    }

    public boolean isOn() {
        return this.hold > 0.0F;
    }

    public boolean isPosed() {
        return this.pose > 0.0F;
    }

    public float pose() {
        return ease(this.pose);
    }

    public float hold() {
        return ease(this.hold);
    }

    public static float ease(float t) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        return t * t * t * (t * (t * 6.0F - 15.0F) + 10.0F);
    }
}
