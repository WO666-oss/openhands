package com.sjz.sjzgame.mixin;

import com.sjz.sjzgame.footprint.FootprintPlacement;
import com.sjz.sjzgame.grid.GridDetector;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin {
    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void sjzgame$mayPlace(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        Slot slot = (Slot) (Object) this;
        AbstractContainerMenu menu = GridDetector.menuForSlot(slot);
        if (menu != null && !FootprintPlacement.canPlace(menu, slot, stack)) {
            cir.setReturnValue(false);
        }
    }
}
