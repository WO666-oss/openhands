package com.sjz.sjzsearch.search;

import com.sjz.sjzsearch.Config;
import com.sjz.sjzsearch.footprint.BlockerStacks;
import com.sjz.sjzsearch.grid.Grid;
import com.sjz.sjzsearch.grid.GridDetector;
import com.sjz.sjzsearch.rarity.RarityBridge;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Client-side reveal schedule. It contains no client-only classes so common
 * click handling can safely query it on either side.
 */
public final class ClientSearchState {
    private static final Map<Integer, ClientSession> SESSIONS = new HashMap<>();

    private ClientSearchState() {
    }

    private static final class ClientSession {
        private final long receiveTime;
        private final Map<Integer, SearchEntryData> entries = new HashMap<>();

        private ClientSession(long receiveTime, List<SearchEntryData> source) {
            this.receiveTime = receiveTime;
            for (SearchEntryData entry : source) {
                entries.put(entry.slotIndex(), entry);
            }
        }
    }

    public static void accept(int containerId, List<SearchEntryData> entries) {
        SESSIONS.put(containerId, new ClientSession(System.currentTimeMillis(), entries));
    }

    public static void initFallback(AbstractContainerMenu menu) {
        if (menu == null || SESSIONS.containsKey(menu.containerId) || !Config.SEARCH_ENABLED.get()) {
            return;
        }
        Grid grid = GridDetector.searchableGrid(menu);
        if (grid == null) {
            return;
        }
        List<SearchEntryData> entries = new ArrayList<>();
        int order = 0;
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
                int rarity = RarityBridge.getRarity(stack);
                entries.add(new SearchEntryData(slot.index, order * Config.SCAN_STAGGER_MS.get(),
                        Config.scanDurationMs(rarity), rarity));
                order++;
            }
        }
        SESSIONS.put(menu.containerId, new ClientSession(System.currentTimeMillis(), entries));
    }

    public static boolean isRevealed(int containerId, int slotIndex) {
        ClientSession session = SESSIONS.get(containerId);
        if (session == null) {
            return true;
        }
        SearchEntryData entry = session.entries.get(slotIndex);
        if (entry == null) {
            return true;
        }
        return System.currentTimeMillis() - session.receiveTime
                >= (long) entry.delayMs() + entry.durationMs();
    }

    public static float progress(int containerId, int slotIndex) {
        ClientSession session = SESSIONS.get(containerId);
        if (session == null) {
            return -1.0F;
        }
        SearchEntryData entry = session.entries.get(slotIndex);
        if (entry == null) {
            return -1.0F;
        }
        long elapsed = System.currentTimeMillis() - session.receiveTime - entry.delayMs();
        if (elapsed <= 0L) {
            return 0.0F;
        }
        return Math.min(1.0F, (float) elapsed / Math.max(1, entry.durationMs()));
    }

    public static int rarity(int containerId, int slotIndex) {
        ClientSession session = SESSIONS.get(containerId);
        if (session == null) {
            return 1;
        }
        SearchEntryData entry = session.entries.get(slotIndex);
        return entry == null ? 1 : entry.rarity();
    }

    public static void clear(int containerId) {
        SESSIONS.remove(containerId);
    }

    public static void clearAll() {
        SESSIONS.clear();
    }
}
