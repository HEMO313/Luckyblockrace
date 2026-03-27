package com.eaglestudios.commands;

import com.eaglestudios.LuckyBlockRace;
import com.eaglestudios.data.Arena;
import com.eaglestudios.data.Checkpoint;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LuckyRaceCommand implements CommandExecutor, TabCompleter {
    
    private final LuckyBlockRace plugin;
    
    public LuckyRaceCommand(LuckyBlockRace plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                plugin.getGuiManager().openArenaSelector(player);
                return true;
            }
            sendHelp(sender);
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "join" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Only players can join games!");
                    return true;
                }
                
                if (args.length < 2) {
                    plugin.getGuiManager().openArenaSelector(player);
                    return true;
                }
                
                plugin.getGameManager().joinGame(player, args[1]);
            }
            
            case "leave" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Only players can leave games!");
                    return true;
                }
                
                plugin.getGameManager().leaveGame(player);
            }
            
            case "create" -> {
                if (!sender.hasPermission("luckyrace.admin")) {
                    sender.sendMessage(ChatColor.RED + "No permission!");
                    return true;
                }
                
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Only players can create arenas!");
                    return true;
                }
                
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /lr create <arena>");
                    return true;
                }
                
                String arenaName = args[1];
                if (plugin.getArenaManager().getArena(arenaName) != null) {
                    sender.sendMessage(ChatColor.RED + "Arena already exists!");
                    return true;
                }
                
                Arena arena = new Arena(arenaName);
                plugin.getArenaManager().saveArena(arena);
                plugin.getWorldManager().createArenaTemplate(player, arena);
                sender.sendMessage(ChatColor.GREEN + "Creating arena template world...");
            }
            
            case "delete" -> {
                if (!sender.hasPermission("luckyrace.admin")) {
                    sender.sendMessage(ChatColor.RED + "No permission!");
                    return true;
                }
                
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /lr delete <arena>");
                    return true;
                }
                
                String arenaName = args[1];
                Arena arena = plugin.getArenaManager().getArena(arenaName);
                if (arena == null) {
                    sender.sendMessage(ChatColor.RED + "Arena not found!");
                    return true;
                }
                
                plugin.getWorldManager().deleteArenaTemplate(arena.getTemplateWorldName());
                plugin.getArenaManager().deleteArena(arenaName);
                sender.sendMessage(ChatColor.GREEN + "Arena deleted: " + arenaName);
            }
            
            case "setup" -> {
                if (!sender.hasPermission("luckyrace.admin")) {
                    sender.sendMessage(ChatColor.RED + "No permission!");
                    return true;
                }
                
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Only players can setup arenas!");
                    return true;
                }
                
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /lr setup <arena>");
                    return true;
                }
                
                Arena arena = plugin.getArenaManager().getArena(args[1]);
                if (arena == null) {
                    sender.sendMessage(ChatColor.RED + "Arena not found!");
                    return true;
                }
                
                plugin.getGuiManager().openSetupGUI(player, arena);
            }
            
            case "setspawn" -> {
                if (!sender.hasPermission("luckyrace.admin")) {
                    sender.sendMessage(ChatColor.RED + "No permission!");
                    return true;
                }
                
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Only players can set locations!");
                    return true;
                }
                
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /lr setspawn <arena>");
                    return true;
                }
                
                Arena arena = plugin.getArenaManager().getArena(args[1]);
                if (arena == null) {
                    sender.sendMessage(ChatColor.RED + "Arena not found!");
                    return true;
                }
                
                arena.setSpawnLocation(player.getLocation());
                plugin.getArenaManager().saveArena(arena);
                sender.sendMessage(ChatColor.GREEN + "Spawn location set!");
            }
            
            case "setlobby" -> {
                if (!sender.hasPermission("luckyrace.admin")) {
                    sender.sendMessage(ChatColor.RED + "No permission!");
                    return true;
                }
                
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Only players can set locations!");
                    return true;
                }
                
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /lr setlobby <arena>");
                    return true;
                }
                
                Arena arena = plugin.getArenaManager().getArena(args[1]);
                if (arena == null) {
                    sender.sendMessage(ChatColor.RED + "Arena not found!");
                    return true;
                }
                
                arena.setLobbyLocation(player.getLocation());
                plugin.getArenaManager().saveArena(arena);
                sender.sendMessage(ChatColor.GREEN + "Lobby location set!");
            }
            
            case "addcheckpoint" -> {
                if (!sender.hasPermission("luckyrace.admin")) {
                    sender.sendMessage(ChatColor.RED + "No permission!");
                    return true;
                }
                
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Only players can add checkpoints!");
                    return true;
                }
                
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /lr addcheckpoint <arena>");
                    return true;
                }
                
                Arena arena = plugin.getArenaManager().getArena(args[1]);
                if (arena == null) {
                    sender.sendMessage(ChatColor.RED + "Arena not found!");
                    return true;
                }
                
                int order = arena.getCheckpoints().size() + 1;
                arena.getCheckpoints().add(new Checkpoint(order, player.getLocation()));
                plugin.getArenaManager().saveArena(arena);
                sender.sendMessage(ChatColor.GREEN + "Checkpoint " + order + " added!");
            }
            
            case "addluckyblock" -> {
                if (!sender.hasPermission("luckyrace.admin")) {
                    sender.sendMessage(ChatColor.RED + "No permission!");
                    return true;
                }
                
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Only players can add lucky blocks!");
                    return true;
                }
                
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /lr addluckyblock <arena>");
                    return true;
                }
                
                Arena arena = plugin.getArenaManager().getArena(args[1]);
                if (arena == null) {
                    sender.sendMessage(ChatColor.RED + "Arena not found!");
                    return true;
                }
                
                arena.getLuckyBlockLocations().add(player.getLocation());
                plugin.getArenaManager().saveArena(arena);
                sender.sendMessage(ChatColor.GREEN + "Lucky block location added!");
            }

            case "enable" -> {
                if (!sender.hasPermission("luckyrace.admin")) {
                    sender.sendMessage(ChatColor.RED + "No permission!");
                    return true;
                }
                
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /lr enable <arena>");
                    return true;
                }
                
                Arena arena = plugin.getArenaManager().getArena(args[1]);
                if (arena == null) {
                    sender.sendMessage(ChatColor.RED + "Arena not found!");
                    return true;
                }
                
                arena.setEnabled(true);
                plugin.getArenaManager().saveArena(arena);
                sender.sendMessage(ChatColor.GREEN + "Arena enabled: " + args[1]);
            }

            case "disable" -> {
                if (!sender.hasPermission("luckyrace.admin")) {
                    sender.sendMessage(ChatColor.RED + "No permission!");
                    return true;
                }
                
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /lr disable <arena>");
                    return true;
                }
                
                Arena arena = plugin.getArenaManager().getArena(args[1]);
                if (arena == null) {
                    sender.sendMessage(ChatColor.RED + "Arena not found!");
                    return true;
                }
                
                arena.setEnabled(false);
                plugin.getArenaManager().saveArena(arena);
                sender.sendMessage(ChatColor.YELLOW + "Arena disabled: " + args[1]);
            }
            
            case "list" -> {
                sender.sendMessage(ChatColor.GOLD + "=== Lucky Race Arenas ===");
                List<Arena> arenas = plugin.getArenaManager().getArenas();
                if (arenas.isEmpty()) {
                    sender.sendMessage(ChatColor.GRAY + "No arenas created yet.");
                } else {
                    arenas.forEach(arena -> {
                        String status = arena.isEnabled() ? ChatColor.GREEN + "Enabled" : ChatColor.RED + "Disabled";
                        sender.sendMessage(ChatColor.YELLOW + arena.getName() + " " + ChatColor.GRAY + "- " + status);
                    });
                }
            }
            
            case "reload" -> {
                if (!sender.hasPermission("luckyrace.admin")) {
                    sender.sendMessage(ChatColor.RED + "No permission!");
                    return true;
                }
                
                plugin.getConfigManager().reloadConfigs();
                sender.sendMessage(ChatColor.GREEN + "Configuration reloaded!");
            }
            
            default -> sendHelp(sender);
        }
        
        return true;
    }
    
    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "=== Lucky Race Commands ===");
        sender.sendMessage(ChatColor.YELLOW + "/lr join [arena]" + ChatColor.GRAY + " - Join a game");
        sender.sendMessage(ChatColor.YELLOW + "/lr leave" + ChatColor.GRAY + " - Leave current game");
        
        if (sender.hasPermission("luckyrace.admin")) {
            sender.sendMessage(ChatColor.YELLOW + "/lr create <arena>" + ChatColor.GRAY + " - Create arena template");
            sender.sendMessage(ChatColor.YELLOW + "/lr delete <arena>" + ChatColor.GRAY + " - Delete arena");
            sender.sendMessage(ChatColor.YELLOW + "/lr setup <arena>" + ChatColor.GRAY + " - Open setup GUI");
            sender.sendMessage(ChatColor.YELLOW + "/lr setspawn <arena>" + ChatColor.GRAY + " - Set spawn point");
            sender.sendMessage(ChatColor.YELLOW + "/lr setlobby <arena>" + ChatColor.GRAY + " - Set lobby point");
            sender.sendMessage(ChatColor.YELLOW + "/lr addcheckpoint <arena>" + ChatColor.GRAY + " - Add checkpoint");
            sender.sendMessage(ChatColor.YELLOW + "/lr addluckyblock <arena>" + ChatColor.GRAY + " - Add lucky block");
            sender.sendMessage(ChatColor.YELLOW + "/lr enable <arena>" + ChatColor.GRAY + " - Enable arena");
            sender.sendMessage(ChatColor.YELLOW + "/lr disable <arena>" + ChatColor.GRAY + " - Disable arena");
            sender.sendMessage(ChatColor.YELLOW + "/lr list" + ChatColor.GRAY + " - List all arenas");
            sender.sendMessage(ChatColor.YELLOW + "/lr reload" + ChatColor.GRAY + " - Reload config");
        }
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            List<String> commands = new ArrayList<>(Arrays.asList("join", "leave", "list"));
            if (sender.hasPermission("luckyrace.admin")) {
                commands.addAll(Arrays.asList("create", "delete", "setup", "setspawn", "setlobby", 
                        "addcheckpoint", "addluckyblock", "enable", "disable", "reload"));
            }
            
            for (String cmd : commands) {
                if (cmd.toLowerCase().startsWith(args[0].toLowerCase())) {
                    completions.add(cmd);
                }
            }
        } else if (args.length == 2) {
            if (Arrays.asList("join", "delete", "setup", "setspawn", "setlobby", "addcheckpoint", "addluckyblock", "enable", "disable")
                    .contains(args[0].toLowerCase())) {
                for (Arena arena : plugin.getArenaManager().getArenas()) {
                    if (arena.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
                        completions.add(arena.getName());
                    }
                }
            }
        }
        
        return completions;
    }
}