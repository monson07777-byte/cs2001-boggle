package tools;

import engine.BoggleGameEngine;
import io.DictionaryLoader;
import io.GameSaveRepository;
import java.awt.Component;
import java.awt.Container;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JList;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import model.Board;
import model.Coordinate;
import model.Cube;
import model.Difficulty;
import model.GameMode;
import ui.BoggleFrame;
import ui.SwingPrompter;

/** Regenerates the report screenshots and sample-data/sample-save.txt from the real application. */
public final class Screenshots {
    private static BoggleGameEngine engine;
    private static BoggleFrame frame;

    public static void main(String[] args) throws Exception {
        new File("shots").mkdirs();
        SwingUtilities.invokeAndWait(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                engine = new BoggleGameEngine(new DictionaryLoader().loadFromResource("words.txt"),
                        new GameSaveRepository());
                frame = new BoggleFrame(engine);
                engine.addStateListener(frame::render);
                frame.setSize(1050, 720);
                frame.setLocation(0, 0);
                frame.setVisible(true);
                engine.startRound(board(), GameMode.SOLO, Difficulty.MEDIUM);
            } catch (Exception ex) {
                throw new IllegalStateException(ex);
            }
        });
        shot("1-start");
        run(() -> select(0, 1, 2));
        shot("2-selection");
        run(() -> {
            engine.submitCurrentWord();
            select(4, 5, 2);
            engine.submitCurrentWord();
            select(0, 1);
            button("Dark Mode").doClick(0);
        });
        shot("3-dark");
        run(() -> {
            engine.clearSelection();
            button("Light Mode").doClick(0);
            button("Pause").doClick(0);
        });
        shot("4-pause");
        run(() -> {
            button("Resume").doClick(0);
            engine.finishRound();
            for (JList<?> list : find(frame, JList.class)) {
                if (list.getModel().getSize() == 2) {
                    list.setSelectedIndex(1);
                }
            }
            find(frame, JTabbedPane.class).get(0).setSelectedIndex(2);
        });
        shot("5-missed");
        run(() -> {
            try {
                engine.saveGame(Path.of("sample-data/sample-save.txt"));
            } catch (Exception ex) {
                throw new IllegalStateException(ex);
            }
        });
        SwingUtilities.invokeLater(() -> new SwingPrompter()
                .showError(frame, "Load failed: Unsupported or missing version"));
        Thread.sleep(800);
        ImageIO.write(new Robot().createScreenCapture(new Rectangle(frame.getBounds())), "png",
                new File("shots/6-error.png"));
        System.exit(0);
    }

    private static Board board() {
        String[] l = {"C", "A", "T", "S", "Qu", "I", "E", "N", "O", "R", "L", "M", "D", "U", "P", "H"};
        Cube[][] grid = new Cube[4][4];
        for (int i = 0; i < 16; i++) {
            grid[i / 4][i % 4] = new Cube(l[i]);
        }
        return new Board(grid);
    }

    private static void select(int... cells) {
        for (int cell : cells) {
            engine.toggleCoordinate(new Coordinate(cell / 4, cell % 4));
        }
    }

    private static void run(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    private static void shot(String name) throws Exception {
        Thread.sleep(300);
        run(() -> {
            Component root = frame.getRootPane();
            BufferedImage image = new BufferedImage(root.getWidth(), root.getHeight(), BufferedImage.TYPE_INT_RGB);
            root.paint(image.getGraphics());
            try {
                ImageIO.write(image, "png", new File("shots/" + name + ".png"));
            } catch (Exception ex) {
                throw new IllegalStateException(ex);
            }
        });
    }

    private static AbstractButton button(String text) {
        return find(frame, AbstractButton.class).stream()
                .filter(b -> text.equals(b.getText())).findFirst().orElseThrow();
    }

    private static <T> List<T> find(Component c, Class<T> type) {
        List<T> out = new ArrayList<>();
        if (type.isInstance(c)) {
            out.add(type.cast(c));
        }
        if (c instanceof Container box) {
            for (Component child : box.getComponents()) {
                out.addAll(find(child, type));
            }
        }
        return out;
    }
}
