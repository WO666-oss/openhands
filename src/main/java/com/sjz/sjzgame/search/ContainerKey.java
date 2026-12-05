package com.sjz.sjzgame.search;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.lang.reflect.Field;

/** Stable key for remembering how often a container has been searched. */
public final class ContainerKey {
    private ContainerKey() {
    }

    public static String of(AbstractContainerMenu menu) {
        if (menu == null || menu.slots.isEmpty()) {
            return "none";
        }
        Container container = menu.getSlot(0).container;
        String single = blockKey(container);
        if (single != null) {
            return single;
        }
        String compound = compoundKey(container);
        if (compound != null) {
            return compound;
        }
        return "identity:" + System.identityHashCode(container);
    }

    private static String blockKey(Container container) {
        if (container instanceof BlockEntity blockEntity && blockEntity.getLevel() != null) {
            return blockEntity.getLevel().dimension().location() + ":"
                    + blockEntity.getBlockPos().asLong();
        }
        return null;
    }

    private static String compoundKey(Container container) {
        if (container == null) {
            return null;
        }
        try {
            Field first = container.getClass().getDeclaredField("container1");
            Field second = container.getClass().getDeclaredField("container2");
            first.setAccessible(true);
            second.setAccessible(true);
            String a = blockKey((Container) first.get(container));
            String b = blockKey((Container) second.get(container));
            if (a != null && b != null) {
                return a.compareTo(b) <= 0 ? a + "+" + b : b + "+" + a;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
