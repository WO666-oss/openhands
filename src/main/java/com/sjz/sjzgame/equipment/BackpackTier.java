package com.sjz.sjzgame.equipment;

public enum BackpackTier {
    NONE(0, 0, 0, ""),
    T1(1, 3, 3, "I"),
    T2(2, 4, 4, "II"),
    T3(3, 5, 5, "III"),
    T4(4, 6, 6, "IV"),
    T5(5, 7, 7, "V");

    public static final int STORAGE_SIZE = 7 * 7;

    private final int level;
    private final int columns;
    private final int rows;
    private final String roman;

    BackpackTier(int level, int columns, int rows, String roman) {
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

    public static BackpackTier byLevel(int level) {
        for (BackpackTier tier : values()) {
            if (tier.level == level) {
                return tier;
            }
        }
        return NONE;
    }
}
