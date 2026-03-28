package com.eaglestudios;

import com.eaglestudios.commands.LuckyRaceCommand;
import com.eaglestudios.listeners.*;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class LuckyBlockRace extends JavaPlugin {

    private ArenaManager arenaManager;
    private GameManager gameManager;
    private GuiManager guiManager;
    private LuckyBlockManager luckyBlockManager;
    private CheckpointManager checkpointManager;
    private ConfigManager configManager;
    private EffectManager effectManager;
    private WorldManager worldManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        configManager = new ConfigManager(this);
        configManager.loadConfig();

        arenaManager = new ArenaManager(this);
        arenaManager.loadArenas();
        effectManager = new EffectManager(this);
        worldManager = new WorldManager(this);
        gameManager = new GameManager(this);
        guiManager = new GuiManager(this);
        luckyBlockManager = new LuckyBlockManager(this);
        checkpointManager = new CheckpointManager(this);

        getCommand("luckyrace").setExecutor(new LuckyRaceCommand(this));
        getCommand("luckyrace").setTabCompleter(new LuckyRaceCommand(this));

        getServer().getPluginManager().registerEvents(new InventoryClickListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockBreakListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerMoveListener(this), this);

        getLogger().info("LuckyBlockRace enabled!");
    }

    @Override
    public void onDisable() {
        if (gameManager != null) {
            gameManager.shutdown();
        }
        if (arenaManager != null) {
            arenaManager.saveAllArenas();
        }
        getLogger().info("LuckyBlockRace disabled!");
    }
}