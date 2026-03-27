package com.luckyrace.listeners;

import com.luckyrace.LuckyBlockRace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {
    
    private final LuckyBlockRace plugin;
    
    public PlayerQuitListener(LuckyBlockRace plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.getGameManager().leaveGame(event.getPlayer());
    }
}