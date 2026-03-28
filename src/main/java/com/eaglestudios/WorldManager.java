package com.eaglestudios;

import com.eaglestudios.data.Arena;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;

public class WorldManager {

    private final LuckyBlockRace plugin;

    public WorldManager(LuckyBlockRace plugin) {
        this.plugin = plugin;
    }

    public void createArenaTemplate(Player player, Arena arena) {
        String templateName = arena.getTemplateWorldName();

        World existing = Bukkit.getWorld(templateName);
        if (existing != null) {
            player.sendMessage(ChatColor.YELLOW + "Template world already exists, teleporting...");
            player.teleport(new Location(existing, 0.5, 65, 0.5));
            return;
        }

        player.sendMessage(ChatColor.YELLOW + "Creating template world: " + templateName);

        Bukkit.getScheduler().runTask(plugin, () -> {
            WorldCreator creator = new WorldCreator(templateName);
            creator.type(WorldType.FLAT);
            creator.generateStructures(false);

            World world = creator.createWorld();
            if (world != null) {
                world.setKeepSpawnInMemory(false);
                world.setAutoSave(true);
                world.setSpawnFlags(false, false);
                world.setPVP(false);
                world.setDifficulty(org.bukkit.Difficulty.NORMAL);

                player.teleport(new Location(world, 0.5, 65, 0.5));
                player.sendMessage(ChatColor.GREEN + "Template world created!");
                player.sendMessage(ChatColor.YELLOW + "Use /lr setspawn " + arena.getName() + " to set spawn point");
                player.sendMessage(ChatColor.YELLOW + "Use /lr setlobby " + arena.getName() + " to set lobby point");
                player.sendMessage(ChatColor.YELLOW + "Use /lr addcheckpoint " + arena.getName() + " to add checkpoints");
                player.sendMessage(ChatColor.YELLOW + "Use /lr addluckyblock " + arena.getName() + " to add lucky blocks");
                player.sendMessage(ChatColor.GRAY + "Build your race track in this world!");
            } else {
                player.sendMessage(ChatColor.RED + "Failed to create template world!");
            }
        });
    }

    public void loadArenaInstance(Arena arena, String instanceName) {
        String templateName = arena.getTemplateWorldName();

        World templateWorld = Bukkit.getWorld(templateName);
        if (templateWorld != null) {
            templateWorld.save();
        }

        File serverDir = Bukkit.getWorldContainer();
        File templateDir = new File(serverDir, templateName);
        File instanceDir = new File(serverDir, instanceName);

        if (!templateDir.exists()) {
            plugin.getLogger().warning("Template world directory not found: " + templateName + ". Loading template first.");
            WorldCreator creator = new WorldCreator(templateName);
            creator.type(WorldType.FLAT);
            creator.generateStructures(false);
            World loaded = creator.createWorld();
            if (loaded != null) {
                loaded.save();
            }
        }

        try {
            copyWorldDirectory(templateDir.toPath(), instanceDir.toPath());
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to copy template world: " + e.getMessage());
            return;
        }

        File uidFile = new File(instanceDir, "uid.dat");
        if (uidFile.exists()) {
            uidFile.delete();
        }

        File sessionLock = new File(instanceDir, "session.lock");
        if (sessionLock.exists()) {
            sessionLock.delete();
        }

        WorldCreator creator = new WorldCreator(instanceName);
        World world = creator.createWorld();
        if (world != null) {
            world.setKeepSpawnInMemory(false);
            world.setAutoSave(false);
            plugin.getLogger().info("Loaded arena instance: " + instanceName);
        } else {
            plugin.getLogger().severe("Failed to load arena instance: " + instanceName);
        }
    }

    public void unloadArenaInstance(String instanceWorldName) {
        World world = Bukkit.getWorld(instanceWorldName);
        if (world != null) {
            World fallback = Bukkit.getWorlds().get(0);
            world.getPlayers().forEach(p -> p.teleport(fallback.getSpawnLocation()));

            Bukkit.unloadWorld(world, false);
            plugin.getLogger().info("Unloaded arena instance: " + instanceWorldName);
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            File worldDir = new File(Bukkit.getWorldContainer(), instanceWorldName);
            if (worldDir.exists()) {
                deleteDirectory(worldDir);
            }
        }, 20L);
    }

    public void deleteArenaTemplate(String templateWorldName) {
        World world = Bukkit.getWorld(templateWorldName);
        if (world != null) {
            World fallback = Bukkit.getWorlds().get(0);
            world.getPlayers().forEach(p -> p.teleport(fallback.getSpawnLocation()));
            Bukkit.unloadWorld(world, false);
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            File worldDir = new File(Bukkit.getWorldContainer(), templateWorldName);
            if (worldDir.exists()) {
                deleteDirectory(worldDir);
                plugin.getLogger().info("Deleted template world: " + templateWorldName);
            }
        }, 20L);
    }

    public String generateInstanceName(String arenaName) {
        return arenaName + "_" + System.currentTimeMillis();
    }

    private void copyWorldDirectory(Path source, Path target) throws IOException {
        Files.walkFileTree(source, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                Path targetDir = target.resolve(source.relativize(dir));
                Files.createDirectories(targetDir);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                String fileName = file.getFileName().toString();
                if (fileName.equals("uid.dat") || fileName.equals("session.lock")) {
                    return FileVisitResult.CONTINUE;
                }
                Files.copy(file, target.resolve(source.relativize(file)), StandardCopyOption.REPLACE_EXISTING);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private void deleteDirectory(File dir) {
        try {
            Files.walkFileTree(dir.toPath(), new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.deleteIfExists(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path d, IOException exc) throws IOException {
                    Files.deleteIfExists(d);
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to delete directory: " + dir.getAbsolutePath());
        }
    }
}