package model;

import java.util.List;

public final class WordSubmission {
    private final String playerName;
    private final String word;
    private final List<Coordinate> path;

    public WordSubmission(String playerName, String word, List<Coordinate> path) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be blank");
        }
        if (word == null || word.isBlank()) {
            throw new IllegalArgumentException("Word cannot be blank");
        }
        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException("Path cannot be empty");
        }
        this.playerName = playerName;
        this.word = word;
        this.path = List.copyOf(path);
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getWord() {
        return word;
    }

    public List<Coordinate> getPath() {
        return path;
    }
}