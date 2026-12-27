package rules;

import java.util.List;
import model.Board;
import model.Coordinate;

public final class MinLengthValidator implements WordValidator {
    private final int minLength;

    public MinLengthValidator(int minLength) {
        if (minLength < 1) {
            throw new IllegalArgumentException("minLength must be >= 1");
        }
        this.minLength = minLength;
    }

    @Override
    public ValidationResult validate(Board board, List<Coordinate> path, String word) {
        if (word == null || word.length() < minLength) {
            return ValidationResult.invalid("min length is " + minLength);
        }
        return ValidationResult.valid();
    }
}