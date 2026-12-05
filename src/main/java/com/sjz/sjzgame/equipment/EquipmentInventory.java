package com.sjz.sjzgame.equipment;

import com.sjz.sjzgame.footprint.FootprintContainer;
import com.sjz.sjzgame.footprint.NoSearchContainer;
import com.sjz.sjzgame.item.BackpackItem;
import com.sjz.sjzgame.item.SafeBoxItem;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Player equipment: safe box, backpack and utility slot. The safe box and
 * backpack contents live in this capability while equipped and are written
 * back into the item stack when it is removed.
 */
public final class EquipmentInventory implements Container {
    public static final int SAFE_BOX = 0;
    public static final int BACKPACK = 1;
    public static final int UTILITY = 2;

    private final Player player;
    private final NonNullList<ItemStack> equipment = NonNullList.withSize(3, ItemStack.EMPTY);
    private final SafeBoxStorage safeBoxStorage = new SafeBoxStorage(this);
    private final BackpackStorage backpackStorage = new BackpackStorage(this);
    private Runnable dirty = () -> {
    };

    public EquipmentInventory(Player player) {
        this.player = player;
    }

    public void setDirtyCallback(Runnable dirty) {
        this.dirty = dirty;
    }

    public SafeBoxStorage safeBoxStorage() {
        return safeBoxStorage;
    }

    public BackpackStorage backpackStorage() {
        return backpackStorage;
    }

    public ItemStack safeBox() {
        return equipment.get(SAFE_BOX);
    }

    public ItemStack backpack() {
        return equipment.get(BACKPACK);
    }

    public ItemStack utility() {
        return equipment.get(UTILITY);
    }

    public SafeBoxTier safeBoxTier() {
        return equipment.get(SAFE_BOX).getItem() instanceof SafeBoxItem item
                ? item.tier() : SafeBoxTier.NONE;
    }

    public BackpackTier backpackTier() {
        return equipment.get(BACKPACK).getItem() instanceof BackpackItem item
                ? item.tier() : BackpackTier.NONE;
    }

    public void saveBackpackTo(ItemStack stack) {
        saveBackpack(stack);
    }

    public void clearBackpackAfterDrop() {
        equipment.set(BACKPACK, ItemStack.EMPTY);
        backpackStorage.clearContent();
        setChanged();
    }

    public void copyFrom(EquipmentInventory old, boolean wasDeath) {
        for (int i = 0; i < equipment.size(); i++) {
            equipment.set(i, old.equipment.get(i).copy());
        }
        safeBoxStorage.copyFrom(old.safeBoxStorage);
        if (wasDeath) {
            equipment.set(BACKPACK, ItemStack.EMPTY);
            backpackStorage.clearContent();
        } else {
            backpackStorage.copyFrom(old.backpackStorage);
        }
        setChanged();
    }

    public CompoundTag serializeNbt() {
        CompoundTag tag = new CompoundTag();
        if (!equipment.get(SAFE_BOX).isEmpty()) {
            tag.put("SafeBox", equipment.get(SAFE_BOX).save(new CompoundTag()));
        }
        if (!equipment.get(BACKPACK).isEmpty()) {
            tag.put("Backpack", equipment.get(BACKPACK).save(new CompoundTag()));
        }
        if (!equipment.get(UTILITY).isEmpty()) {
            tag.put("Utility", equipment.get(UTILITY).save(new CompoundTag()));
        }
        CompoundTag safeBoxItems = new CompoundTag();
        safeBoxStorage.saveTo(safeBoxItems);
        tag.put("SafeBoxItems", safeBoxItems);
        CompoundTag backpackItems = new CompoundTag();
        backpackStorage.saveTo(backpackItems);
        tag.put("BackpackItems", backpackItems);
        return tag;
    }

    public void deserializeNbt(CompoundTag tag) {
        equipment.set(SAFE_BOX, ItemStack.of(tag.getCompound("SafeBox")));
        equipment.set(BACKPACK, ItemStack.of(tag.getCompound("Backpack")));
        equipment.set(UTILITY, ItemStack.of(tag.getCompound("Utility")));
        stripContents(equipment.get(SAFE_BOX));
        stripContents(equipment.get(BACKPACK));
        safeBoxStorage.loadFrom(tag.getCompound("SafeBoxItems"));
        backpackStorage.loadFrom(tag.getCompound("BackpackItems"));
        setChanged();
    }

    private static void stripContents(ItemStack stack) {
        if (!stack.isEmpty() && stack.hasTag()) {
            stack.getTag().remove("Items");
        }
    }

