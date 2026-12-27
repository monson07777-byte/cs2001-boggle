package model;

import java.util.ArrayList;
import java.util.List;

/** The three supported game modes and their player names. */
public enum GameMode {
    SOLO("SOLO (1P)", 1),
    COMPETITIVE_2P("COMPETITIVE (2P)", 2),
    COMPETITIVE_4P("COMPETITIVE (4P)", 4);

    private final String label;
    private final int playerCount;

    GameMode(String label, int playerCount) {
        this.label = label;
        this.playerCount = playerCount;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public List<String> playerNames() {
        List<String> names = new ArrayList<>();
        for (int i = 1; i <= playerCount; i++) {
            names.add("Player " + i);
        }
        return List.copyOf(names);
    }

    @Override
    public String toString() {
        return label;
    }
}
