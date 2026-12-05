package com.sjz.sjzgame.grid;

import com.sjz.sjzgame.footprint.FootprintContainer;
import com.sjz.sjzgame.footprint.NoFootprintContainer;
import com.sjz.sjzgame.footprint.NoSearchContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.WeakHashMap;

/**
 * Derives rectangular slot grids from the actual slot coordinates of any menu.
 * This lets the mod work with vanilla chests, barrels, shulker boxes and modded
 * containers without hardcoding every menu type.
 */
public final class GridDetector {
    private static final Map<AbstractContainerMenu, List<Grid>> CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Slot, AbstractContainerMenu> SLOT_MENUS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private GridDetector() {
    }

    public static void registerSlot(AbstractContainerMenu menu, Slot slot) {
        if (menu != null && slot != null) {
            SLOT_MENUS.put(slot, menu);
        }
    }

    public static AbstractContainerMenu menuForSlot(Slot slot) {
        return slot == null ? null : SLOT_MENUS.get(slot);
    }

    public static List<Grid> grids(AbstractContainerMenu menu) {
        if (menu == null) {
            return List.of();
        }
        synchronized (CACHE) {
            List<Grid> cached = CACHE.get(menu);
            if (cached != null) {
                return cached;
            }
        }
        List<Grid> detected = detect(menu);
        CACHE.put(menu, detected);
        return detected;
    }

    public static Grid gridForSlot(AbstractContainerMenu menu, int slotIndex) {
        for (Grid grid : grids(menu)) {
            if (grid.contains(slotIndex)) {
                return grid;
            }
        }
        return null;
    }

    public static Grid searchableGrid(AbstractContainerMenu menu) {
        if (menu == null || menu instanceof NoSearchContainer) {
            return null;
        }
        for (Grid grid : grids(menu)) {
            if (grid.searchable) {
                return grid;
            }
        }
        return null;
    }

    public static Grid playerMainGrid(AbstractContainerMenu menu) {
        for (Grid grid : grids(menu)) {
            if (grid.footprintEnabled && grid.container instanceof Inventory && grid.rows >= 3) {
                return grid;
            }
        }
        return null;
    }

    public static void clear(AbstractContainerMenu menu) {
        CACHE.remove(menu);
    }

    public static void clearAll() {
        CACHE.clear();
        SLOT_MENUS.clear();
    }

    private static List<Grid> detect(AbstractContainerMenu menu) {
        if (menu.getClass().getName().contains("CreativeMode")) {
            return List.of();
        }
        Map<Container, List<Slot>> byContainer = new IdentityHashMap<>();
        for (Slot slot : menu.slots) {
            if (slot.container != null) {
                byContainer.computeIfAbsent(slot.container, key -> new ArrayList<>()).add(slot);
            }
        }

        List<Grid> result = new ArrayList<>();
        int gridId = 0;
        for (Map.Entry<Container, List<Slot>> entry : byContainer.entrySet()) {
            for (List<Slot> cluster : clusterByY(entry.getValue())) {
                Grid grid = build(menu, entry.getKey(), cluster, gridId);
                if (grid != null) {
                    result.add(grid);
                    gridId++;
                }
            }
        }
        return result;
    }

    private static List<List<Slot>> clusterByY(List<Slot> slots) {
        List<Slot> sorted = new ArrayList<>(slots);
        sorted.sort(Comparator.comparingInt((Slot slot) -> slot.y).thenComparingInt(slot -> slot.x));
        List<List<Slot>> clusters = new ArrayList<>();
        List<Slot> current = new ArrayList<>();
        int lastY = Integer.MIN_VALUE;
        for (Slot slot : sorted) {
            if (!current.isEmpty() && slot.y - lastY > 18) {
                clusters.add(current);
                current = new ArrayList<>();
            }
            current.add(slot);
            lastY = slot.y;
        }
        if (!current.isEmpty()) {
            clusters.add(current);
        }
        return clusters;
    }

    private static Grid build(AbstractContainerMenu menu, Container container, List<Slot> cluster, int id) {
        TreeSet<Integer> xs = new TreeSet<>();
        TreeSet<Integer> ys = new TreeSet<>();
        for (Slot slot : cluster) {
            xs.add(slot.x);
            ys.add(slot.y);
        }
        int cols = xs.size();
        int rows = ys.size();
        if (cols < 2 || rows < 1 || cols * rows != cluster.size()) {
            return null;
        }

        boolean footprintEnabled = rows >= 2
                && (cols >= 5 || container instanceof FootprintContainer)
                && !(container instanceof NoFootprintContainer);
        boolean searchable = footprintEnabled && !(container instanceof Inventory)
                && !(container instanceof NoSearchContainer);
        Grid grid = new Grid(menu, container, rows, cols, footprintEnabled, searchable, id);

        List<Integer> xList = new ArrayList<>(xs);
        List<Integer> yList = new ArrayList<>(ys);
        for (Slot slot : cluster) {
            grid.put(yList.indexOf(slot.y), xList.indexOf(slot.x), slot);
        }
        return grid;
    }
}
