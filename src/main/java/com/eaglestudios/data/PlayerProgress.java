package com.eaglestudios.data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlayerProgress {

    private UUID playerId;
    private int currentCheckpoint;
    private long startTime;
    private boolean finished;
    private long finishTime;

    public PlayerProgress(UUID playerId) {
        this.playerId = playerId;
        this.currentCheckpoint = 0;
        this.startTime = System.currentTimeMillis();
        this.finished = false;
        this.finishTime = 0;
    }

    public void reachCheckpoint(int checkpoint) {
        if (checkpoint > currentCheckpoint) {
            currentCheckpoint = checkpoint;
        }
    }

    public void finish() {
        finished = true;
        finishTime = System.currentTimeMillis();
    }

    public long getElapsedTime() {
        if (finished) {
            return finishTime - startTime;
        }
        return System.currentTimeMillis() - startTime;
    }
}