package com.sjz.sjzgame.mixin;

import com.sjz.sjzgame.equipment.EquipmentEvents;
import com.sjz.sjzgame.equipment.EquipmentInventory;
import com.sjz.sjzgame.equipment.SafeBoxTier;
import com.sjz.sjzgame.menu.EquipmentSlot;
import com.sjz.sjzgame.menu.EquipmentType;
import com.sjz.sjzgame.menu.SafeBoxSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void sjzgame$addEquipmentSlots(Inventory inventory, boolean active, Player player, CallbackInfo ci) {
        EquipmentInventory equipment = EquipmentEvents.get(player);
        if (equipment == null) {
            return;
        }
        AbstractContainerMenuInvoker invoker = (AbstractContainerMenuInvoker) (Object) this;
        invoker.sjzgame$addSlot(new EquipmentSlot(equipment,
                EquipmentInventory.SAFE_BOX, 176, 160, EquipmentType.SAFE_BOX));
        invoker.sjzgame$addSlot(new EquipmentSlot(equipment,
                EquipmentInventory.BACKPACK, 194, 160, EquipmentType.BACKPACK));
        invoker.sjzgame$addSlot(new EquipmentSlot(equipment,
                EquipmentInventory.UTILITY, 212, 160, EquipmentType.UTILITY));
        for (int i = 0; i < SafeBoxTier.STORAGE_SIZE; i++) {
            int x = 176 + (i % SafeBoxTier.GRID_COLS) * 18;
            int y = 84 + (i / SafeBoxTier.GRID_COLS) * 18;
            invoker.sjzgame$addSlot(new SafeBoxSlot(equipment.safeBoxStorage(), i, x, y));
        }
    }
}
