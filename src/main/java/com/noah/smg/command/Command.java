package com.noah.smg.command;

import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.util.Lang;
import org.bukkit.ChatColor;

public abstract class Command {

    private String command;
    private String[] aliases;
    private int permissionLevel;
    private String helpMenu;

    public Command(String command, int permissionLevel, String helpMenu, String[] aliases) {
        this.command = command;
        this.permissionLevel = permissionLevel;
        this.helpMenu = helpMenu;
        this.aliases = aliases;
    }

    public Command(String command, int permissionLevel, String helpMenu) {
        this(command, permissionLevel, helpMenu, new String[0]);
    }

    public Command(String command, String helpMenu) {
        this(command, 0, helpMenu);
    }

    public Command(String command) {
        this(command, Lang.get("Help", "Sorry. It appears that " + ChatColor.WHITE + "/" + command + ChatColor.GRAY + " has no help menu."));
    }

    public abstract CommandReturn execute(ConnectedPlayer p0, String p1, String[] p2);

    public void setAliases(String... aliases) {
        this.aliases = aliases;
    }

    public String[] getAliases() {
        return aliases;
    }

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
