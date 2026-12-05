package com.sjz.sjzgame.command;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.sjz.sjzgame.Config;
import com.sjz.sjzgame.SJZgame;
import com.sjz.sjzgame.footprint.FootprintCalculator;
import com.sjz.sjzgame.footprint.ItemClassifier;
import com.sjz.sjzgame.footprint.ItemFootprint;
import com.sjz.sjzgame.footprint.ItemKind;
import com.sjz.sjzgame.grid.GridDetector;
import com.sjz.sjzgame.grid.GridState;
import com.sjz.sjzgame.rarity.RarityBridge;
import com.sjz.sjzgame.rarity.RarityReadiness;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.file.Files;
import java.nio.file.Path;

public final class SJZCommand {
    private SJZCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("sjzgame")
                .then(Commands.literal("info").executes(context -> info(context.getSource())))
                .then(Commands.literal("reload")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> reload(context.getSource())))
                .then(Commands.literal("export")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> export(context.getSource()))));
    }

    private static int info(CommandSourceStack source) {
        int items = ForgeRegistries.ITEMS.getValues().size();
        source.sendSuccess(() -> Component.translatable("sjzgame.info",
                RarityBridge.isRarityCoreLoaded(),
                RarityReadiness.isReady(),
                RarityBridge.rarityEntryCount(),
                items,
                Config.scanDurationMs(1),
                Config.scanDurationMs(7)), false);
        return 1;
    }

    private static int reload(CommandSourceStack source) {
        RarityBridge.reset();
        RarityBridge.init();
        GridDetector.clearAll();
        GridState.clearAll();
        if (source.getServer() != null) {
            GridState.clearAll();
        }
        source.sendSuccess(() -> Component.translatable("sjzgame.reloaded"), false);
        return 1;
    }

    private static int export(CommandSourceStack source) {
        try {
            JsonArray array = new JsonArray();
            for (Item item : ForgeRegistries.ITEMS.getValues()) {
                ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
                if (id == null) {
                    continue;
                }
                ItemStack stack = item.getDefaultInstance();
                int rarity = RarityBridge.getRarity(stack);
                ItemKind kind = ItemClassifier.classify(stack);
                ItemFootprint footprint = FootprintCalculator.compute(stack, 9, 6, false);
                JsonObject object = new JsonObject();
                object.addProperty("item", id.toString());
                object.addProperty("rarity", rarity);
                object.addProperty("kind", kind.name().toLowerCase());
                object.addProperty("width", footprint.width());
                object.addProperty("height", footprint.height());
                array.add(object);
            }
            JsonObject root = new JsonObject();
            root.addProperty("mod", SJZgame.MODID);
            root.addProperty("raritycoreLoaded", RarityBridge.isRarityCoreLoaded());
            root.add("items", array);
            Path path = source.getServer() != null
                    ? source.getServer().getServerDirectory().toPath()
                    .resolve("config").resolve(SJZgame.MODID).resolve("footprints.json")
                    : Path.of("config", SJZgame.MODID, "footprints.json");
            Files.createDirectories(path.getParent());
            Files.writeString(path, new GsonBuilder().setPrettyPrinting().create().toJson(root));
            source.sendSuccess(() -> Component.translatable("sjzgame.exported", path.toString()), false);
            return 1;
        } catch (Exception exception) {
            SJZgame.LOGGER.error("Failed to export footprints", exception);
            source.sendFailure(Component.translatable("sjzgame.export_failed", String.valueOf(exception.getMessage())));
            return 0;
        }
    }
}
