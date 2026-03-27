package com.eaglestudios;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {

    private final LuckyBlockRace plugin;
    private Material luckyBlockMaterial;
    private int maxPlayersPerGame;
    private int trackLength;
    private int trackWidth;
    private int luckyBlockFrequency;
    private int finishLineZ;
    private int gameTimeLimit;
    private int winReward;

    public ConfigManager(LuckyBlockRace plugin) {
        this.plugin = plugin;
    }

    public void loadConfig() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        if (!config.contains("luckyBlockMaterial")) {
            config.set("luckyBlockMaterial", "SPONGE");
        }
        if (!config.contains("maxPlayersPerGame")) {
            config.set("maxPlayersPerGame", 8);
        }
        if (!config.contains("trackLength")) {
            config.set("trackLength", 100);
        }
        if (!config.contains("trackWidth")) {
            config.set("trackWidth", 5);
        }
        if (!config.contains("luckyBlockFrequency")) {
            config.set("luckyBlockFrequency", 3);
        }
        if (!config.contains("finishLineZ")) {
            config.set("finishLineZ", 100);
        }
        if (!config.contains("gameTimeLimit")) {
            config.set("gameTimeLimit", 300);
        }
        if (!config.contains("winReward")) {
            config.set("winReward", 100);
        }

        plugin.saveConfig();

        String materialName = config.getString("luckyBlockMaterial", "SPONGE");
        Material matched = Material.matchMaterial(materialName);
        this.luckyBlockMaterial = matched != null ? matched : Material.SPONGE;

        this.maxPlayersPerGame = config.getInt("maxPlayersPerGame", 8);
        this.trackLength = config.getInt("trackLength", 100);
        this.trackWidth = config.getInt("trackWidth", 5);
        this.luckyBlockFrequency = config.getInt("luckyBlockFrequency", 3);
        this.finishLineZ = config.getInt("finishLineZ", 100);
        this.gameTimeLimit = config.getInt("gameTimeLimit", 300);
        this.winReward = config.getInt("winReward", 100);
    }

    public void reloadConfigs() {
        loadConfig();
    }

    public Material getLuckyBlockMaterial() {
        return luckyBlockMaterial;
    }

    public int getMaxPlayersPerGame() {
        return maxPlayersPerGame;
    }

    public int getTrackLength() {
        return trackLength;
    }

    public int getTrackWidth() {
        return trackWidth;
    }

    public int getLuckyBlockFrequency() {
        return luckyBlockFrequency;
    }

    public int getFinishLineZ() {
        return finishLineZ;
    }

    public int getGameTimeLimit() {
        return gameTimeLimit;
    }

    public int getWinReward() {
        return winReward;
    }
}