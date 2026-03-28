package com.eaglestudios;

import com.cryptomorin.xseries.XSound;
import com.eaglestudios.data.Arena;
import com.eaglestudios.data.GameSession;
import com.eaglestudios.data.GameState;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GameManager {

    private final LuckyBlockRace plugin;
    private final Map<String, GameSession> activeSessions;
    private final Map<UUID, String> playerToSession;
    private final Map<String, BukkitTask> countdownTasks;

    public GameManager(LuckyBlockRace plugin) {
        this.plugin = plugin;
        this.activeSessions = new HashMap<>();
        this.playerToSession = new HashMap<>();
        this.countdownTasks = new HashMap<>();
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

        Arena arena = plugin.getArenaManager().getArena(arenaName);
        if (arena == null) {
            player.sendMessage(ChatColor.RED + "Arena not found: " + arenaName);
            return;
        }

        if (!arena.isEnabled()) {
            player.sendMessage(ChatColor.RED + "This arena is not enabled!");
            return;
        }

        if (arena.getSpawnLocation() == null || arena.getLobbyLocation() == null) {
            player.sendMessage(ChatColor.RED + "This arena is not fully configured!");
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

        player.sendMessage(ChatColor.GREEN + "Joined arena: " + arena.getDisplayName());
        player.sendMessage(ChatColor.YELLOW + "Players: " + session.getPlayers().size() + "/" + plugin.getConfigManager().getMaxPlayersPerGame());

        XSound.matchXSound("BLOCK_NOTE_BLOCK_PLING").ifPresent(s -> s.play(player));

        broadcastToSession(session, ChatColor.YELLOW + player.getName() + " joined the game! (" + session.getPlayers().size() + "/" + plugin.getConfigManager().getMaxPlayersPerGame() + ")");

        if (session.getPlayers().size() >= plugin.getConfigManager().getMinPlayersPerGame() && session.getGameState() == GameState.WAITING) {
            startCountdown(arenaName, session);
        }
    }

    public void leaveGame(Player player) {
        String arenaName = playerToSession.get(player.getUniqueId());
        if (arenaName == null) {
            return;
        }

        GameSession session = activeSessions.get(arenaName);
        if (session != null) {
            session.removePlayer(player.getUniqueId());

            broadcastToSession(session, ChatColor.YELLOW + player.getName() + " left the game.");

            if (session.getPlayers().isEmpty()) {
                endGame(arenaName, session);
            } else if (session.getPlayers().size() < plugin.getConfigManager().getMinPlayersPerGame() && session.getGameState() == GameState.STARTING) {
                cancelCountdown(arenaName);
                session.setGameState(GameState.WAITING);
                broadcastToSession(session, ChatColor.RED + "Not enough players! Countdown cancelled.");
            }
        }

        playerToSession.remove(player.getUniqueId());

        player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());

        org.bukkit.scoreboard.ScoreboardManager manager = Bukkit.getScoreboardManager();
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
        cancelCountdown(arenaName);

        activeSessions.remove(arenaName);

        for (UUID playerId : new ArrayList<>(session.getPlayers())) {
            playerToSession.remove(playerId);
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
                player.sendMessage(ChatColor.GOLD + "Game ended!");
            }
        }

        if (session.getInstanceWorldName() != null) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                plugin.getWorldManager().unloadArenaInstance(session.getInstanceWorldName());
            }, 40L);
        }
    }

    public void shutdown() {
        for (String arenaName : new ArrayList<>(activeSessions.keySet())) {
            GameSession session = activeSessions.get(arenaName);
            if (session != null) {
                endGame(arenaName, session);
            }
        }
        activeSessions.clear();
        playerToSession.clear();
        countdownTasks.values().forEach(BukkitTask::cancel);
        countdownTasks.clear();
    }

    private void startCountdown(String arenaName, GameSession session) {
        session.setGameState(GameState.STARTING);

        BukkitTask task = new BukkitRunnable() {
            int countdown = plugin.getConfigManager().getCountdownSeconds();

            @Override
            public void run() {
                if (session.getPlayers().size() < plugin.getConfigManager().getMinPlayersPerGame()) {
                    session.setGameState(GameState.WAITING);
                    broadcastToSession(session, ChatColor.RED + "Not enough players! Countdown cancelled.");
                    cancel();
                    countdownTasks.remove(arenaName);
                    return;
                }

                if (countdown <= 0) {
                    session.setGameState(GameState.RUNNING);
                    session.setStartTime(System.currentTimeMillis());

                    Arena arena = plugin.getArenaManager().getArena(arenaName);
                    for (UUID playerId : session.getPlayers()) {
                        Player player = Bukkit.getPlayer(playerId);
                        if (player != null) {
                            if (arena != null && arena.getSpawnLocation() != null) {
                                player.teleport(arena.getSpawnLocation());
                            }
                            player.sendMessage(ChatColor.GREEN + "GO! The race has started!");
                            XSound.matchXSound("ENTITY_ENDER_DRAGON_GROWL").ifPresent(s -> s.play(player));
                        }
                    }
                    cancel();
                    countdownTasks.remove(arenaName);
                    return;
                }

                broadcastToSession(session, ChatColor.YELLOW + "Game starting in " + ChatColor.GOLD + countdown + ChatColor.YELLOW + " seconds...");

                for (UUID playerId : session.getPlayers()) {
                    Player player = Bukkit.getPlayer(playerId);
                    if (player != null) {
                        XSound.matchXSound("BLOCK_NOTE_BLOCK_HAT").ifPresent(s -> s.play(player));
                    }
                }

                countdown--;
            }
        }.runTaskTimer(plugin, 0L, 20L);

        countdownTasks.put(arenaName, task);
    }

    private void cancelCountdown(String arenaName) {
        BukkitTask task = countdownTasks.remove(arenaName);
        if (task != null) {
            task.cancel();
        }
    }

    private void broadcastToSession(GameSession session, String message) {
        for (UUID playerId : session.getPlayers()) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                player.sendMessage(message);
            }
        }
    }
}