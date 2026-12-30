package net.jaams.weaponry.gun.helper;

public final class BulletMath {
    private BulletMath() {
    }

    public static double afterArmor(double damage, double armor, double toughness) {
        double softness = 2.0 + toughness / 4.0;
        double effective = Math.max(armor * 0.2, Math.min(20.0, armor - damage / softness));
        return damage * (1.0 - effective / 25.0);
    }

    public static double ignoreArmor(double damage, double armor, double toughness, double ignored) {
        if (damage <= 0.0 || armor <= 0.0 || ignored <= 0.0) {
            return damage;
        }
        double wanted = afterArmor(damage, armor * (1.0 - Math.min(1.0, ignored)), toughness);
        double low = damage;
        double high = damage * 6.0;
        for (int i = 0; i < 30; i++) {
            double middle = (low + high) * 0.5;
            if (afterArmor(middle, armor, toughness) < wanted) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return high;
    }

    public static double pierceFalloff(int pierced, double loss) {
        return Math.max(0.25, Math.pow(1.0 - loss, Math.max(0, pierced)));
    }

    public static double grazingAngle(double[] direction, double[] normal) {
        return Math.toDegrees(Math.asin(Math.min(1.0, Math.abs(dot(direction, normal)))));
    }

    public static double[] reflect(double[] motion, double[] normal) {
        double k = 2.0 * dot(motion, normal);
        return new double[] { motion[0] - k * normal[0], motion[1] - k * normal[1], motion[2] - k * normal[2] };
    }

    public static double[] turn(double[] from, double[] to, double maxRadians) {
        double angle = Math.acos(Math.max(-1.0, Math.min(1.0, dot(from, to))));
        if (angle <= maxRadians) {
            return to.clone();
        }
        double sin = Math.sin(angle);
        double[] goal = to;
        if (sin < 1.0E-4) {
            goal = Math.abs(from[1]) > 0.99 ? new double[] { 1.0, 0.0, 0.0 }
                    : normalize(new double[] { -from[2], 0.0, from[0] });
            angle = Math.PI / 2.0;
            sin = 1.0;
        }
        double a = Math.sin(angle - maxRadians) / sin;
        double b = Math.sin(maxRadians) / sin;
        return normalize(new double[] { from[0] * a + goal[0] * b, from[1] * a + goal[1] * b,
                from[2] * a + goal[2] * b });
    }

    public static double turnLimit(double degreesPerTick, double speed, double distance) {
        double base = Math.toRadians(degreesPerTick);
        return Math.max(base, Math.min(Math.PI, base * 2.5 * speed / Math.max(0.1, distance)));
    }

    public static double breakSpeed(double hardness, double penetration) {
        return hardness < 0.0 ? Double.MAX_VALUE
                : (0.9 + 1.4 * Math.min(1.5, hardness)) / Math.max(0.05, penetration);
    }

    public static double keptAfterBreaking(double hardness, double penetration) {
        double lost = (0.12 + 0.2 * Math.max(0.0, Math.min(1.5, hardness))) / Math.max(0.05, penetration);
        return 1.0 - Math.min(0.6, lost);
    }

    public static double keptThroughLeaves(double penetration) {
        return 1.0 - Math.min(0.3, 0.04 / Math.max(0.05, penetration));
    }

    public static double[] closestApproach(double[] offset, double[] motion) {
        double speed = dot(motion, motion);
        double time = speed < 1.0E-9 ? 0.0 : Math.max(0.0, Math.min(1.0, -dot(offset, motion) / speed));
        double[] apart = { offset[0] + motion[0] * time, offset[1] + motion[1] * time, offset[2] + motion[2] * time };
        return new double[] { time, Math.sqrt(dot(apart, apart)) };
    }

    public static double[] collide(double[] motion, double mass, double[] other, double otherMass, double[] normal) {
        double[] closing = { motion[0] - other[0], motion[1] - other[1], motion[2] - other[2] };
        double push = Math.abs(dot(closing, normal)) * 2.0 * otherMass / (mass + otherMass);
        return new double[] { motion[0] + push * normal[0], motion[1] + push * normal[1],
                motion[2] + push * normal[2] };
    }

    public static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    public static double[] normalize(double[] v) {
        double length = Math.sqrt(dot(v, v));
        return length < 1.0E-9 ? new double[] { 0.0, 0.0, 0.0 }
                : new double[] { v[0] / length, v[1] / length, v[2] / length };
    }
}
