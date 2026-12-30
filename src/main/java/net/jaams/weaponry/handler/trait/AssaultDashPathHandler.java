package net.jaams.weaponry.handler.trait;

public final class AssaultDashPathHandler {
    private static final double DASHING = 0.35D;
    private static final int SLOW_TICKS = 2;
    private static final int MAX_TICKS = 16;
    private static final double TELEPORT = 16.0D;

    private final double startX, startZ;
    private final double directionX, directionZ;
    private double fromX, fromY, fromZ;
    private double x, y, z;
    private int ticks, slowTicks;
    private boolean moving, finished;

    public AssaultDashPathHandler(double x, double y, double z, double directionX, double directionZ) {
        this.startX = this.fromX = this.x = x;
        this.fromY = this.y = y;
        this.startZ = this.fromZ = this.z = z;
        this.directionX = directionX;
        this.directionZ = directionZ;
    }

    public boolean advance(double newX, double newY, double newZ) {
        if (this.finished)
            return false;
        double step = Math.sqrt(square(newX - this.x) + square(newZ - this.z));
        if (step > TELEPORT) {
            this.finished = true;
            return false;
        }
        this.fromX = this.x;
        this.fromY = this.y;
        this.fromZ = this.z;
        this.x = newX;
        this.y = newY;
        this.z = newZ;
        if (step >= DASHING) {
            this.moving = true;
            this.slowTicks = 0;
        } else if (this.moving) {
            this.slowTicks++;
        }
        this.finished = ++this.ticks >= MAX_TICKS || this.slowTicks >= SLOW_TICKS;
        return true;
    }

    public boolean isFinished() {
        return this.finished;
    }

    public double nearest(double targetX, double targetZ) {
        double lengthX = this.x - this.fromX;
        double lengthZ = this.z - this.fromZ;
        double length = square(lengthX) + square(lengthZ);
        if (length < 1.0E-8D)
            return 1.0D;
        double along = ((targetX - this.fromX) * lengthX + (targetZ - this.fromZ) * lengthZ) / length;
        return Math.max(0.0D, Math.min(1.0D, along));
    }

    public double x(double part) {
        return this.fromX + (this.x - this.fromX) * part;
    }

    public double y(double part) {
        return this.fromY + (this.y - this.fromY) * part;
    }

    public double z(double part) {
        return this.fromZ + (this.z - this.fromZ) * part;
    }

    public boolean passes(double targetX, double targetZ, double radius, double reach) {
        double ahead = (targetX - this.startX) * this.directionX + (targetZ - this.startZ) * this.directionZ;
        if (ahead < -radius)
            return false;
        double part = nearest(targetX, targetZ);
        return square(targetX - x(part)) + square(targetZ - z(part)) <= square(reach + radius);
    }

    private static double square(double value) {
        return value * value;
    }
}
