package com.sjz.sjzsearch.grid;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import java.util.HashMap;
import java.util.Map;

public final class Grid {
    public final AbstractContainerMenu menu;
    public final Container container;
    public final int rows;
    public final int cols;
    public final Slot[][] slots;
    public final boolean footprintEnabled;
    public final boolean searchable;
    public final int id;
    private final Map<Integer, Cell> bySlotIndex = new HashMap<>();

    public Grid(AbstractContainerMenu menu, Container container, int rows, int cols,
                boolean footprintEnabled, boolean searchable, int id) {
        this.menu = menu;
        this.container = container;
        this.rows = rows;
        this.cols = cols;
        this.slots = new Slot[rows][cols];
        this.footprintEnabled = footprintEnabled;
        this.searchable = searchable;
        this.id = id;
    }

    public void put(int row, int col, Slot slot) {
        slots[row][col] = slot;
        bySlotIndex.put(slot.index, new Cell(this, row, col, slot.index, slot));
    }

    public Cell cellForSlot(int slotIndex) {
        return bySlotIndex.get(slotIndex);
    }

    public boolean contains(int slotIndex) {
        return bySlotIndex.containsKey(slotIndex);
    }

    public Slot slotAt(int row, int col) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            return null;
        }
        return slots[row][col];
    }

    public record Cell(Grid grid, int row, int col, int slotIndex, Slot slot) {
    }
}
