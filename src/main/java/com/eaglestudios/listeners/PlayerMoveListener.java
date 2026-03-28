package com.eaglestudios.listeners;

import com.eaglestudios.LuckyBlockRace;
import com.eaglestudios.data.GameSession;
import com.eaglestudios.data.GameState;
import org.bukkit.Location;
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
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) {
            return;
        }

        if (from.getBlockX() == to.getBlockX() &&
                from.getBlockY() == to.getBlockY() &&
                from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        Player player = event.getPlayer();
        GameSession session = plugin.getGameManager().getPlayerSession(player.getUniqueId());

        if (session == null) {
            return;
        }

        if (session.getGameState() == GameState.WAITING || session.getGameState() == GameState.STARTING) {
            if (from.getBlockX() != to.getBlockX() || from.getBlockZ() != to.getBlockZ()) {
                event.setTo(from);
            }
            return;
        }

        if (session.getGameState() != GameState.RUNNING) {
            return;
        }

        plugin.getCheckpointManager().checkCheckpoint(player, to);
    }
}