package com.eaglestudios;

import com.eaglestudios.data.Arena;
import com.eaglestudios.data.Checkpoint;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
                Arena arena = deserializeArena(config);
                if (arena != null) {
                    arenas.put(arena.getName(), arena);
                }
            }
        }
    }

    public void saveArena(Arena arena) {
        arenas.put(arena.getName(), arena);
        
        File arenasFolder = new File(plugin.getDataFolder(), "arenas");
        if (!arenasFolder.exists()) {
            arenasFolder.mkdirs();
        }

        File file = new File(arenasFolder, arena.getName() + ".yml");
        FileConfiguration config = new YamlConfiguration();
        serializeArena(config, arena);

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

    private void serializeArena(ConfigurationSection config, Arena arena) {
        config.set("name", arena.getName());
        config.set("displayName", arena.getDisplayName());
        config.set("enabled", arena.isEnabled());
        config.set("templateWorldName", arena.getTemplateWorldName());

        if (arena.getSpawnLocation() != null) {
            config.set("spawnLocation", arena.getSpawnLocation().serialize());
        }

        if (arena.getLobbyLocation() != null) {
            config.set("lobbyLocation", arena.getLobbyLocation().serialize());
        }

        if (!arena.getCheckpoints().isEmpty()) {
            List<Map<String, Object>> checkpointsData = arena.getCheckpoints().stream()
                .map(this::serializeCheckpoint)
                .collect(Collectors.toList());
            config.set("checkpoints", checkpointsData);
        }

        if (!arena.getLuckyBlockLocations().isEmpty()) {
            List<Map<String, Object>> locationsData = arena.getLuckyBlockLocations().stream()
                .map(Location::serialize)
                .collect(Collectors.toList());
            config.set("luckyBlockLocations", locationsData);
        }
    }

    private Map<String, Object> serializeCheckpoint(Checkpoint checkpoint) {
        Map<String, Object> data = new HashMap<>();
        data.put("order", checkpoint.getOrder());
        if (checkpoint.getLocation() != null) {
            data.put("location", checkpoint.getLocation().serialize());
        }
        return data;
    }

    private Arena deserializeArena(ConfigurationSection config) {
        if (!config.contains("name")) {
            return null;
        }

        Arena arena = new Arena();
        arena.setName(config.getString("name"));
        arena.setDisplayName(config.getString("displayName", config.getString("name")));
        arena.setEnabled(config.getBoolean("enabled", false));
        arena.setTemplateWorldName(config.getString("templateWorldName", "template_" + config.getString("name")));

        if (config.contains("spawnLocation")) {
            arena.setSpawnLocation(Location.deserialize(config.getConfigurationSection("spawnLocation").getValues(false)));
        }

        if (config.contains("lobbyLocation")) {
            arena.setLobbyLocation(Location.deserialize(config.getConfigurationSection("lobbyLocation").getValues(false)));
        }

        if (config.contains("checkpoints")) {
            List<Map<?, ?>> checkpointsData = config.getMapList("checkpoints");
            List<Checkpoint> checkpoints = checkpointsData.stream()
                .map(this::deserializeCheckpoint)
                .collect(Collectors.toList());
            arena.setCheckpoints(checkpoints);
        }

        if (config.contains("luckyBlockLocations")) {
            List<Map<?, ?>> locationsData = config.getMapList("luckyBlockLocations");
            List<Location> locations = locationsData.stream()
                .map(map -> Location.deserialize((Map<String, Object>) map))
                .collect(Collectors.toList());
            arena.setLuckyBlockLocations(locations);
        }

        return arena;
    }

    private Checkpoint deserializeCheckpoint(Map<?, ?> data) {
        Checkpoint checkpoint = new Checkpoint();
        checkpoint.setOrder((int) data.get("order"));
        if (data.containsKey("location")) {
            checkpoint.setLocation(Location.deserialize((Map<String, Object>) data.get("location")));
        }
        return checkpoint;
    }
}