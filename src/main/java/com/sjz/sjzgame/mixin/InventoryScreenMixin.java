package com.sjz.sjzgame.mixin;

import com.sjz.sjzgame.equipment.EquipmentEvents;
import com.sjz.sjzgame.equipment.EquipmentInventory;
import com.sjz.sjzgame.equipment.SafeBoxTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractContainerScreen<InventoryMenu> {
    protected InventoryScreenMixin(InventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void sjzgame$resize(Player player, CallbackInfo ci) {
        this.imageWidth = 248;
        this.imageHeight = 190;
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void sjzgame$drawPanel(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        int x = this.leftPos;
        int y = this.topPos;
        graphics.fill(x + 169, y + 64, x + 248, y + 190, 0xFFC6C6C6);
        graphics.fill(x + 169, y + 64, x + 170, y + 190, 0xFF8B8B8B);
        graphics.fill(x + 8, y + 159, x + 169, y + 190, 0xFFC6C6C6);
        graphics.fill(x + 8, y + 159, x + 169, y + 160, 0xFF8B8B8B);

        Player player = Minecraft.getInstance().player;
        EquipmentInventory equipment = player == null ? null : EquipmentEvents.get(player);
        SafeBoxTier tier = equipment == null ? SafeBoxTier.NONE : equipment.safeBoxTier();
        for (int i = 0; i < SafeBoxTier.STORAGE_SIZE; i++) {
            if (tier.isActive(i)) {
                drawSlot(graphics,
                        x + 176 + (i % SafeBoxTier.GRID_COLS) * 18,
                        y + 84 + (i / SafeBoxTier.GRID_COLS) * 18);
            }
        }
        drawSlot(graphics, x + 176, y + 160);
        drawSlot(graphics, x + 194, y + 160);
        drawSlot(graphics, x + 212, y + 160);

        graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("gui.sjzgame.safe_box"), x + 172, y + 66, 0x404040, false);
        graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("gui.sjzgame.equipment"), x + 172, y + 148, 0x404040, false);
    }

    private static void drawSlot(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF8B8B8B);
        graphics.fill(x, y, x + 16, y + 16, 0xFFC6C6C6);
    }
}
