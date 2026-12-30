package net.jaams.weaponry.client.animation;

import java.util.Arrays;

public final class WeaponGrip {
    public static final float DEPTH = 0.075F;
    public static final float SHAFT = 0.42F;

    private static final float WINDOW = 0.12F;
    private static final float STEP = 0.02F;
    private static final float WIDER = 1.7F;
    private static final float SHORTEST = 0.10F;
    private static final float UNDER_GUARD = 0.14F;
    private static final float WING_WIDTH = 0.16F;

    private WeaponGrip() {
    }

    public static float middle(float[] quads) {
        float low = Float.MAX_VALUE;
        float high = -Float.MAX_VALUE;
        for (int i = 1; i < quads.length; i += 3) {
            low = Math.min(low, quads[i]);
            high = Math.max(high, quads[i]);
        }
        int steps = high > low ? Math.min(400, (int) ((high - low) / STEP)) : 0;
        int half = steps / 2;
        if (half < 4)
            return DEPTH;
        float[] width = new float[steps];
        for (int i = 0; i < steps; i++)
            width[i] = width(quads, low + (i + 0.5F) * STEP);
        float[] smooth = new float[steps];
        for (int i = 0; i < steps; i++) {
            int from = Math.max(0, i - 1);
            int to = Math.min(steps - 1, i + 1);
            for (int j = from; j <= to; j++)
                smooth[i] += width[j] / (to - from + 1);
        }
        float[] sorted = Arrays.copyOfRange(smooth, 1, half);
        Arrays.sort(sorted);
        float thin = sorted[sorted.length / 4] * WIDER;
        for (int i = 2; i < half; i++) {
            if (i * STEP > SHORTEST && smooth[i] > thin && smooth[Math.min(steps - 1, i + 1)] > thin)
                return Math.max(i * STEP / 2.0F, i * STEP - UNDER_GUARD);
        }
        return Math.min(0.16F, (high - low) * 0.2F);
    }

    private static float width(float[] quads, float height) {
        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;
        for (int i = 0; i + 2 < quads.length; i += 3) {
            int next = i % 12 == 9 ? i - 9 : i + 3;
            float below = height - quads[i + 1];
            float length = quads[next + 1] - quads[i + 1];
            if (below * (height - quads[next + 1]) >= 0.0F)
                continue;
            float z = quads[i + 2] + (quads[next + 2] - quads[i + 2]) * below / length;
            min = Math.min(min, z);
            max = Math.max(max, z);
        }
        return Math.max(0.0F, max - min);
    }

    public static float[] find(float[] quads, float along, float depth, boolean wing) {
        float low = Float.MAX_VALUE;
        float high = -Float.MAX_VALUE;
        int lowest = 0;
        for (int i = 0; i + 2 < quads.length; i += 3) {
            if (quads[i + 1] < low) {
                low = quads[i + 1];
                lowest = i;
            }
            high = Math.max(high, quads[i + 1]);
        }
        if (!(high > low))
            return null;
        float height = along > 0.0F ? low + (high - low) * along : low + depth;
        float from = along > 0.0F ? height - WINDOW : low;
        float to = along > 0.0F ? height + WINDOW : low + Math.max(WINDOW, 2.0F * depth);
        float[] box = {Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE};
        for (int i = 0; i + 2 < quads.length; i += 3) {
            if (quads[i + 1] >= from && quads[i + 1] <= to)
                add(box, quads, lowest, wing, quads[i], quads[i + 2]);
        }
        boolean empty = box[0] > box[1];
        for (int i = 0; empty && i + 11 < quads.length; i += 12)
            cross(box, quads, lowest, wing, i, height);
        return box[0] > box[1] ? null : new float[] {(box[0] + box[1]) / 2.0F, height, (box[2] + box[3]) / 2.0F};
    }

    private static void cross(float[] box, float[] quads, int lowest, boolean wing, int quad, float height) {
        for (int i = quad; i < quad + 12; i += 3) {
            int next = i == quad + 9 ? quad : i + 3;
            float below = height - quads[i + 1];
            float length = quads[next + 1] - quads[i + 1];
            if (below * (height - quads[next + 1]) >= 0.0F)
                continue;
            add(box, quads, lowest, wing, quads[i] + (quads[next] - quads[i]) * below / length,
                    quads[i + 2] + (quads[next + 2] - quads[i + 2]) * below / length);
        }
    }

    private static void add(float[] box, float[] quads, int lowest, boolean wing, float x, float z) {
        if (wing && Math.hypot(x - quads[lowest], z - quads[lowest + 2]) > WING_WIDTH)
            return;
        box[0] = Math.min(box[0], x);
        box[1] = Math.max(box[1], x);
        box[2] = Math.min(box[2], z);
        box[3] = Math.max(box[3], z);
    }
}
