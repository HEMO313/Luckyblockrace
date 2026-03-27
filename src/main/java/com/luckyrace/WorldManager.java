package com.luckyrace;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.entity.Player;

import java.util.Random;

public class WorldManager {

    private final LuckyBlockRace plugin;

    public WorldManager(LuckyBlockRace plugin) {
        this.plugin = plugin;
    }

    public void setupWorld(Player player, String worldName) {
        WorldCreator creator = new WorldCreator(worldName);
        creator.environment(World.Environment.NORMAL);
        creator.type(WorldType.FLAT);

        World world = creator.createWorld();

        if (world == null) {
            player.sendMessage(ChatColor.RED + "Failed to create world: " + worldName);
            return;
        }

        generateRaceTrack(world);

        player.sendMessage(ChatColor.GREEN + "Successfully created race world: " + worldName);

        plugin.getGameManager().createGame(worldName);
    }

    private void generateRaceTrack(World world) {
        int trackLength = plugin.getConfigManager().getTrackLength();
        int trackWidth = plugin.getConfigManager().getTrackWidth();
        int luckyBlockFrequency = plugin.getConfigManager().getLuckyBlockFrequency();

        Random rand = new Random();

        for (int z = 0; z < trackLength; z++) {
            for (int x = -trackWidth / 2; x <= trackWidth / 2; x++) {
                Location groundLoc = new Location(world, x, 63, z);
                groundLoc.getBlock().setType(Material.GRASS_BLOCK);

                if (rand.nextInt(luckyBlockFrequency) == 0) {
                    Location blockLoc = new Location(world, x, 64, z);
                    blockLoc.getBlock().setType(plugin.getConfigManager().getLuckyBlockMaterial());
                }
            }
        }

        for (int x = -trackWidth / 2; x <= trackWidth / 2; x++) {
            Location finishLineLoc = new Location(world, x, 64, trackLength);
            finishLineLoc.getBlock().setType(Material.BEDROCK);
        }
    }
}