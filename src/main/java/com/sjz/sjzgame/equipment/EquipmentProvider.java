package com.sjz.sjzgame.equipment;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;

import javax.annotation.Nullable;

public final class EquipmentProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
    private final EquipmentInventory inventory;
    private final LazyOptional<EquipmentInventory> optional;

    public EquipmentProvider(EquipmentInventory inventory) {
        this.inventory = inventory;
        this.optional = LazyOptional.of(() -> inventory);
        inventory.setDirtyCallback(() -> {
        });
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
        return capability == ModCapabilities.EQUIPMENT ? optional.cast() : LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return inventory.serializeNbt();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        inventory.deserializeNbt(nbt);
    }
}
