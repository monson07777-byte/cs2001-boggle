package app;

import engine.BoggleGameEngine;
import io.DictionaryLoader;
import io.GameSaveRepository;
import java.io.IOException;
import java.util.Set;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import ui.BoggleFrame;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            installSystemLookAndFeel();
            try {
                Set<String> dictionary = new DictionaryLoader().loadFromResource("words.txt");
                BoggleGameEngine engine = new BoggleGameEngine(dictionary, new GameSaveRepository());
                BoggleFrame frame = new BoggleFrame(engine);
                engine.addStateListener(frame::render);
                frame.setVisible(true);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "Cannot load the word list: " + ex.getMessage(),
                        "26 Boggle", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void installSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            System.err.println("Using the default look and feel: " + ex.getMessage());
        }
    }
}
