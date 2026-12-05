package com.sjz.sjzgame.equipment;

import com.sjz.sjzgame.SJZgame;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SJZgame.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EquipmentEvents {
    private EquipmentEvents() {
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player player) {
            EquipmentProvider provider = new EquipmentProvider(new EquipmentInventory(player));
            event.addCapability(new ResourceLocation(SJZgame.MODID, "equipment"), provider);
        }
    }

    public static EquipmentInventory get(Player player) {
        return player.getCapability(ModCapabilities.EQUIPMENT).orElse(null);
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        EquipmentInventory old = get(event.getOriginal());
        EquipmentInventory now = get(event.getEntity());
        if (old != null && now != null) {
            now.copyFrom(old, event.isWasDeath());
        }
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void drops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        EquipmentInventory equipment = get(player);
        if (equipment == null) {
            return;
        }
        ItemStack backpack = equipment.backpack();
        if (!backpack.isEmpty()) {
            equipment.saveBackpackTo(backpack);
            drop(player, event, backpack.copy());
            equipment.clearBackpackAfterDrop();
        }
        ItemStack utility = equipment.utility();
        if (!utility.isEmpty()) {
            drop(player, event, utility.copy());
            equipment.setItem(EquipmentInventory.UTILITY, ItemStack.EMPTY);
        }
    }

    private static void drop(ServerPlayer player, LivingDropsEvent event, ItemStack stack) {
        ItemEntity entity = new ItemEntity(player.level(),
                player.getX(), player.getY() + 0.5D, player.getZ(), stack);
        entity.setDefaultPickUpDelay();
        event.getDrops().add(entity);
    }
}
