package ui;

import java.awt.Component;
import java.nio.file.Path;

/** Every modal question the window asks. Tests replace it with a scripted version. */
public interface UserPrompter {
    enum UnsavedChoice { SAVE, DISCARD, CANCEL }

    UnsavedChoice askUnsavedChanges(Component parent);

    /** Returns null if the user cancels. */
    Path chooseSaveFile(Component parent);

    /** Returns null if the user cancels. */
    Path chooseLoadFile(Component parent);

    boolean confirmOverwrite(Component parent, Path file);

    void showError(Component parent, String message);
}
