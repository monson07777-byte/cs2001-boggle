package model;

public enum Difficulty {
    EASY("Easy", 300, 3, 8),
    MEDIUM("Medium", 180, 3, 5),
    HARD("Hard", 90, 4, 3);

    private final String label;
    private final int roundSeconds;
    private final int minWordLength;
    private final int minPlayableWords;

    Difficulty(String label, int roundSeconds, int minWordLength, int minPlayableWords) {
        this.label = label;
        this.roundSeconds = roundSeconds;
        this.minWordLength = minWordLength;
        this.minPlayableWords = minPlayableWords;
    }

    public String getLabel() {
        return label;
    }

    public int getRoundSeconds() {
        return roundSeconds;
    }

    public int getMinWordLength() {
        return minWordLength;
    }

    public int getMinPlayableWords() {
        return minPlayableWords;
    }
}