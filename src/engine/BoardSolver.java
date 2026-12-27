package engine;

import java.util.HashSet;
import java.util.Set;
import model.Board;
import model.Coordinate;

public final class BoardSolver {
    private static final int[] D_ROW = {-1, -1, -1, 0, 0, 1, 1, 1};
    private static final int[] D_COL = {-1, 0, 1, -1, 1, -1, 0, 1};

    private final Set<String> dictionary;
    private final Set<String> prefixes;
    private final int minWordLength;

    public BoardSolver(Set<String> dictionary, int minWordLength) {
        this.dictionary = Set.copyOf(dictionary);
        this.minWordLength = Math.max(2, minWordLength);
        this.prefixes = buildPrefixes(this.dictionary);
    }

    public Set<String> findValidWords(Board board) {
        Set<String> found = new HashSet<>();
        boolean[][] visited = new boolean[Board.SIZE][Board.SIZE];

        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                String start = board.getCubeAt(new Coordinate(r, c)).getTextContribution();
                dfs(board, r, c, visited, new StringBuilder(start), found);
            }
        }
        return found;
    }

    private void dfs(
            Board board,
            int r,
            int c,
            boolean[][] visited,
            StringBuilder current,
            Set<String> found
    ) {
        String word = current.toString();
        if (!prefixes.contains(word)) {
            return;
        }

        if (word.length() >= minWordLength && dictionary.contains(word)) {
            found.add(word);
        }

        visited[r][c] = true;
        for (int i = 0; i < 8; i++) {
            int nr = r + D_ROW[i];
            int nc = c + D_COL[i];
            if (nr < 0 || nr >= Board.SIZE || nc < 0 || nc >= Board.SIZE || visited[nr][nc]) {
                continue;
            }
            String nextPart = board.getCubeAt(new Coordinate(nr, nc)).getTextContribution();
            int oldLen = current.length();
            current.append(nextPart);
            dfs(board, nr, nc, visited, current, found);
            current.setLength(oldLen);
        }
        visited[r][c] = false;
    }

    private static Set<String> buildPrefixes(Set<String> words) {
        Set<String> result = new HashSet<>();
        for (String w : words) {
            for (int i = 1; i <= w.length(); i++) {
                result.add(w.substring(0, i));
            }
        }
        return result;
    }
}