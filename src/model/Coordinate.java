package model;

import java.util.Objects;

public final class Coordinate {
    private final int row;
    private final int col;

    public Coordinate(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public boolean isAdjacentTo(Coordinate other) {
        int dRow = Math.abs(this.row - other.row);
        int dCol = Math.abs(this.col - other.col);
        return (dRow <= 1 && dCol <= 1) && !(dRow == 0 && dCol == 0);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coordinate that)) return false;
        return row == that.row && col == that.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }
}