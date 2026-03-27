package com.eaglestudios;

import com.eaglestudios.data.Arena;
import lombok.RequiredArgsConstructor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class ArenaManager {

    private final LuckyBlockRace plugin;
    private final Map<String, Arena> arenas = new HashMap<>();

    public void loadArenas() {
        File arenasFolder = new File(plugin.getDataFolder(), "arenas");
        if (!arenasFolder.exists()) {
            arenasFolder.mkdirs();
        }

        File[] files = arenasFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files != null) {
            for (File file : files) {
                FileConfiguration config = YamlConfiguration.loadConfiguration(file);
                Arena arena = config.getObject("arena", Arena.class);
                if (arena != null) {
                    arenas.put(arena.getName(), arena);
                }
            }
        }
    }

    public void saveArena(Arena arena) {
        File arenasFolder = new File(plugin.getDataFolder(), "arenas");
        if (!arenasFolder.exists()) {
            arenasFolder.mkdirs();
        }

        File file = new File(arenasFolder, arena.getName() + ".yml");
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        config.set("arena", arena);

        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save arena: " + arena.getName());
        }
    }

    public void saveAllArenas() {
        for (Arena arena : arenas.values()) {
            saveArena(arena);
        }
    }

    public void deleteArena(String name) {
        arenas.remove(name);
        File file = new File(plugin.getDataFolder(), "arenas/" + name + ".yml");
        if (file.exists()) {
            file.delete();
        }
    }

    public Arena getArena(String name) {
        return arenas.get(name);
    }

    public List<Arena> getArenas() {
        return new ArrayList<>(arenas.values());
    }
}