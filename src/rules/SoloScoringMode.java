package rules;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class SoloScoringMode extends ScoringMode {
    @Override
    public Map<String, Integer> calculateScores(Map<String, Set<String>> wordsByPlayer) {
        Map<String, Integer> scores = new LinkedHashMap<>();
        for (Map.Entry<String, Set<String>> entry : wordsByPlayer.entrySet()) {
            int total = 0;
            for (String word : entry.getValue()) {
                total += basePointsForLength(word.length());
            }
            scores.put(entry.getKey(), total);
        }
        return scores;
    }
}