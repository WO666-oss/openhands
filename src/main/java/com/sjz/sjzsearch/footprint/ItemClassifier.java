package com.sjz.sjzsearch.footprint;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;

public final class ItemClassifier {
    private ItemClassifier() {
    }

    public static ItemKind classify(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemKind.MISC;
        }
        if (stack.getItem() instanceof BlockItem) {
            return ItemKind.BLOCK;
        }
        if (stack.getItem() instanceof ArmorItem || stack.getItem() instanceof ElytraItem) {
            return ItemKind.ARMOR;
        }
        if (stack.getItem() instanceof SwordItem
                || stack.getItem() instanceof AxeItem
                || stack.getItem() instanceof TridentItem
                || stack.getItem() instanceof BowItem
                || stack.getItem() instanceof CrossbowItem
                || stack.getItem() instanceof ShieldItem) {
            return ItemKind.WEAPON;
        }
        if (stack.getItem() instanceof PickaxeItem
                || stack.getItem() instanceof ShovelItem
                || stack.getItem() instanceof HoeItem
                || stack.isDamageableItem()) {
            return ItemKind.TOOL;
        }
        if (stack.getItem() instanceof BoatItem || stack.getItem() instanceof MinecartItem) {
            return ItemKind.VEHICLE;
        }
        if (stack.isEdible()) {
            return ItemKind.FOOD;
        }
        if (stack.getItem() instanceof PotionItem) {
            return ItemKind.POTION;
        }
        return ItemKind.MISC;
    }
}
