package com.sjz.sjzsearch.footprint;

import com.sjz.sjzsearch.Config;
import com.sjz.sjzsearch.grid.Grid;
import com.sjz.sjzsearch.grid.GridDetector;
import com.sjz.sjzsearch.grid.GridState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.server.ServerLifecycleHooks;

public final class FootprintEnforcer {
    private static int tickCounter;

    private FootprintEnforcer() {
    }

    public static void tick(MinecraftServer server) {
        if (server == null || !Config.ENABLE_FOOTPRINTS.get()) {
            return;
        }
        tickCounter++;
        if (tickCounter % Math.max(1, Config.REBALANCE_INTERVAL_TICKS.get()) != 0) {
            return;
        }
        rebalanceAll(server);
    }

    public static void rebalanceAll(MinecraftServer server) {
        MinecraftServer target = server != null ? server : ServerLifecycleHooks.getCurrentServer();
        if (target == null) {
            return;
        }
        for (ServerPlayer player : target.getPlayerList().getPlayers()) {
            rebalancePlayer(player);
        }
    }

    public static void rebalancePlayer(ServerPlayer player) {
        if (player == null || !Config.ENABLE_FOOTPRINTS.get()) {
            return;
        }
        AbstractContainerMenu open = player.containerMenu;
        AbstractContainerMenu inventoryMenu = player.inventoryMenu;
        if (open != null && open != inventoryMenu) {
            if (rebalanceMenuInternal(open)) {
                open.broadcastChanges();
            }
        } else if (inventoryMenu != null) {
            if (rebalanceMenuInternal(inventoryMenu)) {
                inventoryMenu.broadcastChanges();
            }
        }
    }

    public static void rebalanceMenu(AbstractContainerMenu menu) {
        if (menu == null || !Config.ENABLE_FOOTPRINTS.get()) {
            return;
        }
        if (rebalanceMenuInternal(menu)) {
            menu.broadcastChanges();
        }
    }

    private static boolean rebalanceMenuInternal(AbstractContainerMenu menu) {
        boolean changed = false;
        for (Grid grid : GridDetector.grids(menu)) {
            if (grid.footprintEnabled) {
                changed |= rebalanceGrid(grid);
            }
        }
        return changed;
    }

    private static boolean rebalanceGrid(Grid grid) {
        GridState state = GridState.compute(grid);
        boolean changed = false;
        for (int row = 0; row < grid.rows; row++) {
            for (int col = 0; col < grid.cols; col++) {
                Slot slot = grid.slots[row][col];
                if (slot == null) {
                    continue;
                }
                Integer owner = state.ownerOf(slot.index);
                boolean shouldBlock = owner != null && owner != slot.index;
                ItemStack current = slot.getItem();
                if (shouldBlock) {
                    if (current.isEmpty()) {
                        slot.container.setItem(slot.getContainerSlot(), BlockerStacks.create());
                        changed = true;
                    }
                } else if (BlockerStacks.isBlocker(current)) {
                    slot.container.setItem(slot.getContainerSlot(), ItemStack.EMPTY);
                    changed = true;
                }
            }
        }
        return changed;
    }
}
