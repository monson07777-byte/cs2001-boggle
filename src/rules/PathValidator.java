package rules;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.Board;
import model.Coordinate;

public final class PathValidator implements WordValidator {
    @Override
    public ValidationResult validate(Board board, List<Coordinate> path, String word) {
        if (board == null || path == null || path.isEmpty()) {
            return ValidationResult.invalid("empty path");
        }

        Set<Coordinate> visited = new HashSet<>();
        Coordinate previous = null;

        for (Coordinate coord : path) {
            if (!board.isInside(coord)) {
                return ValidationResult.invalid("coordinate out of bounds");
            }
            if (!visited.add(coord)) {
                return ValidationResult.invalid("cube reused in word");
            }
            if (previous != null && !previous.isAdjacentTo(coord)) {
                return ValidationResult.invalid("cubes are not adjacent");
            }
            previous = coord;
        }
        return ValidationResult.valid();
    }
}