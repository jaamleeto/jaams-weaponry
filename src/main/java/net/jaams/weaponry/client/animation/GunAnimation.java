package net.jaams.weaponry.client.animation;

import java.util.List;

public final class GunAnimation {
    public enum Action {
        NONE, COCK, FAN, BREAK, PUMP, RATTLE, BOLT, SPIN, SPIN_FORWARD, ROLL, TOSS, LEVER, FLICK;

        boolean needsFreeHand() {
            return this == FAN || this == PUMP || this == BOLT;
        }
    }

    public static final List<String> POSES = List.of("TWO_HANDED", "ONE_HANDED", "DUELIST", "SIDEWAYS", "HIP",
            "HIGH_READY", "LOW_READY", "PISTOL", "SCATTERGUN", "SHOTGUN", "REVOLVER", "PEPPERBOX", "RIFLE");

    public static final class Key {
        public float time;
        public final float[] values = new float[SIZE];

        public static final int MAIN = 0;
        public static final int OFF = 3;
        public static final int BODY = 6;
        public static final int TOSS = 7;
        public static final int VIEW_OFFSET = 8;
        public static final int VIEW_ROTATION = 11;
        public static final int SPIN = 14;
        public static final int ROLL = 15;
        static final int SIZE = 16;
    }

    public static final class Settings implements Cloneable {
        public float mainX, mainY, mainZ;
        public float offX, offY, offZ;
        public boolean twoHanded;
        public boolean movesFreeHand;
        public float oneX, oneY, oneZ;
        public float oneRecoil = 1.25F;
        public Action oneAction;
        public float bodyYaw;
        public float gunPitch, gunRoll;
        public float restX, restY;
        public String emptyPose;
        public String sprintPose;
        public float modelAngle;
        public float recoil;
        public float recoilYaw;
        public float recoilTicks;
        public float lower;
        public Action action = Action.NONE;
        public float duration;
        public float viewKick, viewRise, viewPitch;
        public float cameraKick, cameraRoll, fovKick;
        public Key[] keys;

        Settings copy() {
            try {
                return (Settings) clone();
            } catch (CloneNotSupportedException e) {
                throw new AssertionError(e);
            }
        }

        public Settings inContext(boolean freeHand, boolean loaded, boolean sprinting, boolean shooting) {
            String pose = shooting ? null : !loaded ? emptyPose : sprinting ? sprintPose : null;
            Settings s = pose == null ? this : copy().pose(pose);
            if (shooting && s.gunPitch != 0) {
                s = s.copy();
                s.gunPitch = 0;
            }
            if (freeHand)
                return s;
            s = s.copy();
            s.main(s.oneX, s.oneY, s.oneZ);
            s.bodyYaw = 0;
            s.recoil *= s.oneRecoil;
            s.recoilYaw = 0;
            s.viewPitch *= s.oneRecoil;
            if (s.oneAction != null)
                s.action = s.oneAction;
            return s;
        }

        public void setAction(Action newAction) {
            action = newAction;
            oneAction = newAction.needsFreeHand() ? Action.COCK : null;
        }

        public Settings pose(String name) {
            if (!POSES.contains(name))
                return this;
            gunPitch = 0;
            gunRoll = 0;
            restX = 0;
            restY = 0;
            switch (name) {
                case "TWO_HANDED":
                    return main(-84, -17, 0).off(-86, 34, 0, true).one(-84, -4, 0).turn(0);
                case "ONE_HANDED":
                    return main(-84, -4, 0).off(0, 0, 0, false).one(-84, -4, 0).turn(0);
                case "DUELIST":
                    rest(-0.06F, 0.02F);
                    return main(-90, 8, 0).off(0, 0, 0, false).one(-90, 8, 0).turn(0);
                case "SIDEWAYS":
                    gunRoll = 80;
                    rest(-0.08F, 0.0F);
                    return main(-88, -8, 0).off(0, 0, 0, false).one(-88, -8, 0).turn(0);
                case "HIP":
                    rest(0.05F, -0.07F);
                    return main(-26, -12, 0).off(-50, 34, 0, true).one(-22, -8, 0).turn(0);
                case "HIGH_READY":
                    gunPitch = 55;
                    rest(-0.04F, -0.02F);
                    return main(-62, -20, 0).off(-66, 36, 0, true).one(-62, -8, 0).turn(0);
                case "LOW_READY":
                    gunPitch = -38;
                    rest(-0.04F, -0.05F);
                    return main(-46, -20, 0).off(-46, 36, 0, true).one(-44, -8, 0).turn(0);
                default:
                    Settings type = preset(name);
                    return main(type.mainX, type.mainY, type.mainZ)
                            .off(type.offX, type.offY, type.offZ, type.twoHanded)
                            .one(type.oneX, type.oneY, type.oneZ).turn(type.bodyYaw);
            }
        }

