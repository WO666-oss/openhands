package com.sjz.sjzsearch.search;

import com.sjz.sjzsearch.Config;
import com.sjz.sjzsearch.footprint.BlockerStacks;
import com.sjz.sjzsearch.grid.Grid;
import com.sjz.sjzsearch.rarity.RarityBridge;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SearchSession {
    private final AbstractContainerMenu menu;
    private final Grid grid;
    private final long startTime;
    private final Map<Integer, SearchEntry> entries = new HashMap<>();
    private int nextOrder;

    public SearchSession(AbstractContainerMenu menu, Grid grid, long startTime) {
        this.menu = menu;
        this.grid = grid;
        this.startTime = startTime;
        refresh();
    }

    public boolean refresh() {
        boolean changed = false;
        Set<Integer> current = new HashSet<>();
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
                current.add(slot.index);
                SearchEntry existing = entries.get(slot.index);
                if (existing == null || !ItemStack.matches(existing.stack(), stack)) {
                    int rarity = RarityBridge.getRarity(stack);
                    int delay = nextOrder * Config.SCAN_STAGGER_MS.get();
                    int duration = Config.scanDurationMs(rarity);
                    entries.put(slot.index, new SearchEntry(
                            new SearchEntryData(slot.index, delay, duration, rarity), stack.copy()));
                    nextOrder++;
                    changed = true;
                }
            }
        }

        Iterator<Map.Entry<Integer, SearchEntry>> iterator = entries.entrySet().iterator();
        while (iterator.hasNext()) {
            if (!current.contains(iterator.next().getKey())) {
                iterator.remove();
                changed = true;
            }
        }
        return changed;
    }

    public boolean isLocked(int slotIndex, long now) {
        if (slotIndex < 0 || slotIndex >= menu.slots.size() || !grid.contains(slotIndex)) {
            return false;
        }
        Slot slot = menu.getSlot(slotIndex);
        if (BlockerStacks.isBlocker(slot.getItem())) {
            return true;
        }
        if (slot.getItem().isEmpty()) {
            return false;
        }
        SearchEntry entry = entries.get(slotIndex);
        if (entry == null) {
            return true;
        }
        return !entry.isRevealed(startTime, now);
    }

    public List<SearchEntryData> snapshot() {
        List<SearchEntryData> result = new ArrayList<>(entries.size());
        for (SearchEntry entry : entries.values()) {
            result.add(entry.data());
        }
        result.sort(Comparator.comparingInt(SearchEntryData::slotIndex));
        return result;
    }

    public AbstractContainerMenu menu() {
        return menu;
    }

    public Grid grid() {
        return grid;
    }
}
