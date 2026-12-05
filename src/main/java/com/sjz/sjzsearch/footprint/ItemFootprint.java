package com.sjz.sjzsearch.footprint;

public record ItemFootprint(int width, int height) {
    public static final ItemFootprint ONE = new ItemFootprint(1, 1);

    public ItemFootprint {
        if (width < 1) width = 1;
        if (height < 1) height = 1;
    }

    public boolean isMultiSlot() {
        return width > 1 || height > 1;
    }

    public int area() {
        return width * height;
    }
}
