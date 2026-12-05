package com.sjz.sjzgame.search;

import com.sjz.sjzgame.Config;
import com.sjz.sjzgame.grid.Grid;
import com.sjz.sjzgame.grid.GridDetector;
import com.sjz.sjzgame.network.Network;
import com.sjz.sjzgame.network.SearchSyncPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.HashSet;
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
        SearchMemoryData data = SearchMemoryData.get(player.server);
        String key = ContainerKey.of(menu);
        SearchMemoryData.ContainerMemory memory = data.memory(key);
        int opens = memory.opens();
        float speed = opens <= 0 ? 1.0F : Math.max(0.1F, 1.0F - opens * 0.1F);
        if (opens >= 9) {
            speed = 0.0F;
        }
        SearchProfile profile = new SearchProfile(speed, new HashSet<>(memory.seen()));
        SearchSession session = new SearchSession(menu, grid, System.currentTimeMillis(), profile);
        SESSIONS.put(player.getUUID(), session);
        memory.markOpened();
        remember(data, memory, grid);
        send(player, session);
    }

    public static void close(ServerPlayer player) {
        SearchSession session = SESSIONS.remove(player.getUUID());
        if (session != null && player.server != null) {
            remember(player.server, session);
        }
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
                remember(server, session);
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

    private static void remember(MinecraftServer server, SearchSession session) {
        SearchMemoryData data = SearchMemoryData.get(server);
        SearchMemoryData.ContainerMemory memory = data.memory(ContainerKey.of(session.menu()));
        remember(data, memory, session.grid());
    }

    private static void remember(SearchMemoryData data, SearchMemoryData.ContainerMemory memory, Grid grid) {
        for (int row = 0; row < grid.rows; row++) {
            for (int col = 0; col < grid.cols; col++) {
                Slot slot = grid.slots[row][col];
                if (slot != null && !slot.getItem().isEmpty()) {
                    memory.seen().add(SearchKeys.of(slot.getItem()));
                }
            }
        }
        data.setDirty();
    }
}
