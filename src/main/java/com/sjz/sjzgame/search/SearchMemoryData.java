package com.sjz.sjzgame.search;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Persistent per-container search history. Re-opened containers scan faster. */
public final class SearchMemoryData extends SavedData {
    public static final String DATA_NAME = "sjzgame_search_memory";
    private final Map<String, ContainerMemory> memories = new HashMap<>();

    public static SearchMemoryData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                SearchMemoryData::load, SearchMemoryData::new, DATA_NAME);
    }

    public ContainerMemory memory(String key) {
        return memories.computeIfAbsent(key, ignored -> new ContainerMemory());
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag containers = new CompoundTag();
        for (Map.Entry<String, ContainerMemory> entry : memories.entrySet()) {
            CompoundTag container = new CompoundTag();
            container.putInt("opens", entry.getValue().opens);
            ListTag seen = new ListTag();
            for (String key : entry.getValue().seen) {
                seen.add(StringTag.valueOf(key));
            }
            container.put("seen", seen);
            containers.put(entry.getKey(), container);
        }
        tag.put("containers", containers);
        return tag;
    }

    public static SearchMemoryData load(CompoundTag tag) {
        SearchMemoryData data = new SearchMemoryData();
        CompoundTag containers = tag.getCompound("containers");
        for (String key : containers.getAllKeys()) {
            CompoundTag container = containers.getCompound(key);
            ContainerMemory memory = new ContainerMemory();
            memory.opens = container.getInt("opens");
            ListTag seen = container.getList("seen", 8);
            for (int i = 0; i < seen.size(); i++) {
                memory.seen.add(seen.getString(i));
            }
            data.memories.put(key, memory);
        }
        return data;
    }

    public static final class ContainerMemory {
        private int opens;
        private final Set<String> seen = new HashSet<>();

        public int opens() {
            return opens;
        }

        public Set<String> seen() {
            return seen;
        }

        public void markOpened() {
            opens++;
        }
    }
}
