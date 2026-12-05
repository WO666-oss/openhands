package com.sjz.sjzsearch.grid;

import com.sjz.sjzsearch.Config;
import com.sjz.sjzsearch.footprint.BlockerStacks;
import com.sjz.sjzsearch.footprint.FootprintCalculator;
import com.sjz.sjzsearch.footprint.ItemFootprint;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class GridState {
    private static final Map<Grid, Cached> CACHE = Collections.synchronizedMap(new WeakHashMap<>());

    private final Map<Integer, Integer> ownerBySlot = new HashMap<>();
    private final Map<Integer, ItemFootprint> footprintByOrigin = new HashMap<>();

    private GridState() {
    }

    public static GridState of(Grid grid) {
        long now = System.currentTimeMillis();
        synchronized (CACHE) {
            Cached cached = CACHE.get(grid);
            if (cached != null && now - cached.time < 50L) {
                return cached.state;
            }
        }
        GridState state = compute(grid);
        CACHE.put(grid, new Cached(state, now));
        return state;
    }

    public static GridState compute(Grid grid) {
        GridState state = new GridState();
        boolean[][] occupied = new boolean[grid.rows][grid.cols];
        int maxWidth = Math.min(Config.MAX_FOOTPRINT_WIDTH.get(), grid.cols);
        int maxHeight = Math.min(Config.MAX_FOOTPRINT_HEIGHT.get(), grid.rows);

        for (int row = 0; row < grid.rows; row++) {
            for (int col = 0; col < grid.cols; col++) {
                Slot slot = grid.slots[row][col];
                if (slot == null) {
                    continue;
                }
                ItemStack stack = slot.getItem();
                if (stack.isEmpty() || BlockerStacks.isBlocker(stack)) {
                    continue;
                }

                ItemFootprint footprint = FootprintCalculator.compute(stack, maxWidth, maxHeight, false);
                if (!state.canReserve(grid, occupied, row, col, footprint)) {
                    footprint = ItemFootprint.ONE;
                }

                int origin = slot.index;
                state.footprintByOrigin.put(origin, footprint);
                for (int dr = 0; dr < footprint.height(); dr++) {
                    for (int dc = 0; dc < footprint.width(); dc++) {
                        int rr = row + dr;
                        int cc = col + dc;
                        if (rr >= grid.rows || cc >= grid.cols) {
                            continue;
                        }
                        Slot target = grid.slots[rr][cc];
                        if (target == null) {
                            continue;
                        }
                        occupied[rr][cc] = true;
                        state.ownerBySlot.put(target.index, origin);
                    }
                }
            }
        }
        return state;
    }

    private boolean canReserve(Grid grid, boolean[][] occupied, int row, int col, ItemFootprint footprint) {
        if (row + footprint.height() > grid.rows || col + footprint.width() > grid.cols) {
            return false;
        }
        for (int dr = 0; dr < footprint.height(); dr++) {
            for (int dc = 0; dc < footprint.width(); dc++) {
                int rr = row + dr;
                int cc = col + dc;
                if (occupied[rr][cc]) {
                    return false;
                }
                if (dr == 0 && dc == 0) {
                    continue;
                }
                Slot target = grid.slots[rr][cc];
                if (target == null) {
                    return false;
                }
                ItemStack other = target.getItem();
                if (!other.isEmpty() && !BlockerStacks.isBlocker(other)) {
                    return false;
                }
            }
        }
        return true;
    }

    public Integer ownerOf(int slotIndex) {
        return ownerBySlot.get(slotIndex);
    }

    public ItemFootprint footprintOf(int slotIndex) {
        Integer owner = ownerBySlot.get(slotIndex);
        return owner == null ? null : footprintByOrigin.get(owner);
    }

    public boolean isCovered(int slotIndex) {
        Integer owner = ownerBySlot.get(slotIndex);
        return owner != null && owner != slotIndex;
    }

    public static void clearAll() {
        CACHE.clear();
    }

    private record Cached(GridState state, long time) {
    }
}
