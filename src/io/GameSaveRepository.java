package io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.Board;
import model.Coordinate;
import model.Cube;
import model.Difficulty;
import model.GameMode;
import model.WordSubmission;

/** Reads and writes the versioned UTF-8 key=value save format. */
public final class GameSaveRepository {
    private static final String VERSION = "1";

    public record SavedGameData(
            GameMode mode,
            Difficulty difficulty,
            String activePlayer,
            int remainingSeconds,
            boolean roundActive,
            Board board,
            Map<String, Set<String>> foundWordsByPlayer,
            List<WordSubmission> submissions
    ) {}

    /** Writes to a temporary file first, so a failed write keeps the old save. */
    public void save(Path target, SavedGameData data) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("version=" + VERSION);
        lines.add("mode=" + data.mode().name());
        lines.add("difficulty=" + data.difficulty().name());
        lines.add("activePlayer=" + data.activePlayer());
        lines.add("remainingSeconds=" + data.remainingSeconds());
        lines.add("roundActive=" + data.roundActive());
        List<String> labels = new ArrayList<>();
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                labels.add(data.board().getCubeAt(new Coordinate(r, c)).getDisplayLabel());
            }
        }
        lines.add("board=" + String.join(",", labels));
        for (WordSubmission s : data.submissions()) {
            List<String> cells = new ArrayList<>();
            for (Coordinate c : s.getPath()) {
                cells.add(c.getRow() + "," + c.getCol());
            }
            lines.add("submission=" + s.getPlayerName() + ";" + s.getWord() + ";" + String.join("|", cells));
        }

        Path folder = target.toAbsolutePath().getParent();
        Path temp = Files.createTempFile(folder, "boggle", ".tmp");
        try {
            Files.write(temp, lines, StandardCharsets.UTF_8);
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    /** Returns fully validated data or throws IOException with a readable reason. */
    public SavedGameData load(Path source) throws IOException {
        List<String> lines;
        try {
            lines = Files.readAllLines(source, StandardCharsets.UTF_8);
        } catch (NoSuchFileException ex) {
            throw new IOException("File not found: " + source.getFileName(), ex);
        } catch (java.nio.charset.CharacterCodingException ex) {
            throw new IOException("File is not valid UTF-8 text", ex);
        }

        Map<String, String> values = new LinkedHashMap<>();
        List<String> submissionLines = new ArrayList<>();
        for (String raw : lines) {
            String line = raw.replace("\uFEFF", "").trim();
            if (line.isEmpty()) {
                continue;
            }
            int eq = line.indexOf('=');
            require(eq > 0, "Malformed line: " + line);
            String key = line.substring(0, eq);
            String value = line.substring(eq + 1);
            if (key.equals("submission")) {
                submissionLines.add(value);
            } else {
                require(List.of("version", "mode", "difficulty", "activePlayer", "remainingSeconds",
                        "roundActive", "board").contains(key), "Unknown key: " + key);
                require(values.put(key, value) == null, "Duplicate key: " + key);
            }
        }

        require(VERSION.equals(values.get("version")), "Unsupported or missing version");
        GameMode mode = parseEnum(GameMode.class, values.get("mode"), "mode");
        Difficulty difficulty = parseEnum(Difficulty.class, values.get("difficulty"), "difficulty");
        String activePlayer = values.get("activePlayer");
        require(activePlayer != null && mode.playerNames().contains(activePlayer), "Invalid active player");
        String active = values.get("roundActive");
        require("true".equals(active) || "false".equals(active), "Invalid roundActive");
        boolean roundActive = Boolean.parseBoolean(active);
        int seconds = parseNumber(values.get("remainingSeconds"), "remainingSeconds");
        require(seconds >= (roundActive ? 1 : 0) && seconds <= difficulty.getRoundSeconds(),
                "remainingSeconds out of range");
        Board board = parseBoard(values.get("board"));

        Map<String, Set<String>> words = new LinkedHashMap<>();
        mode.playerNames().forEach(p -> words.put(p, new LinkedHashSet<>()));
        List<WordSubmission> submissions = new ArrayList<>();
        for (String value : submissionLines) {
            String[] parts = value.split(";", -1);
            require(parts.length == 3 && words.containsKey(parts[0]), "Invalid submission: " + value);
            List<Coordinate> path = parsePath(parts[2], board);
            String word = parts[1];
            require(!word.isEmpty() && board.buildWordFromPath(path).equals(word),
                    "Path does not spell the word: " + word);
            require(word.length() >= difficulty.getMinWordLength(), "Word too short: " + word);
            require(words.get(parts[0]).add(word), "Duplicate word: " + word);
            submissions.add(new WordSubmission(parts[0], word, path));
        }
        return new SavedGameData(mode, difficulty, activePlayer, seconds, roundActive, board, words, submissions);
    }

    private static Board parseBoard(String value) throws IOException {
        require(value != null, "Missing board");
        String[] labels = value.split(",", -1);
        require(labels.length == Board.SIZE * Board.SIZE, "Board must have 16 cubes");
        Cube[][] grid = new Cube[Board.SIZE][Board.SIZE];
        for (int i = 0; i < labels.length; i++) {
            require(labels[i].equals("Qu") || labels[i].matches("[A-Z]"), "Invalid cube: " + labels[i]);
            grid[i / Board.SIZE][i % Board.SIZE] = new Cube(labels[i]);
        }
        return new Board(grid);
    }

    private static List<Coordinate> parsePath(String text, Board board) throws IOException {
        List<Coordinate> path = new ArrayList<>();
        for (String cell : text.split("\\|", -1)) {
            String[] rc = cell.split(",", -1);
            require(rc.length == 2, "Invalid path: " + text);
            Coordinate next = new Coordinate(parseNumber(rc[0], "row"), parseNumber(rc[1], "column"));
            require(board.isInside(next) && !path.contains(next), "Invalid path: " + text);
            require(path.isEmpty() || path.get(path.size() - 1).isAdjacentTo(next), "Invalid path: " + text);
            path.add(next);
        }
        return path;
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String value, String field) throws IOException {
        for (E constant : type.getEnumConstants()) {
            if (constant.name().equals(value)) {
                return constant;
            }
        }
        throw new IOException("Invalid " + field);
    }

    private static int parseNumber(String text, String field) throws IOException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            throw new IOException("Invalid " + field, ex);
        }
    }

    private static void require(boolean condition, String message) throws IOException {
        if (!condition) {
            throw new IOException(message);
        }
    }
}
