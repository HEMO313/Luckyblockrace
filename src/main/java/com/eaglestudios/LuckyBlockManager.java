package com.eaglestudios;

import com.eaglestudios.data.Arena;
import com.eaglestudios.data.GameSession;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.Random;

@RequiredArgsConstructor
public class LuckyBlockManager {

    private final LuckyBlockRace plugin;
    private final Random random = new Random();

    public boolean isLuckyBlock(Block block, GameSession session) {
        if (session.getArenaName() == null) {
            return false;
        }
        Arena arena = plugin.getArenaManager().getArena(session.getArenaName());
        if (arena == null) {
            return false;
        }
        return arena.getLuckyBlockLocations()
                .stream().anyMatch(loc -> loc.getBlockX() == block.getX()
                        && loc.getBlockY() == block.getY()
                        && loc.getBlockZ() == block.getZ()
                        && loc.getWorld() != null
                        && loc.getWorld().equals(block.getWorld()));
    }

    public void handleLuckyBlock(Player player, Block block) {
        block.setType(Material.AIR);
        plugin.getEffectManager().triggerRandomEffect(player, block.getLocation());
    }
}