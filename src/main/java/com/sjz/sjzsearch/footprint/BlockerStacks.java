package com.sjz.sjzsearch.footprint;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Invisible placeholder stacks that reserve the cells covered by a multi-slot item.
 * They use a vanilla item so they degrade gracefully if this mod is removed.
 */
public final class BlockerStacks {
    public static final String TAG = "SjzSearchBlocker";
    private static final String ID_TAG = "SjzSearchBlockerId";
    private static final AtomicLong IDS = new AtomicLong();

    private BlockerStacks() {
    }

    public static ItemStack create() {
        ItemStack stack = new ItemStack(Items.STRUCTURE_VOID);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean(TAG, true);
        tag.putLong(ID_TAG, IDS.incrementAndGet());
        return stack;
    }

    public static boolean isBlocker(ItemStack stack) {
        return !stack.isEmpty()
                && stack.is(Items.STRUCTURE_VOID)
                && stack.hasTag()
                && stack.getTag() != null
                && stack.getTag().getBoolean(TAG);
    }
}
