package tests;

import engine.BoggleGameEngine;
import engine.GameStateSnapshot;
import io.GameSaveRepository;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.SwingUtilities;
import model.Board;
import model.Coordinate;
import model.Cube;
import model.Difficulty;
import model.GameMode;
import rules.CompetitiveScoringMode;
import rules.MinLengthValidator;
import rules.NotAlreadyFoundValidator;
import rules.PathValidator;
import rules.ScoringMode;
import rules.SoloScoringMode;
import rules.WordValidator;
import ui.BoggleFrame;
import ui.UserPrompter;

/** Repeatable tests with explicit checks. No external libraries. */
public final class TestRunner {
    private static final Set<String> WORDS = Set.of("cat", "cats", "quit", "at", "sit", "rod", "zebra");
    private static final List<String> ROWS = new ArrayList<>();
    private static int failed;
    private static Path tmp;

    private interface Body {
        String run() throws Exception;
    }

    private static void test(String id, String category, String scenario, String expected, Body body) {
        String actual;
        String status = "PASS";
        try {
            actual = body.run();
        } catch (Throwable ex) {
            actual = "Check failed: " + ex.getMessage();
            status = "FAIL";
            failed++;
        }
        ROWS.add(String.join("\t", id, category, scenario, expected, actual, status));
        System.out.println(status + "  " + id + "  " + scenario + " -> " + actual);
    }

