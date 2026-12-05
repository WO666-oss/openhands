package com.sjz.sjzgame.menu;

import com.sjz.sjzgame.equipment.EquipmentInventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SafeBoxSlot extends Slot implements ActiveSlot {
    private final EquipmentInventory.SafeBoxStorage storage;

    public SafeBoxSlot(EquipmentInventory.SafeBoxStorage storage, int slot, int x, int y) {
        super(storage, slot, x, y);
        this.storage = storage;
    }

    @Override
    public boolean isActive() {
        return storage.tier().isActive(getContainerSlot());
    }

    @Override
    public boolean mayPickup(Player player) {
        return isActive();
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return isActive();
    }
}
