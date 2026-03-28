package com.eaglestudios;

import com.eaglestudios.data.Arena;
import com.eaglestudios.data.GameSession;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class LuckyBlockManager {

    private final LuckyBlockRace plugin;

    public boolean isLuckyBlock(Block block, GameSession session) {
        if (block.getType() != plugin.getConfigManager().getLuckyBlockMaterial()) {
            return false;
        }

        if (session.getArenaName() == null) {
            return false;
        }

        Arena arena = plugin.getArenaManager().getArena(session.getArenaName());
        if (arena == null) {
            return false;
        }

        return arena.getLuckyBlockLocations()
                .stream().anyMatch(loc -> isSameBlock(loc, block.getLocation()));
    }

    private boolean isSameBlock(Location loc1, Location loc2) {
        if (loc1 == null || loc2 == null) {
            return false;
        }
        return loc1.getBlockX() == loc2.getBlockX() &&
                loc1.getBlockY() == loc2.getBlockY() &&
                loc1.getBlockZ() == loc2.getBlockZ();
    }

    public void handleLuckyBlock(Player player, Block block) {
        block.setType(Material.AIR);
        plugin.getEffectManager().triggerRandomEffect(player, block.getLocation());
    }
}