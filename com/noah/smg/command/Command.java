package com.noah.smg.command;

import com.noah.smg.player.ConnectedPlayer;

public abstract class Command {
    private String command;
    private int permissionLevel;
    private String helpMenu;

    public Command(final String command, final int permissionLevel, final String helpMenu) {
        this.command = command;
        this.permissionLevel = permissionLevel;
        this.helpMenu = helpMenu;
    }

    public Command(final String command, final String helpMenu) {
        this(command, 0, helpMenu);
    }

    public abstract CommandReturn execute(final ConnectedPlayer p0, final String p1, final String[] p2);

    public String getCommand() {
        return this.command;
    }

    public int getPermissionLevel() {
        return this.permissionLevel;
    }

    public String getHelpMenu() {
        return this.helpMenu;
    }
}
