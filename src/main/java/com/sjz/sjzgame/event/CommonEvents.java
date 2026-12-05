package com.sjz.sjzgame.event;

import com.sjz.sjzgame.SJZgame;
import com.sjz.sjzgame.command.SJZCommand;
import com.sjz.sjzgame.grid.GridDetector;
import com.sjz.sjzgame.grid.GridState;
import com.sjz.sjzgame.rarity.RarityReadiness;
import com.sjz.sjzgame.search.ClientSearchState;
import com.sjz.sjzgame.search.SearchManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SJZgame.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CommonEvents {
    private CommonEvents() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        RarityReadiness.onServerStarted(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        SearchManager.clear();
        ClientSearchState.clearAll();
        GridDetector.clearAll();
        GridState.clearAll();
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        RarityReadiness.tick(event.getServer());
        SearchManager.tick(event.getServer());
    }

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SearchManager.open(player, event.getContainer());
        }
    }

    @SubscribeEvent
    public static void onContainerClose(PlayerContainerEvent.Close event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SearchManager.close(player);
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        SJZCommand.register(event.getDispatcher());
    }
}
