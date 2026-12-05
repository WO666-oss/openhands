package com.sjz.sjzsearch.search;

import com.sjz.sjzsearch.Config;
import com.sjz.sjzsearch.footprint.FootprintEnforcer;
import com.sjz.sjzsearch.grid.Grid;
import com.sjz.sjzsearch.grid.GridDetector;
import com.sjz.sjzsearch.network.Network;
import com.sjz.sjzsearch.network.SearchSyncPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class SearchManager {
    private static final Map<UUID, SearchSession> SESSIONS = new HashMap<>();
    private static int tickCounter;

    private SearchManager() {
    }

    public static void open(ServerPlayer player, AbstractContainerMenu menu) {
        close(player);
        FootprintEnforcer.rebalanceMenu(menu);
        Grid grid = GridDetector.searchableGrid(menu);
        if (grid == null) {
            return;
        }
        if (!Config.SEARCH_ENABLED.get()) {
            // Clear any client-side fallback schedule when the server disables searching.
            Network.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                    new SearchSyncPacket(menu.containerId, java.util.List.of()));
            return;
        }
        SearchSession session = new SearchSession(menu, grid, System.currentTimeMillis());
        SESSIONS.put(player.getUUID(), session);
        send(player, session);
    }

    public static void close(ServerPlayer player) {
        SESSIONS.remove(player.getUUID());
    }

    public static void tick(MinecraftServer server) {
        if (SESSIONS.isEmpty()) {
            return;
        }
        tickCounter++;
        boolean doRefresh = tickCounter % 10 == 0;
        Iterator<Map.Entry<UUID, SearchSession>> iterator = SESSIONS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, SearchSession> entry = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            SearchSession session = entry.getValue();
            if (player == null || player.containerMenu != session.menu()) {
                iterator.remove();
                continue;
            }
            if (doRefresh && session.refresh()) {
                send(player, session);
            }
        }
    }

    public static boolean isLocked(ServerPlayer player, AbstractContainerMenu menu, int slotIndex) {
        SearchSession session = SESSIONS.get(player.getUUID());
        if (session == null || session.menu() != menu) {
            return false;
        }
        return session.isLocked(slotIndex, System.currentTimeMillis());
    }

    public static void send(ServerPlayer player, SearchSession session) {
        Network.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new SearchSyncPacket(session.menu().containerId, session.snapshot()));
    }

    public static void clear() {
        SESSIONS.clear();
    }
}