        private void rest(float x, float y) {
            restX = x;
            restY = y;
        }

        private Settings turn(float yaw) {
            bodyYaw = yaw;
            return this;
        }

        Settings one(float x, float y, float z) {
            oneX = x;
            oneY = y;
            oneZ = z;
            return this;
        }

        Settings main(float x, float y, float z) {
            mainX = x;
            mainY = y;
            mainZ = z;
            return this;
        }

        Settings off(float x, float y, float z, boolean supports) {
            offX = x;
            offY = y;
            offZ = z;
            twoHanded = supports;
            movesFreeHand = supports;
            return this;
        }

        Settings body(float yaw, float modelArmPitch) {
            bodyYaw = yaw;
            modelAngle = modelArmPitch;
            return this;
        }

        Settings shot(float degrees, float yaw, float ticks, float low, Action after) {
            recoil = degrees;
            recoilYaw = yaw;
            recoilTicks = ticks;
            lower = low;
            setAction(after);
            return this;
        }

        Settings camera(float kick, float roll, float fov) {
            cameraKick = kick;
            cameraRoll = roll;
            fovKick = fov;
            return this;
        }

        public Settings scaled(float power) {
            if (power == 1.0F)
                return this;
            Settings s = copy();
            s.recoil *= power;
            s.recoilYaw *= power;
            s.lower *= power;
            s.viewKick *= power;
            s.viewRise *= power;
            s.viewPitch *= power;
            return s;
        }

        Settings view(float kick, float rise, float pitch) {
            viewKick = kick;
            viewRise = rise;
            viewPitch = pitch;
            return this;
        }
    }

    public static final class Frame {
        public float mainX, mainY, mainZ;
        public float offX, offY, offZ;
        public float bodyYaw;
        public float lean, headPitch;
        public float push;
        public float itemX, itemZ, itemPitch, itemRoll, itemX2;
        public float viewX, viewY, viewZ;
        public float viewPitch, viewYaw, viewRoll;
        public float viewTilt;
        public float spin, roll;
        public float toss;
        public float slide;
    }

    private GunAnimation() {
    }

    public static Settings preset(String type) {
        Settings s = new Settings();
        switch (type) {
            case "SCATTERGUN":
                return s.main(-84, -4, 0).off(0, 0, 0, false).body(0, -90)
                        .shot(50, 0, 13, 6, Action.BREAK).view(0.30F, 0.13F, 30)
                        .camera(4.5F, 2.5F, 0.07F).one(-84, -4, 0);
            case "SHOTGUN":
                return s.main(-52, -17, 0).off(-74, 36, 0, true).body(0, 0)
                        .shot(34, 0, 14, 5, Action.PUMP).view(0.40F, 0.11F, 24)
                        .camera(6.0F, 3.0F, 0.09F).one(-26, -10, 0);
            case "REVOLVER":
                return s.main(-84, -17, 0).off(-84, 34, 0, true).body(0, -90)
                        .shot(42, 0, 9, 4, Action.SPIN).view(0.22F, 0.13F, 34)
                        .camera(3.6F, 2.0F, 0.05F).one(-84, -4, 0);
            case "RIFLE":
                return s.main(-50, -15, 0).off(-72, 33, 0, true).body(0, 0)
                        .shot(27, 0, 11, 4, Action.BOLT).view(0.36F, 0.09F, 19)
                        .camera(5.0F, 2.0F, 0.07F).one(-24, -10, 0);
            case "PEPPERBOX":
                return s.main(-84, -19, 0).off(-84, 34, 0, true).body(0, -90)
                        .shot(52, 0, 17, 8, Action.RATTLE).view(0.28F, 0.16F, 42)
                        .camera(5.0F, 3.5F, 0.07F).one(-84, -4, 0);
            default:
                return s.main(-84, -4, 0).off(0, 0, 0, false).body(0, -90)
                        .shot(42, 0, 11, 8, Action.COCK).view(0.22F, 0.12F, 34)
                        .camera(3.2F, 2.0F, 0.05F).one(-84, -4, 0);
        }
    }

