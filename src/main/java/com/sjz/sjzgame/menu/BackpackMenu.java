package com.sjz.sjzgame.menu;

import com.sjz.sjzgame.equipment.BackpackTier;
import com.sjz.sjzgame.footprint.NoSearchContainer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class BackpackMenu extends AbstractContainerMenu implements NoSearchContainer {
    private final BackpackTier tier;
    private final Container storage;
    private final int storageSlots;

    public BackpackMenu(int id, Inventory playerInventory, BackpackTier tier) {
        this(id, playerInventory, tier, new SimpleContainer(Math.max(1, tier.capacity())));
    }

    public BackpackMenu(int id, Inventory playerInventory, BackpackTier tier, Container storage) {
        super(ModMenus.BACKPACK.get(), id);
        this.tier = tier;
        this.storage = storage;
        this.storageSlots = Math.max(1, tier.capacity());

        int columns = tier.columns();
        int rows = tier.rows();
        int gridX = (176 - columns * 18) / 2;
        int gridY = 18;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                this.addSlot(new Slot(storage, row * columns + col,
                        gridX + col * 18, gridY + row * 18));
            }
        }

        int playerY = gridY + rows * 18 + 14;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        8 + col * 18, playerY + row * 18));
            }
        }
        int hotbarY = playerY + 58;
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, hotbarY));
        }
    }

    public BackpackTier tier() {
        return tier;
    }

    public int storageSlots() {
        return storageSlots;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return result;
        }
        ItemStack stack = slot.getItem();
        result = stack.copy();
        if (index < storageSlots) {
            if (!this.moveItemStackTo(stack, storageSlots, storageSlots + 36, true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, storageSlots, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == result.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return result;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.storage.setChanged();
    }
}
