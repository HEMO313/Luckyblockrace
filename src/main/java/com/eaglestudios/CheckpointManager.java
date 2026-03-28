package com.eaglestudios;

import com.cryptomorin.xseries.XSound;
import com.eaglestudios.data.Arena;
import com.eaglestudios.data.Checkpoint;
import com.eaglestudios.data.GameSession;
import com.eaglestudios.data.PlayerProgress;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class CheckpointManager {

    private final LuckyBlockRace plugin;

    public void checkCheckpoint(Player player, Location location) {
        GameSession session = plugin.getGameManager().getPlayerSession(player.getUniqueId());
        if (session == null) {
            return;
        }

        Arena arena = plugin.getArenaManager().getArena(session.getArenaName());
        if (arena == null || arena.getCheckpoints().isEmpty()) {
            return;
        }

        PlayerProgress progress = session.getProgress(player.getUniqueId());
        if (progress == null || progress.isFinished()) {
            return;
        }

        int nextCheckpoint = progress.getCurrentCheckpoint() + 1;

        for (Checkpoint checkpoint : arena.getCheckpoints()) {
            if (checkpoint.getOrder() == nextCheckpoint) {
                if (isNearCheckpoint(location, checkpoint.getLocation())) {
                    progress.reachCheckpoint(nextCheckpoint);

                    player.sendMessage(ChatColor.GREEN + "Checkpoint " + nextCheckpoint + "/" + arena.getCheckpoints().size() + " reached!");
                    XSound.matchXSound("ENTITY_EXPERIENCE_ORB_PICKUP").ifPresent(s -> s.play(player));

                    if (nextCheckpoint >= arena.getCheckpoints().size()) {
                        handleFinish(player, session, progress);
                    }
                    break;
                }
            }
        }
    }

    private boolean isNearCheckpoint(Location playerLoc, Location checkpointLoc) {
        if (playerLoc == null || checkpointLoc == null) {
            return false;
        }
        if (playerLoc.getWorld() == null || checkpointLoc.getWorld() == null) {
            return false;
        }
        if (!playerLoc.getWorld().equals(checkpointLoc.getWorld())) {
            return false;
        }
        return playerLoc.distanceSquared(checkpointLoc) <= 9.0;
    }

    private void handleFinish(Player player, GameSession session, PlayerProgress progress) {
        progress.finish();

        long elapsedSeconds = progress.getElapsedTime() / 1000;
        long minutes = elapsedSeconds / 60;
        long seconds = elapsedSeconds % 60;

        player.sendMessage(ChatColor.GOLD + "======================");
        player.sendMessage(ChatColor.GREEN + "You finished the race!");
        player.sendMessage(ChatColor.YELLOW + "Time: " + minutes + "m " + seconds + "s");
        player.sendMessage(ChatColor.GOLD + "======================");

        XSound.matchXSound("UI_TOAST_CHALLENGE_COMPLETE").ifPresent(s -> s.play(player));

        for (UUID playerId : session.getPlayers()) {
            Player p = Bukkit.getPlayer(playerId);
            if (p != null && !p.equals(player)) {
                p.sendMessage(ChatColor.YELLOW + player.getName() + " finished the race!");
            }
        }

        boolean allFinished = true;
        for (UUID playerId : session.getPlayers()) {
            PlayerProgress pp = session.getProgress(playerId);
            if (pp != null && !pp.isFinished()) {
                allFinished = false;
                break;
            }
        }

        if (allFinished) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                plugin.getGameManager().endGame(session.getArenaName(), session);
            }, 100L);
        }
    }
}