    public static Frame sample(Settings s, float ticks, float duration) {
        Frame f = new Frame();
        f.mainX = s.mainX;
        f.mainY = s.mainY;
        f.mainZ = s.mainZ;
        f.offX = s.offX;
        f.offY = s.offY;
        f.offZ = s.offZ;
        f.bodyYaw = s.bodyYaw;
        f.itemX = s.mainX;
        f.itemZ = s.mainY;
        f.itemPitch = s.gunPitch;
        f.itemRoll = s.gunRoll;
        f.itemX2 = -s.modelAngle;
        if (s.duration > 0)
            duration = Math.min(duration, s.duration);
        if (ticks < 0 || duration <= 0 || ticks >= duration)
            return f;

        float u = ticks / duration;
        float kick = kick(ticks, Math.min(s.recoilTicks, duration * 0.6F));
        float low = s.lower * bump(u, 0.15F, 1.0F);
        float support = s.twoHanded ? 1.0F : 0.25F;

        f.mainX += low - s.recoil * kick;
        f.offX += (low - s.recoil * kick) * support;
        f.bodyYaw += s.recoilYaw * kick;
        float jolt = (float) (Math.exp(-ticks / 2.2F) * Math.sin(ticks * 4.6F));
        f.mainZ += s.recoil * 0.12F * jolt;
        f.mainY += s.recoil * 0.07F * jolt;
        f.itemPitch += s.recoil * 0.3F * kick;
        f.viewRoll = s.viewPitch * 0.35F * jolt;
        f.viewX = s.viewKick * (0.12F * jolt - 0.4F * Math.max(0.0F, kick));
        f.viewZ = s.viewKick * kick;
        f.viewY = s.viewRise * kick - 0.06F * bump(u, 0.15F, 1.0F);
        f.viewPitch = s.viewPitch * kick;

        switch (s.action) {
            case COCK: {
                float turn = bump(u, 0.34F, 0.72F);
                f.mainZ += 16 * turn;
                f.mainY += 5 * turn;
                f.viewRoll += 14 * turn;
                f.viewPitch += 7 * turn;
                f.viewY -= 0.03F * turn;
                break;
            }
            case SPIN:
            case SPIN_FORWARD: {
                float end = Math.min(12.0F, duration * 0.62F);
                float turn = smooth((ticks - 1.0F) / (end - 1.0F));
                float clear = hold(ticks, 0.0F, 2.0F, end - 1.0F, end + 3.0F);
                float grab = bump(ticks, end - 1.0F, end + 4.0F);
                f.spin = s.action == Action.SPIN ? 360 * turn : -360 * turn;
                f.mainX += 5 * grab;
                f.mainY -= 3 * clear;
                f.offX += 26 * clear;
                f.offY -= 22 * clear;
                f.viewY += 0.05F * clear - 0.03F * grab;
                f.viewX -= 0.05F * clear;
                f.viewZ -= 0.08F * clear;
                f.viewPitch -= 5 * grab;
                break;
            }
            case ROLL: {
                float end = Math.min(12.0F, duration * 0.62F);
                float clear = hold(ticks, 0.0F, 2.0F, end - 1.0F, end + 3.0F);
                f.roll = 360 * smooth((ticks - 1.0F) / (end - 1.0F));
                f.mainX -= 4 * clear;
                f.offX += 26 * clear;
                f.offY -= 22 * clear;
                break;
            }
            case TOSS: {
                float start = 3.0F;
                float end = Math.max(start + 1.0F, duration * 0.78F);
                float air = Math.max(0.0F, Math.min(1.0F, (ticks - start) / (end - start)));
                float clear = hold(ticks, 0.0F, start, end - 1.0F, end + 2.0F);
                float push = bump(ticks, start - 2.0F, start + 3.0F);
                float grab = bump(ticks, end - 1.0F, end + 4.0F);
                f.toss = 4.0F * air * (1.0F - air) * 0.6F;
                f.spin = 720 * air;
                f.mainX += 12 * grab - 14 * push;
                f.offX += 26 * clear;
                f.offY -= 22 * clear;
                f.viewY += f.toss * 0.45F - 0.05F * grab;
                f.viewZ -= 0.12F * clear;
                f.viewPitch -= 6 * grab;
                break;
            }
            case LEVER: {
                float open = hold(u, 0.30F, 0.42F, 0.48F, 0.60F);
                float snap = bump(u, 0.56F, 0.74F);
                f.spin = 34 * open;
                f.mainX += 8 * open - 6 * snap;
                f.offX -= 4 * open;
                f.viewY -= 0.05F * open;
                f.viewRoll += 8 * open;
                f.viewPitch -= 5 * snap;
                break;
            }
            case FLICK: {
                float side = hold(u, 0.24F, 0.34F, 0.58F, 0.68F);
                float snap = bump(u, 0.64F, 0.82F);
                f.roll = -75 * side + 12 * snap;
                f.mainY += 14 * side;
                f.mainX += 6 * side;
                f.offX += 18 * side;
                f.offY -= 14 * side;
                f.viewX += 0.05F * side;
                break;
            }
            case FAN: {
                float slap = bump(ticks, 0.5F, Math.min(7.0F, duration * 0.5F));
                f.offX -= 16 * slap;
                f.offY -= 30 * slap;
                float cock = bump(u, 0.35F, 0.65F);
                f.viewPitch += 6 * cock;
                f.viewRoll -= 5 * cock;
                f.viewZ += 0.03F * cock;
                break;
            }
            case BREAK: {
                float open = hold(u, 0.28F, 0.42F, 0.62F, 0.72F);
                float snap = bump(u, 0.70F, 0.84F);
                f.mainX += 20 * open - 7 * snap;
                if (s.twoHanded) {
                    f.offX += 28 * open - 7 * snap;
                    f.offY -= 12 * open;
                }
                f.viewPitch += -20 * open + 6 * snap;
                f.viewY -= 0.02F * open;
                f.viewRoll += 10 * open;
                break;
            }
            case PUMP: {
                float back = hold(u, 0.34F, 0.44F, 0.48F, 0.58F);
                f.slide = back;
                f.offX += 24 * back;
                f.offY += 10 * back;
                f.mainX -= 6 * back;
                f.viewZ += 0.09F * back;
                f.viewY -= 0.05F * back;
                f.viewPitch += 7 * back;
                f.viewRoll += 7 * back;
                break;
            }
            case BOLT: {
                float reach = hold(u, 0.26F, 0.38F, 0.62F, 0.74F);
                float pull = hold(u, 0.40F, 0.46F, 0.50F, 0.57F);
                f.slide = Math.max(reach * 0.5F, pull);
                f.offX += 12 * reach + 16 * pull;
                f.offY += 14 * reach;
                f.mainX -= 5 * reach;
                f.mainZ += 8 * reach;
                f.viewRoll += 12 * reach;
                f.viewPitch += 5 * reach + 4 * pull;
                f.viewY -= 0.04F * reach;
                f.viewZ += 0.07F * pull;
                break;
            }
            case RATTLE: {
                float shake = (float) Math.sin(ticks * 2.4F) * Math.max(0.0F, 1.0F - ticks / 9.0F);
                f.mainZ += 8 * shake;
                f.mainY += 5 * shake;
                f.offY += 5 * shake;
                f.viewRoll += 9 * shake;
                f.viewX += 0.02F * shake;
                float turn = bump(u, 0.50F, 0.85F);
                f.mainZ += 14 * turn;
                f.viewRoll += 16 * turn;
                f.viewPitch += 5 * turn;
                break;
            }
            default:
                break;
        }
        if (s.keys != null)
            addKeys(f, s.keys, u);
        return f;
    }

