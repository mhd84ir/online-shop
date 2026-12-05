package org.example.cli;

import org.example.cli.menu.Menu;

/** The top-level menu of one kind of user. {@link ShopCli} shows the first role menu that applies. */
public interface RoleMenu {

    boolean appliesTo(SessionState state);

    Menu build();
}
