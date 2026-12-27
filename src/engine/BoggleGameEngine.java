package engine;

import io.GameSaveRepository;
import io.GameSaveRepository.SavedGameData;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import model.Board;
import model.Coordinate;
import model.Difficulty;
import model.GameMode;
import model.WordSubmission;
import rules.CompetitiveScoringMode;
import rules.DictionaryValidator;
import rules.MinLengthValidator;
import rules.NotAlreadyFoundValidator;
import rules.PathValidator;
import rules.ScoringMode;
import rules.SoloScoringMode;
import rules.WordValidator;

/** Owns the round state and applies every game rule. Contains no GUI code. */
public final class BoggleGameEngine {
    private static final int MAX_BOARD_ATTEMPTS = 200;

    private final Set<String> dictionary;
    private final GameSaveRepository saveRepository;
    private final Random random;
    private final RoundTimerController timerController;
    private final List<Consumer<GameStateSnapshot>> listeners = new ArrayList<>();

    private final List<Coordinate> selectedPath = new ArrayList<>();
    private final List<WordSubmission> submissions = new ArrayList<>();
    private final Map<String, Set<String>> foundWordsByPlayer = new LinkedHashMap<>();

    private GameMode mode = GameMode.SOLO;
    private Difficulty difficulty = Difficulty.MEDIUM;
    private ScoringMode scoringMode = new SoloScoringMode();
    private Board board;
    private List<String> missedWords = List.of();
    private int activePlayerIndex;
    private int remainingSeconds = Difficulty.MEDIUM.getRoundSeconds();
    private boolean roundActive;
    private boolean paused;
    private boolean unsavedChanges;
    private String lastMessage = "Press New Game to start.";

    public BoggleGameEngine(Set<String> dictionary, GameSaveRepository saveRepository) {
        this(dictionary, saveRepository, new Random());
    }

    public BoggleGameEngine(Set<String> dictionary, GameSaveRepository saveRepository, Random random) {
        this.dictionary = Set.copyOf(dictionary);
        this.saveRepository = saveRepository;
        this.random = random;
        this.board = Board.randomBoard(random);
        this.timerController = new RoundTimerController(
                seconds -> {
                    remainingSeconds = seconds;
                    notifyStateChanged();
                },
                this::finishRound);
        resetWords();
    }

