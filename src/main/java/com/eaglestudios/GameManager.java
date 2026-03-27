package com.eaglestudios;

import com.eaglestudios.data.GameSession;
import com.eaglestudios.data.GameState;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.ScoreboardManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GameManager {

    private final LuckyBlockRace plugin;
    private final Map<String, GameSession> activeSessions;
    private final Map<UUID, String> playerToSession;

    public GameManager(LuckyBlockRace plugin) {
        this.plugin = plugin;
        this.activeSessions = new HashMap<>();
        this.playerToSession = new HashMap<>();
    }

    public GameSession getPlayerSession(UUID playerId) {
        String sessionName = playerToSession.get(playerId);
        if (sessionName == null) {
            return null;
        }
        return activeSessions.get(sessionName);
    }

    public void joinGame(Player player, String arenaName) {
        if (playerToSession.containsKey(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "You are already in a game!");
            return;
        }

        com.eaglestudios.data.Arena arena = plugin.getArenaManager().getArena(arenaName);
        if (arena == null) {
            player.sendMessage(ChatColor.RED + "Arena not found: " + arenaName);
            return;
        }

        if (!arena.isEnabled()) {
            player.sendMessage(ChatColor.RED + "This arena is not enabled!");
            return;
        }

        GameSession session = activeSessions.get(arenaName);
        if (session == null) {
            session = new GameSession();
            session.setArenaName(arenaName);
            session.setGameState(GameState.WAITING);
            session.setStartTime(System.currentTimeMillis());
            
            String instanceName = plugin.getWorldManager().generateInstanceName(arenaName);
            session.setInstanceWorldName(instanceName);
            
            activeSessions.put(arenaName, session);
            
            plugin.getWorldManager().loadArenaInstance(arena, instanceName);
        }

        if (session.getPlayers().size() >= plugin.getConfigManager().getMaxPlayersPerGame()) {
            player.sendMessage(ChatColor.RED + "This game is full!");
            return;
        }

        session.addPlayer(player.getUniqueId());
        playerToSession.put(player.getUniqueId(), arenaName);

        if (arena.getLobbyLocation() != null) {
            player.teleport(arena.getLobbyLocation());
        }

        player.sendMessage(ChatColor.GREEN + "Joined arena: " + arenaName);
        player.sendMessage(ChatColor.YELLOW + "Players: " + session.getPlayers().size() + "/" + plugin.getConfigManager().getMaxPlayersPerGame());

        if (session.getPlayers().size() >= 2 && session.getGameState() == GameState.WAITING) {
            startCountdown(arenaName, session);
        }
    }

    public void leaveGame(Player player) {
        String arenaName = playerToSession.get(player.getUniqueId());
        if (arenaName == null) {
            player.sendMessage(ChatColor.RED + "You are not in a game!");
            return;
        }

        GameSession session = activeSessions.get(arenaName);
        if (session != null) {
            session.removePlayer(player.getUniqueId());
            if (session.getPlayers().isEmpty()) {
                endGame(arenaName, session);
            }
        }

        playerToSession.remove(player.getUniqueId());
        player.sendMessage(ChatColor.YELLOW + "Left the game.");

        player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());

        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager != null) {
            player.setScoreboard(manager.getNewScoreboard());
        }
    }

    public void listRaces(CommandSender sender) {
        if (activeSessions.isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "No active races.");
            return;
        }

        sender.sendMessage(ChatColor.GOLD + "Active Races:");
        for (Map.Entry<String, GameSession> entry : activeSessions.entrySet()) {
            sender.sendMessage(ChatColor.AQUA + "- " + entry.getKey() + " (" +
                    entry.getValue().getPlayers().size() + "/" +
                    plugin.getConfigManager().getMaxPlayersPerGame() + " players) - " +
                    entry.getValue().getGameState().name());
        }
    }

    public void endGame(String arenaName, GameSession session) {
        activeSessions.remove(arenaName);
        
        for (UUID playerId : session.getPlayers()) {
            playerToSession.remove(playerId);
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
            }
        }

        if (session.getInstanceWorldName() != null) {
            plugin.getWorldManager().unloadArenaInstance(session.getInstanceWorldName());
        }
    }

    public void shutdown() {
        for (String arenaName : new java.util.ArrayList<>(activeSessions.keySet())) {
            GameSession session = activeSessions.get(arenaName);
            if (session != null) {
                endGame(arenaName, session);
            }
        }
        activeSessions.clear();
        playerToSession.clear();
    }

    private void startCountdown(String arenaName, GameSession session) {
        session.setGameState(GameState.STARTING);

        new BukkitRunnable() {
            int countdown = 10;

            @Override
            public void run() {
                if (session.getPlayers().isEmpty()) {
                    session.setGameState(GameState.WAITING);
                    cancel();
                    return;
                }

                if (countdown <= 0) {
                    session.setGameState(GameState.RUNNING);
                    session.setStartTime(System.currentTimeMillis());

                    com.eaglestudios.data.Arena arena = plugin.getArenaManager().getArena(arenaName);
                    for (UUID playerId : session.getPlayers()) {
                        Player player = Bukkit.getPlayer(playerId);
                        if (player != null) {
                            if (arena != null && arena.getSpawnLocation() != null) {
                                player.teleport(arena.getSpawnLocation());
                            }
                            player.sendMessage(ChatColor.GREEN + "GO! The race has started!");
                        }
                    }
                    cancel();
                    return;
                }

                for (UUID playerId : session.getPlayers()) {
                    Player player = Bukkit.getPlayer(playerId);
                    if (player != null) {
                        player.sendMessage(ChatColor.YELLOW + "Game starting in " + countdown + " seconds...");
                    }
                }

                countdown--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }
}