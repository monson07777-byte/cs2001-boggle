package model;

import java.util.Locale;
import java.util.Objects;

public final class Cube {
    private final String label;

    public Cube(String label) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Cube label cannot be blank");
        }
        this.label = label.trim();
    }

    public String getDisplayLabel() {
        return label;
    }

    public String getTextContribution() {
        String lower = label.toLowerCase(Locale.ROOT);
        return lower.equals("q") ? "qu" : lower;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cube cube)) return false;
        return label.equalsIgnoreCase(cube.label);
    }

    @Override
    public int hashCode() {
        return Objects.hash(label.toLowerCase(Locale.ROOT));
    }
}