package com.sjz.sjzgame.network;

import com.sjz.sjzgame.equipment.BackpackTier;
import com.sjz.sjzgame.equipment.EquipmentEvents;
import com.sjz.sjzgame.equipment.EquipmentInventory;
import com.sjz.sjzgame.menu.BackpackMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record OpenBackpackPacket() {
    public static void encode(OpenBackpackPacket packet, FriendlyByteBuf buffer) {
    }

    public static OpenBackpackPacket decode(FriendlyByteBuf buffer) {
        return new OpenBackpackPacket();
    }

    public static void handle(OpenBackpackPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            EquipmentInventory equipment = EquipmentEvents.get(player);
            if (equipment == null) {
                return;
            }
            BackpackTier tier = equipment.backpackTier();
            if (tier == BackpackTier.NONE) {
                player.displayClientMessage(Component.translatable("message.sjzgame.no_backpack"), true);
                return;
            }
            NetworkHooks.openScreen(player, new SimpleMenuProvider(
                            (id, inventory, p) -> new BackpackMenu(id, inventory, tier, equipment.backpackStorage()),
                            Component.translatable("container.sjzgame.backpack")),
                    buffer -> buffer.writeVarInt(tier.level()));
        });
        context.setPacketHandled(true);
    }
}
