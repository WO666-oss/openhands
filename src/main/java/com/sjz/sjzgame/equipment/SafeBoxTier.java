package com.sjz.sjzgame.equipment;

import java.util.ArrayList;
import java.util.List;

public enum SafeBoxTier {
    NONE(0, 0, 0, ""),
    T1(1, 2, 1, "I"),
    T2(2, 2, 2, "II"),
    T3(3, 3, 2, "III"),
    T4(4, 4, 2, "IV"),
    T5(5, 3, 3, "V");

    public static final int GRID_COLS = 4;
    public static final int GRID_ROWS = 3;
    public static final int STORAGE_SIZE = GRID_COLS * GRID_ROWS;

    private final int level;
    private final int columns;
    private final int rows;
    private final String roman;

    SafeBoxTier(int level, int columns, int rows, String roman) {
        this.level = level;
        this.columns = columns;
        this.rows = rows;
        this.roman = roman;
    }

    public int level() {
        return level;
    }

    public int columns() {
        return columns;
    }

    public int rows() {
        return rows;
    }

    public int capacity() {
        return columns * rows;
    }

    public String roman() {
        return roman;
    }

    public boolean isActive(int index) {
        if (index < 0 || index >= STORAGE_SIZE) {
            return false;
        }
        int row = index / GRID_COLS;
        int col = index % GRID_COLS;
        return row < rows && col < columns;
    }

    public List<Integer> activeSlots() {
        List<Integer> result = new ArrayList<>(capacity());
        for (int i = 0; i < STORAGE_SIZE; i++) {
            if (isActive(i)) {
                result.add(i);
            }
        }
        return result;
    }

    public static SafeBoxTier byLevel(int level) {
        for (SafeBoxTier tier : values()) {
            if (tier.level == level) {
                return tier;
            }
        }
        return NONE;
    }
}
