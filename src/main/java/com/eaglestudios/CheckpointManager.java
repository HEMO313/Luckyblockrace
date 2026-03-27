package com.eaglestudios;

import com.eaglestudios.data.Checkpoint;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class CheckpointManager {

    private final LuckyBlockRace plugin;

    public void checkCheckpoint(Player player, Location location) {
        // Implementation for checkpoint checking
        player.sendMessage(ChatColor.GREEN + "Checkpoint reached!");
    }
}