package rules;

import java.util.List;
import model.Board;
import model.Coordinate;

public interface WordValidator {
    ValidationResult validate(Board board, List<Coordinate> path, String word);

    final class ValidationResult {
        private final boolean valid;
        private final String reason;

        public ValidationResult(boolean valid, String reason) {
            this.valid = valid;
            this.reason = reason == null ? "" : reason;
        }

        public static ValidationResult valid() {
            return new ValidationResult(true, "");
        }

        public static ValidationResult invalid(String reason) {
            return new ValidationResult(false, reason);
        }

        public boolean isValid() {
            return valid;
        }

        public String reason() {
            return reason;
        }
    }
}