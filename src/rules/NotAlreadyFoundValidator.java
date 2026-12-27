package rules;

import java.util.List;
import java.util.Set;
import model.Board;
import model.Coordinate;

/** Rejects a word the active player has already found in this round. */
public final class NotAlreadyFoundValidator implements WordValidator {
    private final Set<String> foundWords;

    public NotAlreadyFoundValidator(Set<String> foundWords) {
        this.foundWords = Set.copyOf(foundWords);
    }

    @Override
    public ValidationResult validate(Board board, List<Coordinate> path, String word) {
        return foundWords.contains(word)
                ? ValidationResult.invalid("already found")
                : ValidationResult.valid();
    }
}