    @Override
    public int getContainerSize() {
        return equipment.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : equipment) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < equipment.size() ? equipment.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot < 0 || slot >= equipment.size() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = equipment.get(slot);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack result = stack.split(amount);
        if (stack.isEmpty()) {
            equipment.set(slot, ItemStack.EMPTY);
        }
        setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot < 0 || slot >= equipment.size()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = equipment.get(slot);
        equipment.set(slot, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= equipment.size()) {
            return;
        }
        ItemStack old = equipment.get(slot);
        if (old == stack) {
            return;
        }
        if (slot == SAFE_BOX) {
            if (!old.isEmpty()) {
                saveSafeBox(old);
            }
            safeBoxStorage.clearContent();
            equipment.set(slot, stack);
            if (stack.getItem() instanceof SafeBoxItem) {
                loadSafeBox(stack);
            }
            ejectInactiveSafeBox();
        } else if (slot == BACKPACK) {
            if (!old.isEmpty()) {
                saveBackpack(old);
            }
            backpackStorage.clearContent();
            equipment.set(slot, stack);
            if (stack.getItem() instanceof BackpackItem) {
                loadBackpack(stack);
            }
            ejectInactiveBackpack();
        } else {
            equipment.set(slot, stack);
        }
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return player == this.player && !player.isRemoved();
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < equipment.size(); i++) {
            setItem(i, ItemStack.EMPTY);
        }
    }

    @Override
    public void setChanged() {
        dirty.run();
    }

    private void saveSafeBox(ItemStack stack) {
        if (stack.getItem() instanceof SafeBoxItem) {
            safeBoxStorage.saveTo(stack.getOrCreateTag());
        }
    }

    private void loadSafeBox(ItemStack stack) {
        if (stack.hasTag()) {
            CompoundTag tag = stack.getTag();
            safeBoxStorage.loadFrom(tag);
            tag.remove("Items");
        }
    }

    private void saveBackpack(ItemStack stack) {
        if (stack.getItem() instanceof BackpackItem) {
            backpackStorage.saveTo(stack.getOrCreateTag());
        }
    }

    private void loadBackpack(ItemStack stack) {
        if (stack.hasTag()) {
            CompoundTag tag = stack.getTag();
            backpackStorage.loadFrom(tag);
            tag.remove("Items");
        }
    }

    private void ejectInactiveSafeBox() {
        if (player.level().isClientSide()) {
            return;
        }
        SafeBoxTier tier = safeBoxTier();
        for (int i = 0; i < SafeBoxTier.STORAGE_SIZE; i++) {
            if (!tier.isActive(i) && !safeBoxStorage.getItem(i).isEmpty()) {
                giveOrDrop(safeBoxStorage.removeItemNoUpdate(i));
            }
        }
    }

    private void ejectInactiveBackpack() {
        if (player.level().isClientSide()) {
            return;
        }
        BackpackTier tier = backpackTier();
        for (int i = tier.capacity(); i < BackpackTier.STORAGE_SIZE; i++) {
            if (!backpackStorage.getItem(i).isEmpty()) {
                giveOrDrop(backpackStorage.removeItemNoUpdate(i));
            }
        }
    }

    private void giveOrDrop(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    public static class SafeBoxStorage implements Container, FootprintContainer, NoSearchContainer {
        private final EquipmentInventory parent;
        private final NonNullList<ItemStack> items =
                NonNullList.withSize(SafeBoxTier.STORAGE_SIZE, ItemStack.EMPTY);

        SafeBoxStorage(EquipmentInventory parent) {
            this.parent = parent;
        }

        public SafeBoxTier tier() {
            return parent.safeBoxTier();
        }

        public void copyFrom(SafeBoxStorage other) {
            for (int i = 0; i < items.size(); i++) {
                items.set(i, other.items.get(i).copy());
            }
        }

        public void saveTo(CompoundTag tag) {
            ContainerHelper.saveAllItems(tag, items);
        }

        public void loadFrom(CompoundTag tag) {
            clearContent();
            ContainerHelper.loadAllItems(tag, items);
        }

        @Override
        public int getContainerSize() {
            return items.size();
        }

        @Override
        public boolean isEmpty() {
            for (ItemStack stack : items) {
                if (!stack.isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            return slot >= 0 && slot < items.size() ? items.get(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            if (slot < 0 || slot >= items.size() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = items.get(slot);
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            ItemStack result = stack.split(amount);
            if (stack.isEmpty()) {
                items.set(slot, ItemStack.EMPTY);
            }
            setChanged();
            return result;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            if (slot < 0 || slot >= items.size()) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = items.get(slot);
            items.set(slot, ItemStack.EMPTY);
            return stack;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            if (slot >= 0 && slot < items.size()) {
                items.set(slot, stack);
                setChanged();
            }
        }

        @Override
        public boolean stillValid(Player player) {
            return parent.stillValid(player);
        }

        @Override
        public void clearContent() {
            items.clear();
        }

        @Override
        public void setChanged() {
            parent.setChanged();
        }
    }

    public static class BackpackStorage implements Container, NoSearchContainer {
        private final EquipmentInventory parent;
        private final NonNullList<ItemStack> items =
                NonNullList.withSize(BackpackTier.STORAGE_SIZE, ItemStack.EMPTY);

        BackpackStorage(EquipmentInventory parent) {
            this.parent = parent;
        }

        public BackpackTier tier() {
            return parent.backpackTier();
        }

        public void copyFrom(BackpackStorage other) {
            for (int i = 0; i < items.size(); i++) {
                items.set(i, other.items.get(i).copy());
            }
        }

        public void saveTo(CompoundTag tag) {
            ContainerHelper.saveAllItems(tag, items);
        }

        public void loadFrom(CompoundTag tag) {
            clearContent();
            ContainerHelper.loadAllItems(tag, items);
        }

        @Override
        public int getContainerSize() {
            return items.size();
        }

        @Override
        public boolean isEmpty() {
            for (ItemStack stack : items) {
                if (!stack.isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            return slot >= 0 && slot < items.size() ? items.get(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            if (slot < 0 || slot >= items.size() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = items.get(slot);
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            ItemStack result = stack.split(amount);
            if (stack.isEmpty()) {
                items.set(slot, ItemStack.EMPTY);
            }
            setChanged();
            return result;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            if (slot < 0 || slot >= items.size()) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = items.get(slot);
            items.set(slot, ItemStack.EMPTY);
            return stack;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            if (slot >= 0 && slot < items.size()) {
                items.set(slot, stack);
                setChanged();
            }
        }

        @Override
        public boolean stillValid(Player player) {
            return parent.stillValid(player);
        }

        @Override
        public void clearContent() {
            items.clear();
        }

        @Override
        public void setChanged() {
            parent.setChanged();
        }
    }
}
