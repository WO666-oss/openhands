package com.sjz.sjzgame.item;

import com.sjz.sjzgame.SJZgame;
import com.sjz.sjzgame.equipment.BackpackTier;
import com.sjz.sjzgame.equipment.SafeBoxTier;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SJZgame.MODID);

    public static final RegistryObject<Item> SAFE_BOX_1 = safeBox(1, SafeBoxTier.T1);
    public static final RegistryObject<Item> SAFE_BOX_2 = safeBox(2, SafeBoxTier.T2);
    public static final RegistryObject<Item> SAFE_BOX_3 = safeBox(3, SafeBoxTier.T3);
    public static final RegistryObject<Item> SAFE_BOX_4 = safeBox(4, SafeBoxTier.T4);
    public static final RegistryObject<Item> SAFE_BOX_5 = safeBox(5, SafeBoxTier.T5);

    public static final RegistryObject<Item> BACKPACK_1 = backpack(1, BackpackTier.T1);
    public static final RegistryObject<Item> BACKPACK_2 = backpack(2, BackpackTier.T2);
    public static final RegistryObject<Item> BACKPACK_3 = backpack(3, BackpackTier.T3);
    public static final RegistryObject<Item> BACKPACK_4 = backpack(4, BackpackTier.T4);
    public static final RegistryObject<Item> BACKPACK_5 = backpack(5, BackpackTier.T5);

    private ModItems() {
    }

    private static RegistryObject<Item> safeBox(int number, SafeBoxTier tier) {
        return ITEMS.register("safe_box_" + number,
                () -> new SafeBoxItem(tier, new Item.Properties().stacksTo(1)));
    }

    private static RegistryObject<Item> backpack(int number, BackpackTier tier) {
        return ITEMS.register("backpack_" + number,
                () -> new BackpackItem(tier, new Item.Properties().stacksTo(1)));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
