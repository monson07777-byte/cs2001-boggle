package rules;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class CompetitiveScoringMode extends ScoringMode {
    @Override
    public Map<String, Integer> calculateScores(Map<String, Set<String>> wordsByPlayer) {
        Map<String, Integer> counts = new HashMap<>();
        for (Set<String> words : wordsByPlayer.values()) {
            for (String w : words) {
                counts.merge(w, 1, Integer::sum);
            }
        }

        Map<String, Integer> scores = new LinkedHashMap<>();
        for (var entry : wordsByPlayer.entrySet()) {
            int total = 0;
            for (String word : entry.getValue()) {
                if (counts.getOrDefault(word, 0) == 1) {
                    total += basePointsForLength(word.length());
                }
            }
            scores.put(entry.getKey(), total);
        }
        return scores;
    }
}