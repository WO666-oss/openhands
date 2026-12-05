package com.sjz.sjzgame.client;

import com.sjz.sjzgame.SJZgame;
import com.sjz.sjzgame.network.Network;
import com.sjz.sjzgame.network.OpenBackpackPacket;
import com.sjz.sjzgame.search.ClientSearchState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SJZgame.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientEvents {
    private static AbstractContainerMenu lastMenu;

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }
        AbstractContainerMenu menu = screen.getMenu();
        if (menu != lastMenu) {
            if (lastMenu != null) {
                ClientSearchState.clear(lastMenu.containerId);
            }
            lastMenu = menu;
        }
        ClientSearchState.initFallback(menu);
    }

    @SubscribeEvent
    public static void onScreenClosing(ScreenEvent.Closing event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> screen) {
            ClientSearchState.clear(screen.getMenu().containerId);
            if (lastMenu == screen.getMenu()) {
                lastMenu = null;
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        while (ClientModEvents.OPEN_BACKPACK.consumeClick()) {
            Network.CHANNEL.sendToServer(new OpenBackpackPacket());
        }
        if (Minecraft.getInstance().screen == null) {
            ClientSearchState.clearAll();
            lastMenu = null;
        }
    }
}
