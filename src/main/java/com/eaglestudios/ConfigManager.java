package com.eaglestudios;

import com.cryptomorin.xseries.XMaterial;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {

    private final LuckyBlockRace plugin;
    private Material luckyBlockMaterial;
    private int maxPlayersPerGame;
    private int minPlayersPerGame;
    private int countdownSeconds;
    private int gameDurationSeconds;

    public ConfigManager(LuckyBlockRace plugin) {
        this.plugin = plugin;
    }

    public void loadConfig() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        config.addDefault("min-players", 2);
        config.addDefault("max-players", 16);
        config.addDefault("countdown-seconds", 10);
        config.addDefault("game-duration-seconds", 300);
        config.addDefault("lucky-block.material", "SPONGE");

        config.options().copyDefaults(true);
        plugin.saveConfig();

        this.minPlayersPerGame = config.getInt("min-players", 2);
        this.maxPlayersPerGame = config.getInt("max-players", 16);
        this.countdownSeconds = config.getInt("countdown-seconds", 10);
        this.gameDurationSeconds = config.getInt("game-duration-seconds", 300);

        String materialName = config.getString("lucky-block.material", "SPONGE");
        this.luckyBlockMaterial = XMaterial.matchXMaterial(materialName)
                .map(XMaterial::parseMaterial)
                .orElse(Material.SPONGE);
    }

    public void reloadConfigs() {
        loadConfig();
        plugin.getArenaManager().loadArenas();
    }

    public Material getLuckyBlockMaterial() {
        return luckyBlockMaterial;
    }

    public int getMaxPlayersPerGame() {
        return maxPlayersPerGame;
    }

    public int getMinPlayersPerGame() {
        return minPlayersPerGame;
    }

    public int getCountdownSeconds() {
        return countdownSeconds;
    }

    public int getGameDurationSeconds() {
        return gameDurationSeconds;
    }
}