package rules;

import java.util.Map;
import java.util.Set;

public abstract class ScoringMode {
    public int basePointsForLength(int length) {
        if (length <= 2) return 0;
        return switch (length) {
            case 3, 4 -> 1;
            case 5 -> 2;
            case 6 -> 3;
            case 7 -> 5;
            default -> 11;
        };
    }

    public abstract Map<String, Integer> calculateScores(Map<String, Set<String>> wordsByPlayer);
}