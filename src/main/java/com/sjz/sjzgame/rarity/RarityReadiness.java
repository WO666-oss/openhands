package com.sjz.sjzgame.rarity;

import com.sjz.sjzgame.SJZgame;
import com.sjz.sjzgame.grid.GridState;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public final class RarityReadiness {
    private static volatile boolean ready = true;
    private static long serverStart;
    private static boolean sawCalculating;
    private static long calcFinishedAt;
    private static int lastCount = -1;
    private static int ticks;

    private RarityReadiness() {
    }

    public static void onServerStarted(MinecraftServer server) {
        serverStart = System.currentTimeMillis();
        sawCalculating = false;
        calcFinishedAt = 0L;
        lastCount = -1;
        ticks = 0;
        ready = !RarityBridge.isRarityCoreLoaded();
        if (ready) {
            SJZgame.LOGGER.info("RarityCore not present; using vanilla rarity fallback");
        } else {
            SJZgame.LOGGER.info("Waiting for RarityCore auto-rarity scan to finish before indexing item sizes");
        }
    }

    public static void tick(MinecraftServer server) {
        if (ready) {
            return;
        }
        ticks++;
        if (ticks % 20 != 0) {
            return;
        }
        long now = System.currentTimeMillis();
        if (RarityBridge.isCalculating()) {
            sawCalculating = true;
            calcFinishedAt = 0L;
            return;
        }
        if (sawCalculating && calcFinishedAt == 0L) {
            calcFinishedAt = now;
            SJZgame.LOGGER.info("RarityCore scan finished; waiting for its configuration reload");
        }
        int count = RarityBridge.rarityEntryCount();
        if (count != lastCount) {
            lastCount = count;
            if (com.sjz.sjzgame.Config.DEBUG_LOGGING.get()) {
                SJZgame.LOGGER.info("RarityCore entry count changed to {}", count);
            }
        }
        if (now - serverStart < 8000) {
            return;
        }
        if (sawCalculating && now - calcFinishedAt < 12000) {
            return;
        }
        ready = true;
        SJZgame.LOGGER.info("RarityCore values are ready; {} rarity entries available", count);
        GridState.clearAll();
        if (server != null) {
            server.getPlayerList().broadcastSystemMessage(Component.translatable("sjzgame.rarity_ready", count), false);
        }
    }

    public static boolean isReady() {
        return ready;
    }
}
