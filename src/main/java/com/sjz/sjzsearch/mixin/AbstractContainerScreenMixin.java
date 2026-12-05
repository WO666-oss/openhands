package com.sjz.sjzsearch.mixin;

import com.sjz.sjzsearch.client.SearchRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Shadow
    protected AbstractContainerMenu menu;

    @Shadow
    protected Slot hoveredSlot;

    @Inject(method = "renderSlot", at = @At("HEAD"), cancellable = true)
    private void sjzsearch$renderSlot(GuiGraphics graphics, Slot slot, CallbackInfo ci) {
        if (SearchRenderer.renderSlot(graphics, slot, this.menu)) {
            ci.cancel();
        }
    }

    @Inject(method = "renderTooltip", at = @At("HEAD"))
    private void sjzsearch$mapTooltip(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        this.hoveredSlot = SearchRenderer.mapHovered(this.menu, this.hoveredSlot);
    }
}
