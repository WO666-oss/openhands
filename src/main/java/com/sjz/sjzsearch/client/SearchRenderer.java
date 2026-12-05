package com.sjz.sjzsearch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sjz.sjzsearch.SJZSearch;
import com.sjz.sjzsearch.footprint.BlockerStacks;
import com.sjz.sjzsearch.footprint.ItemFootprint;
import com.sjz.sjzsearch.grid.Grid;
import com.sjz.sjzsearch.grid.GridDetector;
import com.sjz.sjzsearch.grid.GridState;
import com.sjz.sjzsearch.rarity.RarityBridge;
import com.sjz.sjzsearch.search.ClientSearchState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class SearchRenderer {
    private static final ResourceLocation MAGNIFIER =
            new ResourceLocation(SJZSearch.MODID, "textures/gui/magnifier.png");

    private SearchRenderer() {
    }

    public static boolean renderSlot(GuiGraphics graphics, Slot slot, AbstractContainerMenu menu) {
        Grid grid = GridDetector.gridForSlot(menu, slot.index);
        if (grid == null || !grid.footprintEnabled) {
            return false;
        }
        ItemStack stack = slot.getItem();
        if (BlockerStacks.isBlocker(stack)) {
            return true;
        }
        GridState state = GridState.of(grid);
        Integer owner = state.ownerOf(slot.index);
        if (owner == null) {
            return false;
        }
        if (owner != slot.index) {
            return true;
        }
        boolean revealed = !grid.searchable || ClientSearchState.isRevealed(menu.containerId, slot.index);
        if (!revealed) {
            drawSearchOverlay(graphics, slot, menu.containerId);
            return true;
        }
        ItemFootprint footprint = state.footprintOf(slot.index);
        if (footprint != null && footprint.isMultiSlot()) {
            drawScaledItem(graphics, slot, stack, footprint);
            return true;
        }
        return false;
    }

    public static Slot mapHovered(AbstractContainerMenu menu, Slot found) {
        if (found == null) {
            return null;
        }
        if (BlockerStacks.isBlocker(found.getItem())) {
            return null;
        }
        Grid grid = GridDetector.gridForSlot(menu, found.index);
        if (grid == null || !grid.footprintEnabled) {
            return found;
        }
        GridState state = GridState.of(grid);
        Integer owner = state.ownerOf(found.index);
        if (owner == null) {
            return found;
        }
        Slot origin = menu.getSlot(owner);
        if (grid.searchable && !ClientSearchState.isRevealed(menu.containerId, owner)) {
            return null;
        }
        return origin;
    }

    private static void drawScaledItem(GuiGraphics graphics, Slot slot, ItemStack stack, ItemFootprint footprint) {
        int width = 18 * footprint.width();
        int height = 18 * footprint.height();
        float scale = Math.min(footprint.width(), footprint.height()) >= 2
                ? Math.min(footprint.width(), footprint.height()) * 0.85F
                : 1.0F;
        float renderedSize = 16.0F * scale;
        float offsetX = (width - 2 - renderedSize) / 2.0F;
        float offsetY = (height - 2 - renderedSize) / 2.0F;

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(slot.x + offsetX, slot.y + offsetY, 0.0F);
        pose.scale(scale, scale, 1.0F);
        pose.translate(-slot.x, -slot.y, 0.0F);
        graphics.renderItem(stack, slot.x, slot.y);
        pose.popPose();
        graphics.renderItemDecorations(Minecraft.getInstance().font, stack,
                slot.x + width - 16, slot.y + height - 16);
    }

    private static void drawSearchOverlay(GuiGraphics graphics, Slot slot, int containerId) {
        int x = slot.x;
        int y = slot.y;
        graphics.fill(x, y, x + 16, y + 16, 0xC8101418);

        int rarity = ClientSearchState.rarity(containerId, slot.index);
        float progress = Math.max(0.0F, ClientSearchState.progress(containerId, slot.index));
        int color = RarityBridge.color(rarity);

        long now = System.currentTimeMillis();
        float angle = (now % 1400L) / 1400.0F * 360.0F;
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x + 8.0F, y + 8.0F, 200.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        graphics.blit(MAGNIFIER, -8, -8, 0.0F, 0.0F, 16, 16, 16, 16);
        pose.popPose();

        int cx = x + 8;
        int cy = y + 8;
        int segments = 20;
        int filled = Math.round(progress * segments);
        for (int i = 0; i < segments; i++) {
            double angleRadians = Math.PI * 2.0D * i / segments - Math.PI / 2.0D;
            int px = cx + (int) Math.round(9.0D * Math.cos(angleRadians)) - 1;
            int py = cy + (int) Math.round(9.0D * Math.sin(angleRadians)) - 1;
            int segmentColor = i < filled ? color : 0x55303030;
            graphics.fill(px, py, px + 2, py + 2, segmentColor);
        }
    }
}
