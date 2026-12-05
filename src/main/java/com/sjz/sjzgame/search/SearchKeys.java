package com.sjz.sjzgame.search;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

public final class SearchKeys {
    private SearchKeys() {
    }

    public static String of(ItemStack stack) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        String item = id == null ? "unknown" : id.toString();
        String tag = stack.getTag() == null ? "" : stack.getTag().toString();
        return item + "|" + tag;
    }
}
