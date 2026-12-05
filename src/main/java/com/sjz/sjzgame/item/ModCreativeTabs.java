package com.sjz.sjzgame.item;

import com.sjz.sjzgame.SJZgame;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SJZgame.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.sjzgame"))
                    .icon(() -> new ItemStack(ModItems.SAFE_BOX_1.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.SAFE_BOX_1.get());
                        output.accept(ModItems.SAFE_BOX_2.get());
                        output.accept(ModItems.SAFE_BOX_3.get());
                        output.accept(ModItems.SAFE_BOX_4.get());
                        output.accept(ModItems.SAFE_BOX_5.get());
                        output.accept(ModItems.BACKPACK_1.get());
                        output.accept(ModItems.BACKPACK_2.get());
                        output.accept(ModItems.BACKPACK_3.get());
                        output.accept(ModItems.BACKPACK_4.get());
                        output.accept(ModItems.BACKPACK_5.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }
}
