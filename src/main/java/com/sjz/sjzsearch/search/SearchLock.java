package com.sjz.sjzsearch.search;

import com.sjz.sjzsearch.footprint.BlockerStacks;
import com.sjz.sjzsearch.grid.Grid;
import com.sjz.sjzsearch.grid.GridDetector;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class SearchLock {
    private SearchLock() {
    }

    public static boolean isLocked(Player player, AbstractContainerMenu menu, int slotIndex) {
        if (menu == null || slotIndex < 0 || slotIndex >= menu.slots.size()) {
            return false;
        }
        Slot slot = menu.getSlot(slotIndex);
        if (BlockerStacks.isBlocker(slot.getItem())) {
            return true;
        }
        Grid grid = GridDetector.gridForSlot(menu, slotIndex);
        if (grid == null || !grid.searchable) {
            return false;
        }
        if (slot.getItem().isEmpty()) {
            return false;
        }
        if (player.level().isClientSide) {
            return !ClientSearchState.isRevealed(menu.containerId, slotIndex);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            return SearchManager.isLocked(serverPlayer, menu, slotIndex);
        }
        return false;
    }

    public static boolean hasLockedMatch(Player player, AbstractContainerMenu menu, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        for (Slot slot : menu.slots) {
            if (slot.getItem().isEmpty()) {
                continue;
            }
            if (ItemStack.isSameItemSameTags(slot.getItem(), stack)
                    && isLocked(player, menu, slot.index)) {
                return true;
            }
        }
        return false;
    }
}
