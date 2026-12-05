package com.sjz.sjzsearch;

import com.mojang.logging.LogUtils;
import com.sjz.sjzsearch.network.Network;
import com.sjz.sjzsearch.rarity.RarityBridge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(SJZSearch.MODID)
public final class SJZSearch {
    public static final String MODID = "sjzsearch";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SJZSearch() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            RarityBridge.init();
            Network.register();
        });
    }
}
