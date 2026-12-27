package rules;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import model.Board;
import model.Coordinate;

public final class DictionaryValidator implements WordValidator {
    private final Set<String> dictionary;

    public DictionaryValidator(Set<String> dictionary) {
        this.dictionary = dictionary == null ? Set.of() : Set.copyOf(dictionary);
    }

    @Override
    public ValidationResult validate(Board board, List<Coordinate> path, String word) {
        if (word == null || word.isBlank()) {
            return ValidationResult.invalid("empty word");
        }
        String normalized = word.toLowerCase(Locale.ROOT);
        if (!dictionary.contains(normalized)) {
            return ValidationResult.invalid("not in dictionary");
        }
        return ValidationResult.valid();
    }
}