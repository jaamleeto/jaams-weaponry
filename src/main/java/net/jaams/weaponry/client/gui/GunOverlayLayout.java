package net.jaams.weaponry.client.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntPredicate;

public final class GunOverlayLayout {
    public static final int SLOT = 18;
    public static final int GAP = 2;
    public static final int PADDING = 4;

    private static final int[][] RING = {{6, 5}, {1, 0, 4}, {2, 3}};
    private static final int RING_SLOTS = 7;
    private static final int ROW_SLOTS = 3;

    private static final int HOTBAR_HALF_WIDTH = 91;
    private static final int HOTBAR_HEIGHT = 22;
    private static final int OFFHAND_SLOT_WIDTH = 29;
    private static final int EDGE_MARGIN = 6;
    private static final int MIN_MARGIN = 2;

    public record Cell(int slot, int x, int y) {
    }

    public final int width;
    public final int height;
    public final List<Cell> cells;

    private GunOverlayLayout(int width, int height, List<Cell> cells) {
        this.width = width;
        this.height = height;
        this.cells = cells;
    }

    public static GunOverlayLayout create(int slotCount, IntPredicate shown) {
        List<Integer> used = new ArrayList<>();
        for (int slot = 0; slot < slotCount; slot++) {
            if (shown.test(slot))
                used.add(slot);
        }
        List<List<Integer>> rows = new ArrayList<>();
        if (used.size() == RING_SLOTS) {
            for (int[] row : RING)
                rows.add(Arrays.stream(row).boxed().toList());
        } else if (used.size() > ROW_SLOTS) {
            int half = used.size() / 2;
            rows.add(used.subList(0, half));
            rows.add(used.subList(half, used.size()));
        } else {
            rows.add(used);
        }
        int widest = 0;
        for (List<Integer> row : rows)
            widest = Math.max(widest, row.size());
        List<Cell> cells = new ArrayList<>();
        int y = PADDING;
        for (List<Integer> row : rows) {
            int x = PADDING + (widest - row.size()) * (SLOT + GAP) / 2;
            for (int slot : row) {
                cells.add(new Cell(slot, x, y));
                x += SLOT + GAP;
            }
            y += SLOT + GAP;
        }
        return new GunOverlayLayout(widest * (SLOT + GAP) - GAP + PADDING * 2, y - GAP + PADDING, cells);
    }

    public int left(int screenWidth, boolean rightSide, boolean besideOffhandSlot) {
        int margin = Math.max(MIN_MARGIN, Math.min(EDGE_MARGIN, spareRoom(screenWidth, besideOffhandSlot)));
        return rightSide ? screenWidth - margin - this.width : margin;
    }

    public int bottomAnchoredTop(int screenWidth, int screenHeight, boolean besideOffhandSlot) {
        int bottom = screenHeight - 4;
        if (spareRoom(screenWidth, besideOffhandSlot) < MIN_MARGIN)
            bottom -= HOTBAR_HEIGHT;
        return bottom - this.height;
    }

    private int spareRoom(int screenWidth, boolean besideOffhandSlot) {
        return screenWidth / 2 - HOTBAR_HALF_WIDTH - (besideOffhandSlot ? OFFHAND_SLOT_WIDTH : 0) - this.width;
    }
}
