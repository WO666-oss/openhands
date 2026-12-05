package com.sjz.sjzgame.search;

import com.sjz.sjzgame.Config;
import com.sjz.sjzgame.grid.Grid;
import com.sjz.sjzgame.rarity.RarityBridge;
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
    private final SearchProfile profile;
    private final Map<Integer, SearchEntry> entries = new HashMap<>();
    private int nextOrder;

    public SearchSession(AbstractContainerMenu menu, Grid grid, long startTime, SearchProfile profile) {
        this.menu = menu;
        this.grid = grid;
        this.startTime = startTime;
        this.profile = profile;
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
                if (stack.isEmpty()) {
                    continue;
                }
                current.add(slot.index);
                SearchEntry existing = entries.get(slot.index);
                if (existing == null || !ItemStack.matches(existing.stack(), stack)) {
                    boolean seen = profile.seenKeys().contains(SearchKeys.of(stack));
                    boolean instant = profile.speedMultiplier() <= 0.0F;
                    int rarity = RarityBridge.getRarity(stack);
                    int delay = seen || instant ? 0 : nextOrder * Config.SCAN_STAGGER_MS.get();
                    int duration = instant ? 0 : Math.max(0,
                            Math.round(Config.scanDurationMs(rarity) * profile.speedMultiplier()));
                    if (seen || instant) {
                        duration = instant ? 0 : Math.min(duration, 100);
                    } else {
                        nextOrder++;
                    }
                    entries.put(slot.index, new SearchEntry(
                            new SearchEntryData(slot.index, delay, duration, rarity), stack.copy()));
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
