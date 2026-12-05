package com.sjz.sjzsearch.network;

import com.sjz.sjzsearch.search.ClientSearchState;
import com.sjz.sjzsearch.search.SearchEntryData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record SearchSyncPacket(int containerId, List<SearchEntryData> entries) {
    public static void encode(SearchSyncPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.containerId);
        buffer.writeVarInt(packet.entries.size());
        for (SearchEntryData entry : packet.entries) {
            buffer.writeVarInt(entry.slotIndex());
            buffer.writeVarInt(entry.delayMs());
            buffer.writeVarInt(entry.durationMs());
            buffer.writeVarInt(entry.rarity());
        }
    }

    public static SearchSyncPacket decode(FriendlyByteBuf buffer) {
        int containerId = buffer.readVarInt();
        int size = buffer.readVarInt();
        List<SearchEntryData> entries = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            entries.add(new SearchEntryData(
                    buffer.readVarInt(),
                    buffer.readVarInt(),
                    buffer.readVarInt(),
                    buffer.readVarInt()));
        }
        return new SearchSyncPacket(containerId, entries);
    }

    public static void handle(SearchSyncPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> ClientSearchState.accept(packet.containerId, packet.entries));
        context.setPacketHandled(true);
    }
}