    public static float[] muzzle(Settings s, float barrel) {
        final float arm = 0.6F;
        final float shoulder = 0.3F;
        final float rise = s.modelAngle == 0.0F ? 0.27F : 0.15F;
        double x = Math.toRadians(s.mainX);
        double y = Math.toRadians(s.mainY);
        double turn = Math.toRadians(s.bodyYaw);
        return new float[] {(float) (shoulder * Math.cos(turn) - arm * Math.sin(y) * Math.sin(x)),
                (float) (arm * Math.cos(x) - rise),
                (float) (-arm * Math.cos(y) * Math.sin(x) - shoulder * Math.sin(turn) + barrel)};
    }

    static void addKeys(Frame f, Key[] keys, float u) {
        int next = 0;
        while (next < keys.length && keys[next].time <= u)
            next++;
        float[] v = new float[Key.SIZE];
        float from = next == 0 ? 0.0F : keys[next - 1].time;
        float to = next == keys.length ? 1.0F : keys[next].time;
        float part = to <= from ? 1.0F : smooth((u - from) / (to - from));
        for (int i = 0; i < Key.SIZE; i++) {
            float a = next == 0 ? 0.0F : keys[next - 1].values[i];
            float b = next < keys.length ? keys[next].values[i] : i >= Key.SPIN ? a : 0.0F;
            v[i] = a + (b - a) * part;
        }
        f.mainX += v[Key.MAIN];
        f.mainY += v[Key.MAIN + 1];
        f.mainZ += v[Key.MAIN + 2];
        f.offX += v[Key.OFF];
        f.offY += v[Key.OFF + 1];
        f.offZ += v[Key.OFF + 2];
        f.bodyYaw += v[Key.BODY];
        f.toss += v[Key.TOSS];
        f.viewX += v[Key.VIEW_OFFSET];
        f.viewY += v[Key.VIEW_OFFSET + 1];
        f.viewZ += v[Key.VIEW_OFFSET + 2];
        f.viewPitch += v[Key.VIEW_ROTATION];
        f.viewYaw += v[Key.VIEW_ROTATION + 1];
        f.viewRoll += v[Key.VIEW_ROTATION + 2];
        f.spin += v[Key.SPIN];
        f.roll += v[Key.ROLL];
    }

    static float kick(float ticks, float length) {
        final float attack = 0.7F;
        final float hang = Math.min(2.0F, attack + length * 0.15F);
        if (ticks < attack)
            return ticks / attack;
        if (ticks < hang)
            return 1.0F;
        float x = (ticks - hang) / Math.max(length, 0.01F);
        if (x >= 1.0F)
            return 0.0F;
        return (float) (Math.exp(-2.2F * x) * Math.cos(4.2F * x)) * (1.0F - x * x);
    }

    static float bump(float v, float from, float to) {
        if (v <= from || v >= to)
            return 0.0F;
        float s = (float) Math.sin(Math.PI * (v - from) / (to - from));
        return s * s;
    }

    static float hold(float v, float a, float b, float c, float d) {
        return smooth((v - a) / (b - a)) * (1.0F - smooth((v - c) / (d - c)));
    }

    static float smooth(float x) {
        x = Math.max(0.0F, Math.min(1.0F, x));
        return x * x * (3.0F - 2.0F * x);
    }
}