    public void addStateListener(Consumer<GameStateSnapshot> listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public GameMode getMode() {
        return mode;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isRoundActive() {
        return roundActive;
    }

    public boolean hasUnsavedChanges() {
        return unsavedChanges;
    }

    /** Starts a round on a random board that has enough words for the difficulty. */
    public void startNewRound(GameMode newMode, Difficulty newDifficulty) {
        BoardSolver solver = new BoardSolver(dictionary, newDifficulty.getMinWordLength());
        Board candidate = Board.randomBoard(random);
        for (int attempt = 1; attempt < MAX_BOARD_ATTEMPTS
                && solver.findValidWords(candidate).size() < newDifficulty.getMinPlayableWords(); attempt++) {
            candidate = Board.randomBoard(random);
        }
        startRound(candidate, newMode, newDifficulty);
    }

    /** Starts a round on a given board (used by New Game and by tests). */
    public void startRound(Board newBoard, GameMode newMode, Difficulty newDifficulty) {
        if (newBoard == null || newMode == null || newDifficulty == null) {
            throw new IllegalArgumentException("Board, mode and difficulty are required");
        }
        board = newBoard;
        mode = newMode;
        difficulty = newDifficulty;
        scoringMode = scoringFor(newMode);
        activePlayerIndex = 0;
        paused = false;
        roundActive = true;
        unsavedChanges = true;
        selectedPath.clear();
        submissions.clear();
        missedWords = List.of();
        resetWords();
        lastMessage = "New round started (" + difficulty.getLabel() + ").";
        timerController.start(difficulty.getRoundSeconds());
        notifyStateChanged();
    }

    public void pauseRound() {
        if (!roundActive || paused) {
            return;
        }
        paused = true;
        timerController.pause();
        lastMessage = "Game paused.";
        notifyStateChanged();
    }

    public void resumeRound() {
        if (!roundActive || !paused) {
            return;
        }
        paused = false;
        timerController.resume();
        lastMessage = "Game resumed.";
        notifyStateChanged();
    }

    public void toggleCoordinate(Coordinate coord) {
        if (!canPlay() || !board.isInside(coord)) {
            return;
        }
        int index = selectedPath.indexOf(coord);
        if (index == selectedPath.size() - 1 && index >= 0) {
            selectedPath.remove(index);
        } else if (index >= 0) {
            selectedPath.subList(index + 1, selectedPath.size()).clear();
        } else if (!selectedPath.isEmpty() && !selectedPath.get(selectedPath.size() - 1).isAdjacentTo(coord)) {
            lastMessage = "Cubes must be adjacent.";
        } else {
            selectedPath.add(coord);
        }
        notifyStateChanged();
    }

    public void undoLastCoordinate() {
        if (!canPlay() || selectedPath.isEmpty()) {
            return;
        }
        selectedPath.remove(selectedPath.size() - 1);
        notifyStateChanged();
    }

    public void clearSelection() {
        if (!canPlay()) {
            return;
        }
        selectedPath.clear();
        notifyStateChanged();
    }

    public void switchPlayer() {
        if (!canPlay() || mode.getPlayerCount() <= 1) {
            return;
        }
        activePlayerIndex = (activePlayerIndex + 1) % mode.getPlayerCount();
        unsavedChanges = true;
        selectedPath.clear();
        lastMessage = "Active player: " + getActivePlayer();
        notifyStateChanged();
    }

    public void submitCurrentWord() {
        if (!canPlay()) {
            return;
        }
        if (selectedPath.isEmpty()) {
            lastMessage = "Select cubes first.";
            notifyStateChanged();
            return;
        }
        List<Coordinate> path = List.copyOf(selectedPath);
        String word = board.buildWordFromPath(path);
        selectedPath.clear();

        for (WordValidator validator : buildValidators()) {
            WordValidator.ValidationResult result = validator.validate(board, path, word);
            if (!result.isValid()) {
                lastMessage = "Rejected " + word.toUpperCase(Locale.ROOT) + ": " + result.reason();
                notifyStateChanged();
                return;
            }
        }

        String player = getActivePlayer();
        foundWordsByPlayer.get(player).add(word);
        submissions.add(new WordSubmission(player, word, path));
        unsavedChanges = true;
        lastMessage = "Accepted: " + word.toUpperCase(Locale.ROOT) + " (" + player + ")";
        notifyStateChanged();
    }

    /** Ends the round and lists the dictionary words that nobody found. */
    public void finishRound() {
        if (!roundActive) {
            return;
        }
        timerController.stop();
        paused = false;
        roundActive = false;
        remainingSeconds = 0;
        unsavedChanges = true;
        selectedPath.clear();
        missedWords = computeMissedWords();
        lastMessage = "Round finished. " + missedWords.size() + " missed words available.";
        notifyStateChanged();
    }

    /** Stops the countdown when the window closes. */
    public void shutdown() {
        timerController.stop();
    }

    public void saveGame(Path target) throws IOException {
        saveRepository.save(target, new SavedGameData(mode, difficulty, getActivePlayer(),
                remainingSeconds, roundActive, board, copyWords(), List.copyOf(submissions)));
        unsavedChanges = false;
        lastMessage = "Saved to " + target.getFileName();
        notifyStateChanged();
    }

    /** Replaces the current game only after the whole file has been validated. */
    public void loadGame(Path source) throws IOException {
        SavedGameData data = saveRepository.load(source);

        timerController.stop();
        paused = false;
        mode = data.mode();
        difficulty = data.difficulty();
        scoringMode = scoringFor(mode);
        board = data.board();
        roundActive = data.roundActive();
        remainingSeconds = data.remainingSeconds();
        activePlayerIndex = mode.playerNames().indexOf(data.activePlayer());
        selectedPath.clear();
        resetWords();
        data.foundWordsByPlayer().forEach((player, words) -> foundWordsByPlayer.get(player).addAll(words));
        submissions.clear();
        submissions.addAll(data.submissions());
        missedWords = roundActive ? List.of() : computeMissedWords();
        unsavedChanges = false;
        lastMessage = "Loaded from " + source.getFileName();
        if (roundActive) {
            timerController.start(remainingSeconds);
        }
        notifyStateChanged();
    }

    public String getActivePlayer() {
        return mode.playerNames().get(activePlayerIndex);
    }

    public GameStateSnapshot snapshot() {
        return new GameStateSnapshot(mode, difficulty, getActivePlayer(), remainingSeconds, roundActive,
                board, List.copyOf(selectedPath), board.buildWordFromPath(selectedPath), copyWords(),
                List.copyOf(submissions), missedWords, scoringMode.calculateScores(foundWordsByPlayer),
                lastMessage);
    }

    private boolean canPlay() {
        return roundActive && !paused;
    }

    private List<WordValidator> buildValidators() {
        return List.of(
                new PathValidator(),
                new MinLengthValidator(difficulty.getMinWordLength()),
                new DictionaryValidator(dictionary),
                new NotAlreadyFoundValidator(foundWordsByPlayer.get(getActivePlayer())));
    }

    private static ScoringMode scoringFor(GameMode gameMode) {
        return gameMode.getPlayerCount() > 1 ? new CompetitiveScoringMode() : new SoloScoringMode();
    }

    private List<String> computeMissedWords() {
        Set<String> possible = new BoardSolver(dictionary, difficulty.getMinWordLength()).findValidWords(board);
        List<String> missing = new ArrayList<>(possible);
        foundWordsByPlayer.values().forEach(missing::removeAll);
        Collections.sort(missing);
        return List.copyOf(missing);
    }

    private Map<String, Set<String>> copyWords() {
        Map<String, Set<String>> copy = new LinkedHashMap<>();
        foundWordsByPlayer.forEach((player, words) ->
                copy.put(player, Collections.unmodifiableSet(new LinkedHashSet<>(words))));
        return Collections.unmodifiableMap(copy);
    }

    private void resetWords() {
        foundWordsByPlayer.clear();
        for (String player : mode.playerNames()) {
            foundWordsByPlayer.put(player, new LinkedHashSet<>());
        }
    }

    private void notifyStateChanged() {
        GameStateSnapshot snapshot = snapshot();
        for (Consumer<GameStateSnapshot> listener : listeners) {
            listener.accept(snapshot);
        }
    }
}
