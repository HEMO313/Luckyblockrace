package com.eaglestudios.listeners;

import com.eaglestudios.LuckyBlockRace;
import com.eaglestudios.data.Arena;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class InventoryClickListener implements Listener {
    
    private final LuckyBlockRace plugin;
    
    public InventoryClickListener(LuckyBlockRace plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        
        String title = event.getView().getTitle();
        
        if (title.equals(ChatColor.GOLD + "Select Arena")) {
            event.setCancelled(true);
            
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta()) {
                return;
            }
            
            String arenaName = ChatColor.stripColor(event.getCurrentItem().getItemMeta().getDisplayName());
            for (Arena arena : plugin.getArenaManager().getArenas()) {
                if (arena.getDisplayName().equals(arenaName) || arena.getName().equals(arenaName)) {
                    player.closeInventory();
                    plugin.getGameManager().joinGame(player, arena.getName());
                    return;
                }
            }
        } else if (title.startsWith(ChatColor.GOLD + "Setup:")) {
            event.setCancelled(true);
            
            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta()) {
                return;
            }
            
            String arenaName = title.substring((ChatColor.GOLD + "Setup: ").length());
            Arena arena = plugin.getArenaManager().getArena(arenaName);
            
            if (arena == null) {
                return;
            }
            
            String itemName = ChatColor.stripColor(event.getCurrentItem().getItemMeta().getDisplayName());
            player.closeInventory();
            
            switch (itemName) {
                case "Set Spawn Location" -> {
                    arena.setSpawnLocation(player.getLocation());
                    plugin.getArenaManager().saveArena(arena);
                    player.sendMessage(ChatColor.GREEN + "Spawn location set!");
                }
                case "Set Lobby Location" -> {
                    arena.setLobbyLocation(player.getLocation());
                    plugin.getArenaManager().saveArena(arena);
                    player.sendMessage(ChatColor.GREEN + "Lobby location set!");
                }
                case "Add Checkpoint" -> {
                    int order = arena.getCheckpoints().size() + 1;
                    arena.getCheckpoints().add(new com.eaglestudios.data.Checkpoint(order, player.getLocation()));
                    plugin.getArenaManager().saveArena(arena);
                    player.sendMessage(ChatColor.GREEN + "Checkpoint " + order + " added!");
                }
                case "Add Lucky Block" -> {
                    arena.getLuckyBlockLocations().add(player.getLocation());
                    plugin.getArenaManager().saveArena(arena);
                    player.sendMessage(ChatColor.GREEN + "Lucky block location added!");
                }
                case "Toggle Arena" -> {
                    arena.setEnabled(!arena.isEnabled());
                    plugin.getArenaManager().saveArena(arena);
                    player.sendMessage(ChatColor.GREEN + "Arena " + (arena.isEnabled() ? "enabled" : "disabled") + "!");
                }
                case "Save Arena" -> {
                    plugin.getArenaManager().saveArena(arena);
                    player.sendMessage(ChatColor.GREEN + "Arena saved!");
                }
            }
        }
    }
}