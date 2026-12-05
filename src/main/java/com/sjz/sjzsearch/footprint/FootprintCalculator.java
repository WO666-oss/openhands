package com.sjz.sjzsearch.footprint;

import com.sjz.sjzsearch.Config;
import com.sjz.sjzsearch.rarity.RarityBridge;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;

public final class FootprintCalculator {
    private FootprintCalculator() {
    }

    public static ItemFootprint compute(ItemStack stack, int maxWidth, int maxHeight, boolean hotbar) {
        if (stack.isEmpty() || hotbar || !Config.ENABLE_FOOTPRINTS.get()) {
            return ItemFootprint.ONE;
        }

        ItemKind kind = ItemClassifier.classify(stack);
        int width;
        int height;
        switch (kind) {
            case BLOCK -> {
                width = 1;
                height = 1;
            }
            case TOOL -> {
                width = 1;
                height = 2;
            }
            case WEAPON -> {
                if (stack.getItem() instanceof CrossbowItem || stack.getItem() instanceof ShieldItem) {
                    width = 2;
                    height = 2;
                } else if (stack.getItem() instanceof SwordItem || stack.getItem() instanceof TridentItem) {
                    width = 1;
                    height = 3;
                } else {
                    width = 1;
                    height = 2;
                }
            }
            case ARMOR -> {
                width = 2;
                height = 2;
            }
            case VEHICLE -> {
                width = 2;
                height = 2;
            }
            case FOOD, POTION -> {
                width = 1;
                height = 1;
            }
            case MISC -> {
                width = 1;
                height = stack.getMaxStackSize() > 1 ? 1 : 2;
            }
            default -> {
                width = 1;
                height = 1;
            }
        }

        if (Config.RARITY_SCALING.get() && stack.getMaxStackSize() <= 1) {
            int rarity = RarityBridge.getRarity(stack);
            if (rarity >= 7) {
                width += 2;
                height += 2;
            } else if (rarity >= 5) {
                width += 1;
                height += 1;
            } else if (rarity >= 3) {
                width += 1;
            }
        }

        width = Math.max(1, Math.min(width, Math.max(1, maxWidth)));
        height = Math.max(1, Math.min(height, Math.max(1, maxHeight)));
        return new ItemFootprint(width, height);
    }
}
