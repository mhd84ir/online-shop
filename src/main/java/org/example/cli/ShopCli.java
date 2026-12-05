package org.example.cli;

import java.util.List;
import org.example.cli.menu.Menu;

/** The main loop of the terminal application: shows the menu of the kind of user who is logged in. */
public class ShopCli {

    private final ConsoleIO io;
    private final SessionState state;
    private final List<RoleMenu> roleMenus;

    public ShopCli(ConsoleIO io, SessionState state, List<RoleMenu> roleMenus) {
        this.io = io;
        this.state = state;
        this.roleMenus = List.copyOf(roleMenus);
    }

    public void run() {
        try {
            boolean running = true;
            while (running) {
                running = menuForCurrentUser().showOnce();
            }
        } catch (InputEndedException e) {
            io.blankLine();
        }
        io.println("به امید دیدار!");
    }

    private Menu menuForCurrentUser() {
        return roleMenus.stream()
                .filter(menu -> menu.appliesTo(state))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No role menu applies to the current user"))
                .build();
    }
}
