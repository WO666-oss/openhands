package com.sjz.sjzgame.footprint;

import com.sjz.sjzgame.Config;
import com.sjz.sjzgame.grid.Grid;
import com.sjz.sjzgame.grid.GridDetector;
import com.sjz.sjzgame.grid.GridState;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Server-side placement rule for multi-slot footprints. An item may only be
 * placed when every cell of its footprint is free. No placeholder items are used.
 */
public final class FootprintPlacement {
    private FootprintPlacement() {
    }

    public static Slot findOrigin(AbstractContainerMenu menu, Grid grid, ItemStack stack) {
        if (menu == null || grid == null || !grid.footprintEnabled || stack.isEmpty()) {
            return null;
        }
        ItemFootprint footprint = FootprintCalculator.compute(stack,
                Math.min(Config.MAX_FOOTPRINT_WIDTH.get(), grid.cols),
                Math.min(Config.MAX_FOOTPRINT_HEIGHT.get(), grid.rows),
                false);
        if (!footprint.isMultiSlot()) {
            return null;
        }
        GridState state = GridState.compute(grid);
        for (int row = 0; row < grid.rows; row++) {
            for (int col = 0; col < grid.cols; col++) {
                Slot origin = grid.slotAt(row, col);
                if (origin != null && fitsAt(grid, state, origin, stack, footprint, row, col)) {
                    return origin;
                }
            }
        }
        return null;
    }

    public static boolean isMultiSlot(AbstractContainerMenu menu, Slot slot, ItemStack stack) {
        if (menu == null || slot == null || stack.isEmpty()) {
            return false;
        }
        Grid grid = GridDetector.gridForSlot(menu, slot.index);
        if (grid == null || !grid.footprintEnabled) {
            return false;
        }
        return FootprintCalculator.compute(stack,
                Math.min(Config.MAX_FOOTPRINT_WIDTH.get(), grid.cols),
                Math.min(Config.MAX_FOOTPRINT_HEIGHT.get(), grid.rows),
                false).isMultiSlot();
    }

    private static boolean fitsAt(Grid grid, GridState state, Slot origin, ItemStack stack,
                                  ItemFootprint footprint, int row, int col) {
        if (state.isCovered(origin.index)) {
            return false;
        }
        ItemStack existing = origin.getItem();
        if (!existing.isEmpty()) {
            if (!ItemStack.isSameItemSameTags(existing, stack)) {
                return false;
            }
            Integer owner = state.ownerOf(origin.index);
            if (owner != null && owner != origin.index) {
                return false;
            }
        }
        for (int dr = 0; dr < footprint.height(); dr++) {
            for (int dc = 0; dc < footprint.width(); dc++) {
                if (dr == 0 && dc == 0) {
                    continue;
                }
                Slot target = grid.slotAt(row + dr, col + dc);
                if (target == null || state.isCovered(target.index) || !target.getItem().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean canPlace(AbstractContainerMenu menu, Slot slot, ItemStack stack) {
        if (menu == null || slot == null || stack.isEmpty() || !Config.ENABLE_FOOTPRINTS.get()) {
            return true;
        }
        Grid grid = GridDetector.gridForSlot(menu, slot.index);
        if (grid == null || !grid.footprintEnabled) {
            return true;
        }
        Grid.Cell cell = grid.cellForSlot(slot.index);
        if (cell == null) {
            return true;
        }

        GridState state = GridState.compute(grid);
        if (state.isCovered(slot.index)) {
            return false;
        }

        ItemStack existing = slot.getItem();
        if (!existing.isEmpty()) {
            if (!ItemStack.isSameItemSameTags(existing, stack)) {
                return false;
            }
            Integer owner = state.ownerOf(slot.index);
            return owner == null || owner == slot.index;
        }

        ItemFootprint footprint = FootprintCalculator.compute(stack,
                Math.min(Config.MAX_FOOTPRINT_WIDTH.get(), grid.cols),
                Math.min(Config.MAX_FOOTPRINT_HEIGHT.get(), grid.rows),
                false);
        if (!footprint.isMultiSlot()) {
            return true;
        }

        for (int dr = 0; dr < footprint.height(); dr++) {
            for (int dc = 0; dc < footprint.width(); dc++) {
                if (dr == 0 && dc == 0) {
                    continue;
                }
                int row = cell.row() + dr;
                int col = cell.col() + dc;
                if (row >= grid.rows || col >= grid.cols) {
                    return false;
                }
                Slot target = grid.slotAt(row, col);
                if (target == null || state.isCovered(target.index) || !target.getItem().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }
}
