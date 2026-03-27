package com.luckyrace.listeners;

import com.luckyrace.LuckyBlockRace;
import com.luckyrace.data.GameSession;
import com.luckyrace.data.GameState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class PlayerMoveListener implements Listener {
    
    private final LuckyBlockRace plugin;
    
    public PlayerMoveListener(LuckyBlockRace plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        GameSession session = plugin.getGameManager().getPlayerSession(player.getUniqueId());
        
        if (session == null || session.getGameState() != GameState.RUNNING) {
            return;
        }
        
        if (event.getFrom().getBlockX() == event.getTo().getBlockX() &&
                event.getFrom().getBlockY() == event.getTo().getBlockY() &&
                event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }
        
        plugin.getCheckpointManager().checkCheckpoint(player, event.getTo());
    }
}