    private static void check(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError(what);
        }
    }

    // Board used by the tests:  C A T S / Qu I E N / O R L M / D U P H
    static Board board() {
        String[] l = {"C", "A", "T", "S", "Qu", "I", "E", "N", "O", "R", "L", "M", "D", "U", "P", "H"};
        Cube[][] g = new Cube[4][4];
        for (int i = 0; i < 16; i++) {
            g[i / 4][i % 4] = new Cube(l[i]);
        }
        return new Board(g);
    }

    private static BoggleGameEngine engine(GameMode mode, Difficulty difficulty) {
        BoggleGameEngine e = new BoggleGameEngine(WORDS, new GameSaveRepository(), new Random(1));
        e.startRound(board(), mode, difficulty);
        return e;
    }

    private static void play(BoggleGameEngine e, int... cells) {
        for (int cell : cells) {
            e.toggleCoordinate(new Coordinate(cell / 4, cell % 4));
        }
        e.submitCurrentWord();
    }

    private static int score(BoggleGameEngine e, String player) {
        return e.snapshot().scoresByPlayer().get(player);
    }

    public static void main(String[] args) throws Exception {
        tmp = Files.createTempDirectory("boggle-test");
        coreTests();
        evaluationTest();
        if (!GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeAndWait(TestRunner::guiTests);
        } else {
            System.out.println("GUI tests skipped: no display.");
        }
        Files.write(Path.of("test-results.tsv"), ROWS, StandardCharsets.UTF_8);
        System.out.println((ROWS.size() - failed) + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void coreTests() {
        test("TC-01", "Core", "Start SOLO, Medium round", "Active round, 180 s", () -> {
            GameStateSnapshot s = engine(GameMode.SOLO, Difficulty.MEDIUM).snapshot();
            check(s.roundActive() && s.remainingSeconds() == 180, "state");
            return "Active, " + s.remainingSeconds() + " s";
        });
        test("TC-02", "Rule", "Start Easy, Medium, Hard", "300 / 180 / 90 s", () -> {
            List<Integer> t = new ArrayList<>();
            for (Difficulty d : Difficulty.values()) {
                t.add(engine(GameMode.SOLO, d).snapshot().remainingSeconds());
            }
            check(t.equals(List.of(300, 180, 90)), t.toString());
            return t + " s";
        });
        test("TC-03", "Core", "Submit valid word CAT", "Accepted, 1 point, player and word stored", () -> {
            BoggleGameEngine e = engine(GameMode.SOLO, Difficulty.MEDIUM);
            play(e, 0, 1, 2);
            var s = e.snapshot().submissions().get(0);
            check(score(e, "Player 1") == 1 && s.getWord().equals("cat")
                    && s.getPlayerName().equals("Player 1"), "submission");
            return "cat by Player 1, 1 point";
        });
        test("TC-04", "Boundary", "Select a non-adjacent cube", "Cube not added", () -> {
            BoggleGameEngine e = engine(GameMode.SOLO, Difficulty.MEDIUM);
            e.toggleCoordinate(new Coordinate(0, 0));
            e.toggleCoordinate(new Coordinate(3, 3));
            check(e.snapshot().selectedPath().size() == 1, "path");
            return e.snapshot().lastMessage();
        });
        test("TC-05", "Boundary", "Re-click the last cube", "Last cube removed", () -> {
            BoggleGameEngine e = engine(GameMode.SOLO, Difficulty.MEDIUM);
            e.toggleCoordinate(new Coordinate(0, 0));
            e.toggleCoordinate(new Coordinate(0, 1));
            e.toggleCoordinate(new Coordinate(0, 1));
            check(e.snapshot().currentWordPreview().equals("c"), "preview");
            return "Preview is c";
        });
        test("TC-06", "Invalid", "Submit a non-dictionary word", "Rejected, score 0", () -> {
            BoggleGameEngine e = engine(GameMode.SOLO, Difficulty.MEDIUM);
            play(e, 1, 0);
            play(e, 3, 2, 1);
            check(score(e, "Player 1") == 0 && e.snapshot().submissions().isEmpty(), "changed");
            return e.snapshot().lastMessage();
        });
        test("TC-07", "Boundary", "Submit 3-letter word on Hard", "Rejected (minimum 4)", () -> {
            BoggleGameEngine e = engine(GameMode.SOLO, Difficulty.HARD);
            play(e, 0, 1, 2);
            check(e.snapshot().submissions().isEmpty(), "accepted");
            return e.snapshot().lastMessage();
        });
        test("TC-08", "Rule", "Form QUIT with the Qu cube", "3 cubes, 4 letters, accepted", () -> {
            BoggleGameEngine e = engine(GameMode.SOLO, Difficulty.HARD);
            play(e, 4, 5, 2);
            var s = e.snapshot().submissions().get(0);
            check(s.getWord().equals("quit") && s.getPath().size() == 3, s.getWord());
            return "quit accepted with 3 cubes";
        });
        test("TC-09", "Invalid", "Submit the same word twice", "Second attempt ignored", () -> {
            BoggleGameEngine e = engine(GameMode.SOLO, Difficulty.MEDIUM);
            play(e, 0, 1, 2);
            play(e, 0, 1, 2);
            check(e.snapshot().submissions().size() == 1 && score(e, "Player 1") == 1, "duplicate");
            return e.snapshot().lastMessage();
        });
        test("TC-10", "Rule", "Two players, one shared word and one unique", "Shared word cancelled", () -> {
            BoggleGameEngine e = engine(GameMode.COMPETITIVE_2P, Difficulty.MEDIUM);
            play(e, 0, 1, 2);
            e.switchPlayer();
            play(e, 0, 1, 2);
            play(e, 4, 5, 2);
            check(score(e, "Player 1") == 0 && score(e, "Player 2") == 1, "scores");
            return "Player 1: 0, Player 2: 1";
        });
        test("TC-11", "Polymorphism", "Both ScoringMode subclasses through the superclass",
                "Solo counts, competitive cancels", () -> {
            Map<String, Set<String>> w = Map.of("A", Set.of("planet"), "B", Set.of("planet"));
            ScoringMode solo = new SoloScoringMode();
            ScoringMode versus = new CompetitiveScoringMode();
            check(solo.calculateScores(w).get("A") == 3 && versus.calculateScores(w).get("A") == 0, "scores");
            return "Solo 3, competitive 0";
        });
        test("TC-12", "Interface", "WordValidator implementations through the interface",
                "Short word and reused cube rejected", () -> {
            List<Coordinate> reused = List.of(new Coordinate(0, 0), new Coordinate(0, 1), new Coordinate(0, 0));
            WordValidator length = new MinLengthValidator(3);
            WordValidator path = new PathValidator();
            var a = length.validate(board(), reused, "at");
            var b = path.validate(board(), reused, "cac");
            check(!a.isValid() && !b.isValid(), "valid");
            return a.reason() + "; " + b.reason();
        });
        test("TC-13", "Core", "Select and submit while paused", "Nothing changes", () -> {
            BoggleGameEngine e = engine(GameMode.SOLO, Difficulty.MEDIUM);
            e.pauseRound();
            play(e, 0, 1, 2);
            check(e.snapshot().selectedPath().isEmpty() && e.snapshot().submissions().isEmpty(), "changed");
            return "No path, no submission";
        });
        test("TC-14", "Core", "Finish round after finding CAT", "Missed list has other board words", () -> {
            BoggleGameEngine e = engine(GameMode.SOLO, Difficulty.MEDIUM);
            play(e, 0, 1, 2);
            e.finishRound();
            List<String> m = e.snapshot().missedWords();
            check(m.contains("cats") && m.contains("quit") && !m.contains("cat"), m.toString());
            return "Missed: " + m;
        });
        test("TC-15", "Persistence", "Save and load a 4-player Hard game", "All state restored", () -> {
            BoggleGameEngine e = engine(GameMode.COMPETITIVE_4P, Difficulty.HARD);
            e.switchPlayer();
            play(e, 4, 5, 2);
            Path file = tmp.resolve("round.txt");
            e.saveGame(file);
            BoggleGameEngine o = engine(GameMode.SOLO, Difficulty.EASY);
            o.loadGame(file);
            var s = o.snapshot();
            check(s.mode() == GameMode.COMPETITIVE_4P && s.difficulty() == Difficulty.HARD
                    && s.activePlayer().equals("Player 2") && s.submissions().size() == 1
                    && s.scoresByPlayer().get("Player 2") == 1 && s.remainingSeconds() == 90
                    && !o.hasUnsavedChanges(), "state differs");
            o.shutdown();
            return "Mode, difficulty, turn, time, path and score restored";
        });
        test("TC-16", "Invalid I/O", "Load malformed files", "Each rejected, game unchanged", () -> {
            BoggleGameEngine e = engine(GameMode.SOLO, Difficulty.MEDIUM);
            Path good = tmp.resolve("good.txt");
            play(e, 0, 1, 2);
            e.saveGame(good);
            String text = Files.readString(good);
            List<String> bad = List.of("hello", text.replace("version=1", "version=9"),
                    text.replace("remainingSeconds=180", "remainingSeconds=abc"),
                    text.replace(";cat;", ";dog;"), text.replace("board=C,", "board="),
                    text.replace("Player 1;cat", "Player 7;cat"));
            var before = e.snapshot();
            for (String content : bad) {
                Path f = tmp.resolve("bad.txt");
                Files.writeString(f, content);
                try {
                    e.loadGame(f);
                    throw new AssertionError("accepted: " + content);
                } catch (IOException expected) {
                    check(e.snapshot().submissions().equals(before.submissions()), "changed");
                }
            }
            return bad.size() + " files rejected, state unchanged";
        });
        test("TC-17", "Invalid I/O", "Load a missing file", "Readable error", () -> {
            try {
                engine(GameMode.SOLO, Difficulty.MEDIUM).loadGame(tmp.resolve("none.txt"));
            } catch (IOException ex) {
                return ex.getMessage();
            }
            throw new AssertionError("no error");
        });
        test("TC-18", "Invalid I/O", "Save into a folder that does not exist",
                "Error, game still unsaved", () -> {
            BoggleGameEngine e = engine(GameMode.SOLO, Difficulty.MEDIUM);
            try {
                e.saveGame(tmp.resolve("no-folder/x.txt"));
            } catch (IOException ex) {
                check(e.hasUnsavedChanges(), "marked saved");
                return "IOException, still marked unsaved";
            }
            throw new AssertionError("no error");
        });
    }

    private static void evaluationTest() {
        test("TC-30", "Interface", "NotAlreadyFoundValidator through WordValidator",
                "Found word rejected, new word allowed", () -> {
            WordValidator rule = new NotAlreadyFoundValidator(Set.of("cat"));
            var again = rule.validate(board(), List.of(), "cat");
            check(!again.isValid() && rule.validate(board(), List.of(), "cats").isValid(), "rule");
            return "cat: " + again.reason() + "; cats: valid";
        });
    }

    /** Answers dialogs from fields instead of showing them. */
    private static final class ScriptedPrompter implements UserPrompter {
        UnsavedChoice choice = UnsavedChoice.CANCEL;
        Path saveFile;
        Path loadFile;
        boolean overwrite;
        int questions;
        String error = "";

        @Override
        public UnsavedChoice askUnsavedChanges(Component parent) {
            questions++;
            return choice;
        }

        @Override
        public Path chooseSaveFile(Component parent) {
            return saveFile;
        }

        @Override
        public Path chooseLoadFile(Component parent) {
            return loadFile;
        }

        @Override
        public boolean confirmOverwrite(Component parent, Path file) {
            return overwrite;
        }

        @Override
        public void showError(Component parent, String message) {
            error = message;
        }
    }

    static <T> void findAll(Component c, Class<T> type, List<T> out) {
        if (type.isInstance(c)) {
            out.add(type.cast(c));
        }
        if (c instanceof Container box) {
            for (Component child : box.getComponents()) {
                findAll(child, type, out);
            }
        }
    }

    private static AbstractButton button(BoggleFrame f, String text) {
        List<AbstractButton> all = new ArrayList<>();
        findAll(f, AbstractButton.class, all);
        return all.stream().filter(b -> text.equals(b.getText())).findFirst()
                .orElseThrow(() -> new AssertionError("no button " + text));
    }

    private record Gui(BoggleGameEngine engine, BoggleFrame frame, ScriptedPrompter prompter) {
        static Gui open() {
            BoggleGameEngine e = new BoggleGameEngine(WORDS, new GameSaveRepository(), new Random(1));
            ScriptedPrompter p = new ScriptedPrompter();
            BoggleFrame f = new BoggleFrame(e, p);
            e.addStateListener(f::render);
            f.setVisible(true);
            e.startRound(board(), GameMode.SOLO, Difficulty.MEDIUM);
            return new Gui(e, f, p);
        }

        void close() {
            engine.shutdown();
            frame.dispose();
        }

        void key(String name) {
            frame.getRootPane().getActionMap().get(name)
                    .actionPerformed(new ActionEvent(frame, 0, name));
        }
    }

    private static void guiTest(String id, String scenario, String expected, GuiBody body) {
        test(id, "GUI", scenario, expected, () -> {
            Gui g = Gui.open();
            try {
                return body.run(g);
            } finally {
                g.close();
            }
        });
    }

    private interface GuiBody {
        String run(Gui g) throws Exception;
    }

    private static void guiTests() {
        guiTest("TC-19", "Click C, A, T and press Submit", "Word accepted", g -> {
            button(g.frame, "C").doClick(0);
            button(g.frame, "A").doClick(0);
            button(g.frame, "T").doClick(0);
            button(g.frame, "Submit  ·  Enter").doClick(0);
            check(g.engine.snapshot().submissions().size() == 1, "not accepted");
            return g.engine.snapshot().lastMessage();
        });
        guiTest("TC-20", "Backspace and Esc actions", "Undo one cube, then clear", g -> {
            button(g.frame, "C").doClick(0);
            button(g.frame, "A").doClick(0);
            g.key("undoCube");
            String after = g.engine.snapshot().currentWordPreview();
            g.key("clearSelection");
            check(after.equals("c") && g.engine.snapshot().selectedPath().isEmpty(), after);
            return "c, then empty";
        });
        guiTest("TC-21", "Press Pause", "Cubes show ?, button says Resume", g -> {
            button(g.frame, "Pause").doClick(0);
            List<AbstractButton> all = new ArrayList<>();
            findAll(g.frame, AbstractButton.class, all);
            long masked = all.stream().filter(b -> "?".equals(b.getText())).count();
            check(masked == 16, "masked " + masked);
            button(g.frame, "Resume");
            return "16 cubes masked, Resume shown";
        });
        guiTest("TC-22", "New Game with unsaved changes, choose Cancel", "Current game kept", g -> {
            g.engine.toggleCoordinate(new Coordinate(0, 0));
            button(g.frame, "New Game").doClick(0);
            check(g.prompter.questions == 1 && g.engine.snapshot().selectedPath().size() == 1
                    && !g.engine.isPaused(), "replaced");
            return "Asked once, game kept and running";
        });
        guiTest("TC-23", "New Game with unsaved changes, choose Discard", "New round starts", g -> {
            play(g.engine, 0, 1, 2);
            g.prompter.choice = UserPrompter.UnsavedChoice.DISCARD;
            button(g.frame, "New Game").doClick(0);
            check(g.engine.snapshot().submissions().isEmpty() && g.engine.isRoundActive(), "kept");
            return "New round, no old words";
        });
        guiTest("TC-24", "Close window: Cancel, then Save", "Stays open, then saves and closes", g -> {
            var closing = new WindowEvent(g.frame, WindowEvent.WINDOW_CLOSING);
            g.frame.dispatchEvent(closing);
            check(g.frame.isDisplayable(), "closed on cancel");
            g.prompter.choice = UserPrompter.UnsavedChoice.SAVE;
            g.prompter.saveFile = tmp.resolve("on-close.txt");
            g.frame.dispatchEvent(closing);
            check(!g.frame.isDisplayable() && Files.exists(g.prompter.saveFile), "not saved");
            return "Open after Cancel; saved and closed after Save";
        });
        guiTest("TC-25", "Save over a file and answer No", "File unchanged", g -> {
            Path file = tmp.resolve("keep.txt");
            Files.writeString(file, "old");
            g.prompter.saveFile = file;
            button(g.frame, "Save").doClick(0);
            check(Files.readString(file).equals("old") && g.engine.hasUnsavedChanges(), "overwritten");
            return "File still contains old text";
        });
        guiTest("TC-26", "Load a malformed file", "Error shown, game unchanged", g -> {
            Path file = tmp.resolve("broken.txt");
            Files.writeString(file, "nonsense");
            g.prompter.choice = UserPrompter.UnsavedChoice.DISCARD;
            g.prompter.loadFile = file;
            button(g.frame, "Load").doClick(0);
            check(!g.prompter.error.isEmpty() && g.engine.isRoundActive() && !g.engine.isPaused(), "state");
            return g.prompter.error;
        });
        guiTest("TC-27", "Replay with nothing selected", "Prompt to select a word", g -> {
            button(g.frame, "Replay Selected Path").doClick(0);
            return "No exception";
        });
        guiTest("TC-28", "Selected replay word after a screen refresh", "Selection stays", g -> {
            play(g.engine, 0, 1, 2);
            List<JList> lists = new ArrayList<>();
            findAll(g.frame, JList.class, lists);
            JList<?> list = lists.stream().filter(l -> l.getModel().getSize() == 1
                    && l.getModel().getElementAt(0) instanceof model.WordSubmission).findFirst().orElseThrow();
            list.setSelectedIndex(0);
            g.frame.render(g.engine.snapshot());
            check(list.getSelectedIndex() == 0, "selection lost");
            return "Still selected";
        });
        guiTest("TC-29", "Change Mode box during a round", "No reset until New Game", g -> {
            play(g.engine, 0, 1, 2);
            List<JComboBox> boxes = new ArrayList<>();
            findAll(g.frame, JComboBox.class, boxes);
            boxes.stream().filter(b -> b.getItemAt(0) instanceof GameMode).findFirst().orElseThrow()
                    .setSelectedIndex(1);
            check(g.engine.snapshot().submissions().size() == 1 && g.engine.getMode() == GameMode.SOLO, "reset");
            return "Words and mode kept";
        });
    }
}
