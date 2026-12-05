package com.sjz.sjzgame.mixin;

import com.sjz.sjzgame.footprint.FootprintPlacement;
import com.sjz.sjzgame.grid.Grid;
import com.sjz.sjzgame.grid.GridDetector;
import com.sjz.sjzgame.search.SearchLock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {
    @Inject(method = "addSlot", at = @At("TAIL"))
    private void sjzgame$registerSlot(Slot slot, CallbackInfoReturnable<Slot> cir) {
        GridDetector.registerSlot((AbstractContainerMenu) (Object) this, slot);
    }

    @ModifyVariable(method = "clicked", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int sjzgame$autoStretch(int value, int slotId, int button, ClickType type, Player player) {
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        if (type != ClickType.PICKUP || slotId < 0 || slotId >= menu.slots.size()) {
            return value;
        }
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty()) {
            return value;
        }
        Slot clicked = menu.slots.get(slotId);
        Grid grid = GridDetector.gridForSlot(menu, slotId);
        if (grid == null || !grid.footprintEnabled
                || !FootprintPlacement.isMultiSlot(menu, clicked, carried)
                || FootprintPlacement.canPlace(menu, clicked, carried)) {
            return value;
        }
        Slot target = FootprintPlacement.findOrigin(menu, grid, carried);
        if (target != null) {
            return target.index;
        }
        if (!player.level().isClientSide) {
            player.displayClientMessage(Component.translatable("message.sjzgame.no_space"), true);
        }
        return value;
    }

    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void sjzgame$blockLockedClicks(int slotId, int button, ClickType type, Player player, CallbackInfo ci) {
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        if (slotId < 0 || slotId >= menu.slots.size()) {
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
