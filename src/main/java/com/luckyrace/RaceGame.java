package com.luckyrace;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class RaceGame {

    private final LuckyBlockRace plugin;
    private final String worldName;
    private final Set<UUID> players;
    private final Map<UUID, Integer> playerProgress;
    private final int finishLineZ;
    private boolean gameActive;
    private int gameTimeLimit;

    public RaceGame(LuckyBlockRace plugin, String worldName) {
        this.plugin = plugin;
        this.worldName = worldName;
        this.players = new HashSet<>();
        this.playerProgress = new HashMap<>();
        this.finishLineZ = plugin.getConfigManager().getFinishLineZ();
        this.gameActive = true;
        this.gameTimeLimit = plugin.getConfigManager().getGameTimeLimit();

        startGameTimer();
    }

    public void addPlayer(Player player) {
        players.add(player.getUniqueId());
        playerProgress.put(player.getUniqueId(), 0);

        player.sendMessage(ChatColor.GREEN + "Race started! Break lucky blocks to progress!");
        player.sendMessage(ChatColor.YELLOW + "Reach Z coordinate " + finishLineZ + " to win!");
    }

    public void removePlayer(Player player) {
        players.remove(player.getUniqueId());
        playerProgress.remove(player.getUniqueId());

        if (players.isEmpty()) {
            endGame();
        }
    }

    public boolean isGameFull() {
        return players.size() >= plugin.getConfigManager().getMaxPlayersPerGame();
    }

    public int getPlayerCount() {
        return players.size();
    }

    public String getWorldName() {
        return worldName;
    }

    public boolean checkWinCondition(Player player) {
        Location playerLoc = player.getLocation();
        return playerLoc.getBlockZ() >= finishLineZ;
    }

    public void updatePlayerPosition(Player player) {
        if (!players.contains(player.getUniqueId())) {
            return;
        }

        Location playerLoc = player.getLocation();
        Integer currentProgress = playerProgress.get(player.getUniqueId());
        if (currentProgress == null) {
            return;
        }
        int newProgress = playerLoc.getBlockZ();

        if (newProgress > currentProgress) {
            playerProgress.put(player.getUniqueId(), newProgress);
            player.sendMessage(ChatColor.AQUA + "Progress: " + newProgress + "/" + finishLineZ);
        }
    }

    public void announceWinner(Player winner) {
        for (UUID playerId : players) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                if (player.getUniqueId().equals(winner.getUniqueId())) {
                    player.sendMessage(ChatColor.GOLD + "Congratulations! You won the race!");
                } else {
                    player.sendMessage(ChatColor.RED + winner.getName() + " won the race!");
                }
            }
        }

        giveReward(winner);
    }

    private void giveReward(Player winner) {
        int rewardAmount = plugin.getConfigManager().getWinReward();
        if (rewardAmount > 0) {
            if (plugin.getServer().getPluginManager().getPlugin("Vault") != null) {
                try {
                    net.milkbowl.vault.economy.Economy econ =
                            plugin.getServer().getServicesManager().getRegistration(net.milkbowl.vault.economy.Economy.class).getProvider();
                    if (econ != null) {
                        econ.depositPlayer(winner, rewardAmount);
                        winner.sendMessage(ChatColor.GREEN + "You received $" + rewardAmount + " for winning!");
                    }
                } catch (Exception ignored) {
                }
            }
        }
    }

    public void endGame() {
        if (!gameActive) {
            return;
        }

        gameActive = false;

        for (UUID playerId : players) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());

                ScoreboardManager manager = Bukkit.getScoreboardManager();
                if (manager != null) {
                    player.setScoreboard(manager.getNewScoreboard());
                }
            }
        }

        plugin.getGameManager().removeGame(worldName);
    }

    private void startGameTimer() {
        new BukkitRunnable() {
            int timeLeft = gameTimeLimit;

            @Override
            public void run() {
                if (!gameActive) {
                    cancel();
                    return;
                }

                if (timeLeft <= 0) {
                    endGame();
                    cancel();
                    return;
                }

                timeLeft--;

                if (timeLeft % 30 == 0 || timeLeft <= 10) {
                    for (UUID playerId : players) {
                        Player player = Bukkit.getPlayer(playerId);
                        if (player != null) {
                            player.sendMessage(ChatColor.RED + "Time remaining: " + timeLeft + " seconds");
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }
}