package com.sjz.sjzsearch.mixin;

import com.sjz.sjzsearch.footprint.BlockerStacks;
import com.sjz.sjzsearch.search.SearchLock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {
    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void sjzsearch$blockLockedClicks(int slotId, int button, ClickType type, Player player, CallbackInfo ci) {
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        if (slotId < 0 || slotId >= menu.slots.size()) {
            return;
        }
        if (BlockerStacks.isBlocker(menu.getSlot(slotId).getItem())) {
            ci.cancel();
            return;
        }
        if (type == ClickType.PICKUP_ALL) {
            ItemStack carried = menu.getCarried();
            if (SearchLock.hasLockedMatch(player, menu, carried)) {
                ci.cancel();
                return;
            }
        }
        if (SearchLock.isLocked(player, menu, slotId)) {
            ci.cancel();
        }
    }
}
