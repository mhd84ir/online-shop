package org.example.cli.menu;

import java.util.ArrayList;
import java.util.List;
import org.example.cli.ConsoleIO;

/**
 * A numbered console menu. Each entry is a label and an action, so adding an entry is one more {@link #item} call
 * instead of another branch in a switch. Rule violations raised by an action are reported and do not stop the menu.
 */
public final class Menu {

    private static final String DEFAULT_BACK_LABEL = "بازگشت";

    private final ConsoleIO io;
    private final String title;
    private final List<String> labels = new ArrayList<>();
    private final List<Runnable> actions = new ArrayList<>();
    private String backLabel = DEFAULT_BACK_LABEL;
    private Runnable beforeEachShow = () -> { };

    public Menu(ConsoleIO io, String title) {
        this.io = io;
        this.title = title;
    }

    public Menu item(String label, Runnable action) {
        labels.add(label);
        actions.add(action);
        return this;
    }

    /** Text of the entry numbered 0, which leaves the menu. */
    public Menu backLabel(String label) {
        this.backLabel = label;
        return this;
    }

    /** Something to print every time the menu is about to be shown, for example the current cart. */
    public Menu beforeEachShow(Runnable action) {
        this.beforeEachShow = action;
        return this;
    }

    /** Shows the menu once and runs the chosen action; false means the user chose the back entry. */
    public boolean showOnce() {
        io.attempt(beforeEachShow);
        int choice = io.chooseOption(title, labels, backLabel);
        if (choice == 0) {
            return false;
        }
        io.attempt(actions.get(choice - 1));
        return true;
    }

    /** Shows the menu again and again until the user chooses the back entry. */
    public void loop() {
        while (showOnce()) {
            // every pass shows the menu and runs one action
        }
    }
}
