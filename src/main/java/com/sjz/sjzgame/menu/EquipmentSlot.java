package com.sjz.sjzgame.menu;

import com.sjz.sjzgame.item.BackpackItem;
import com.sjz.sjzgame.item.SafeBoxItem;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class EquipmentSlot extends Slot implements ActiveSlot {
    private final EquipmentType type;

    public EquipmentSlot(Container container, int slot, int x, int y, EquipmentType type) {
        super(container, slot, x, y);
        this.type = type;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return switch (type) {
            case SAFE_BOX -> stack.getItem() instanceof SafeBoxItem;
            case BACKPACK -> stack.getItem() instanceof BackpackItem;
            case UTILITY -> !(stack.getItem() instanceof SafeBoxItem)
                    && !(stack.getItem() instanceof BackpackItem);
        };
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean isActive() {
        return true;
    }
}
