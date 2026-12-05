package com.sjz.sjzgame;

import com.mojang.logging.LogUtils;
import com.sjz.sjzgame.item.ModCreativeTabs;
import com.sjz.sjzgame.item.ModItems;
import com.sjz.sjzgame.menu.ModMenus;
import com.sjz.sjzgame.network.Network;
import com.sjz.sjzgame.rarity.RarityBridge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(SJZgame.MODID)
public final class SJZgame {
    public static final String MODID = "sjzgame";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SJZgame() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(modBus);
        ModCreativeTabs.register(modBus);
        ModMenus.register(modBus);
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            RarityBridge.init();
            Network.register();
        });
    }
}
