package com.sjz.sjzsearch.rarity;

import com.sjz.sjzsearch.SJZSearch;
import com.sjz.sjzsearch.footprint.FootprintEnforcer;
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
            SJZSearch.LOGGER.info("RarityCore not present; using vanilla rarity fallback");
        } else {
            SJZSearch.LOGGER.info("Waiting for RarityCore auto-rarity scan to finish before indexing item sizes");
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
            SJZSearch.LOGGER.info("RarityCore scan finished; waiting for its configuration reload");
        }
        int count = RarityBridge.rarityEntryCount();
        if (count != lastCount) {
            lastCount = count;
            if (com.sjz.sjzsearch.Config.DEBUG_LOGGING.get()) {
                SJZSearch.LOGGER.info("RarityCore entry count changed to {}", count);
            }
        }
        if (now - serverStart < 8000) {
            return;
        }
        if (sawCalculating && now - calcFinishedAt < 12000) {
            return;
        }
        ready = true;
        SJZSearch.LOGGER.info("RarityCore values are ready; {} rarity entries available", count);
        FootprintEnforcer.rebalanceAll(server);
        if (server != null) {
            server.getPlayerList().broadcastSystemMessage(Component.translatable("sjzsearch.rarity_ready", count), false);
        }
    }

    public static boolean isReady() {
        return ready;
    }
}
