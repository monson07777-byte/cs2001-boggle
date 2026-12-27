package model;

import java.util.List;
import java.util.Random;

public final class Board {
    public static final int SIZE = 4;

    private static final String[] STANDARD_DICE = {
            "AAEEGN", "ABBJOO", "ACHOPS", "AFFKPS",
            "AOOTTW", "CIMOTU", "DEILRX", "DELRVY",
            "DISTTY", "EEGHNW", "EEINSU", "EHRTVW",
            "EIOSST", "ELRTTY", "HIMNQU", "HLNNRZ"
    };

    private final Cube[][] grid = new Cube[SIZE][SIZE];

    public Board(Cube[][] initialGrid) {
        if (initialGrid == null || initialGrid.length != SIZE) {
            throw new IllegalArgumentException("Board must be 4x4");
        }
        for (int r = 0; r < SIZE; r++) {
            if (initialGrid[r] == null || initialGrid[r].length != SIZE) {
                throw new IllegalArgumentException("Board must be 4x4");
            }
            for (int c = 0; c < SIZE; c++) {
                if (initialGrid[r][c] == null) {
                    throw new IllegalArgumentException("Cube cannot be null");
                }
                this.grid[r][c] = new Cube(initialGrid[r][c].getDisplayLabel());
            }
        }
    }

    public static Board randomBoard(Random random) {
        String[] dice = STANDARD_DICE.clone();
        for (int i = dice.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            String tmp = dice[i];
            dice[i] = dice[j];
            dice[j] = tmp;
        }

        Cube[][] cubes = new Cube[SIZE][SIZE];
        int idx = 0;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                String die = dice[idx++];
                char face = die.charAt(random.nextInt(die.length()));
                String label = (face == 'Q') ? "Qu" : String.valueOf(face);
                cubes[r][c] = new Cube(label);
            }
        }
        return new Board(cubes);
    }

    public Cube getCubeAt(Coordinate coord) {
        if (!isInside(coord)) {
            throw new IndexOutOfBoundsException("Coordinate out of bounds");
        }
        return grid[coord.getRow()][coord.getCol()];
    }

    public boolean isInside(Coordinate coord) {
        return coord != null
                && coord.getRow() >= 0 && coord.getRow() < SIZE
                && coord.getCol() >= 0 && coord.getCol() < SIZE;
    }

    public String buildWordFromPath(List<Coordinate> path) {
        if (path == null || path.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Coordinate coord : path) {
            sb.append(getCubeAt(coord).getTextContribution());
        }
        return sb.toString();
    }
}