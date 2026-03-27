package com.eaglestudios.listeners;

import com.eaglestudios.LuckyBlockRace;
import com.eaglestudios.data.GameSession;
import com.eaglestudios.data.GameState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class BlockBreakListener implements Listener {
    
    private final LuckyBlockRace plugin;
    
    public BlockBreakListener(LuckyBlockRace plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        GameSession session = plugin.getGameManager().getPlayerSession(player.getUniqueId());
        
        if (session == null) {
            return;
        }
        
        if (session.getGameState() != GameState.RUNNING) {
            event.setCancelled(true);
            return;
        }
        
        if (plugin.getLuckyBlockManager().isLuckyBlock(event.getBlock(), session)) {
            event.setCancelled(true);
            plugin.getLuckyBlockManager().handleLuckyBlock(player, event.getBlock());
        } else {
            event.setCancelled(true);
        }
    }
}