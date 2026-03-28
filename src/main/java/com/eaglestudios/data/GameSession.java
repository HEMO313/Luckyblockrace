package com.eaglestudios.data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GameSession {

    private String arenaName;
    private GameState gameState = GameState.WAITING;
    private Set<UUID> players = new HashSet<>();
    private Map<UUID, PlayerProgress> playerProgress = new HashMap<>();
    private long startTime;
    private String instanceWorldName;

    public boolean isPlayerInGame(UUID playerId) {
        return players.contains(playerId);
    }

    public void addPlayer(UUID playerId) {
        players.add(playerId);
        playerProgress.put(playerId, new PlayerProgress(playerId));
    }

    public void removePlayer(UUID playerId) {
        players.remove(playerId);
        playerProgress.remove(playerId);
    }

    public PlayerProgress getProgress(UUID playerId) {
        return playerProgress.get(playerId);
    }
}