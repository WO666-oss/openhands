package com.sjz.sjzsearch.network;

import com.sjz.sjzsearch.SJZSearch;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Network {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SJZSearch.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals);

    private Network() {
    }

    public static void register() {
        CHANNEL.registerMessage(0, SearchSyncPacket.class,
                SearchSyncPacket::encode,
                SearchSyncPacket::decode,
                SearchSyncPacket::handle);
    }
}
