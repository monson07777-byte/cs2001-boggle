package engine;

import java.util.List;
import java.util.Map;
import java.util.Set;
import model.Board;
import model.Coordinate;
import model.Difficulty;
import model.GameMode;
import model.WordSubmission;

/** Read-only view of the engine state, consumed by the GUI. */
public record GameStateSnapshot(
        GameMode mode,
        Difficulty difficulty,
        String activePlayer,
        int remainingSeconds,
        boolean roundActive,
        Board board,
        List<Coordinate> selectedPath,
        String currentWordPreview,
        Map<String, Set<String>> foundWordsByPlayer,
        List<WordSubmission> submissions,
        List<String> missedWords,
        Map<String, Integer> scoresByPlayer,
        String lastMessage
) {}
