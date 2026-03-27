package com.eaglestudios.data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Arena {

    private String name;
    private String displayName;
    private Location spawnLocation;
    private Location lobbyLocation;
    private List<Checkpoint> checkpoints = new ArrayList<>();
    private List<Location> luckyBlockLocations = new ArrayList<>();
    private boolean enabled = false;
    private String templateWorldName;

    public Arena(String name) {
        this.name = name;
        this.displayName = name;
        this.templateWorldName = "template_" + name;
    }
}