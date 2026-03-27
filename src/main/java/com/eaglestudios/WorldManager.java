package com.eaglestudios;

import com.eaglestudios.data.Arena;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;

import java.util.Random;
import java.util.UUID;

public class WorldManager {

    private final LuckyBlockRace plugin;

    public WorldManager(LuckyBlockRace plugin) {
        this.plugin = plugin;
    }

    public void createArenaTemplate(Player player, Arena arena) {
        String templateName = arena.getTemplateWorldName();
        
        player.sendMessage(ChatColor.YELLOW + "Creating arena template world: " + templateName);
        
        World world = Bukkit.getWorld(templateName);
        if (world == null) {
            world = Bukkit.createWorld(new WorldCreator(templateName));
        }
        
        if (world != null) {
            generateRaceTrack(world);
            
            player.teleport(new Location(world, 0, 65, 0));
            player.sendMessage(ChatColor.GREEN + "Template world created! Set up your arena now.");
            player.sendMessage(ChatColor.YELLOW + "Use /lr setspawn " + arena.getName() + " to set spawn point");
            player.sendMessage(ChatColor.YELLOW + "Use /lr setlobby " + arena.getName() + " to set lobby point");
            player.sendMessage(ChatColor.YELLOW + "Use /lr addluckyblock " + arena.getName() + " to add lucky blocks");
        } else {
            player.sendMessage(ChatColor.RED + "Failed to create template world!");
        }
    }

    public void loadArenaInstance(Arena arena, String instanceName) {
        World world = Bukkit.getWorld(instanceName);
        if (world == null) {
            world = Bukkit.createWorld(new WorldCreator(instanceName));
        }
        
        if (world != null) {
            generateRaceTrack(world);
            plugin.getLogger().info("Loaded game instance world: " + instanceName);
        } else {
            plugin.getLogger().severe("Failed to load instance world: " + instanceName);
        }
    }

    public void unloadArenaInstance(String instanceName) {
        World world = Bukkit.getWorld(instanceName);
        if (world != null) {
            world.getPlayers().forEach(player -> 
                player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation())
            );
            
            Bukkit.unloadWorld(world, false);
            plugin.getLogger().info("Unloaded game instance world: " + instanceName);
        }
    }

    public void deleteArenaTemplate(String templateName) {
        World world = Bukkit.getWorld(templateName);
        if (world != null) {
            Bukkit.unloadWorld(world, true);
        }
        
        plugin.getLogger().info("Deleted template world: " + templateName);
    }

    public String generateInstanceName(String arenaName) {
        return arenaName + "_" + UUID.randomUUID().toString().substring(0, 8);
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