package com.sjz.sjzsearch.event;

import com.sjz.sjzsearch.SJZSearch;
import com.sjz.sjzsearch.command.SJZCommand;
import com.sjz.sjzsearch.footprint.BlockerStacks;
import com.sjz.sjzsearch.footprint.FootprintEnforcer;
import com.sjz.sjzsearch.grid.GridDetector;
import com.sjz.sjzsearch.grid.GridState;
import com.sjz.sjzsearch.rarity.RarityReadiness;
import com.sjz.sjzsearch.search.ClientSearchState;
import com.sjz.sjzsearch.search.SearchManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SJZSearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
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
        FootprintEnforcer.tick(event.getServer());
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
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ItemEntity itemEntity
                && BlockerStacks.isBlocker(itemEntity.getItem())) {
            event.setCanceled(true);
            itemEntity.discard();
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        SJZCommand.register(event.getDispatcher());
    }
}
