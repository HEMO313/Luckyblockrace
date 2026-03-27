package com.luckyrace.data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.entity.Player;

import java.util.HashSet;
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
    private long startTime;
    private String worldName;

    public boolean isPlayerInGame(UUID playerId) {
        return players.contains(playerId);
    }

    public void addPlayer(UUID playerId) {
        players.add(playerId);
    }

    public void removePlayer(UUID playerId) {
        players.remove(playerId);
    }
}