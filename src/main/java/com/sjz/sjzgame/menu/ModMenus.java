package com.sjz.sjzgame.menu;

import com.sjz.sjzgame.SJZgame;
import com.sjz.sjzgame.equipment.BackpackTier;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, SJZgame.MODID);

    public static final RegistryObject<MenuType<BackpackMenu>> BACKPACK = MENUS.register("backpack",
            () -> IForgeMenuType.create((id, inventory, buffer) ->
                    new BackpackMenu(id, inventory, BackpackTier.byLevel(buffer.readVarInt()))));

    private ModMenus() {
    }

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
