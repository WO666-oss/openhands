package com.sjz.sjzsearch.search;

import net.minecraft.world.item.ItemStack;

public record SearchEntry(SearchEntryData data, ItemStack stack) {
    public int slotIndex() {
        return data.slotIndex();
    }

    public int delayMs() {
        return data.delayMs();
    }

    public int durationMs() {
        return data.durationMs();
    }

    public int rarity() {
        return data.rarity();
    }

    public boolean isRevealed(long startTime, long now) {
        return now - startTime >= (long) data.delayMs() + data.durationMs();
    }
}
