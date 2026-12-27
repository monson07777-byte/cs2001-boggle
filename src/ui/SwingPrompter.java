package ui;

import java.awt.Component;
import java.io.File;
import java.nio.file.Path;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/** The real dialogs. */
public final class SwingPrompter implements UserPrompter {
    @Override
    public UnsavedChoice askUnsavedChanges(Component parent) {
        String[] options = {"Save", "Discard", "Cancel"};
        int answer = JOptionPane.showOptionDialog(parent, "The current game has unsaved changes.",
                "Unsaved changes", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                null, options, options[0]);
        if (answer == 0) {
            return UnsavedChoice.SAVE;
        }
        return answer == 1 ? UnsavedChoice.DISCARD : UnsavedChoice.CANCEL;
    }

    @Override
    public Path chooseSaveFile(Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("boggle-save.txt"));
        return chooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION
                ? chooser.getSelectedFile().toPath() : null;
    }

    @Override
    public Path chooseLoadFile(Component parent) {
        JFileChooser chooser = new JFileChooser();
        return chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION
                ? chooser.getSelectedFile().toPath() : null;
    }

    @Override
    public boolean confirmOverwrite(Component parent, Path file) {
        return JOptionPane.showConfirmDialog(parent, "Overwrite " + file.getFileName() + "?",
                "Confirm overwrite", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    @Override
    public void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
