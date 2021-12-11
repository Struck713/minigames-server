package com.noah.smg.game;

import org.bukkit.ChatColor;

public enum GameState {
    LOBBY("Lobby", ChatColor.YELLOW),
    PRESTARTED("Prestarted", ChatColor.BLUE),
    STARTED("Started", ChatColor.GREEN),
    ENDED("Ended", ChatColor.RED),
    STOPPED("Stopped", ChatColor.DARK_RED);

    private String name;
    private ChatColor color;

    private GameState(final String name, final ChatColor color) {
        this.name = name;
        this.color = color;
    }

    public String getName() {
        return this.name;
    }

    public ChatColor getColor() {
        return this.color;
    }

    public String getDisplayedName() {
        return this.color.toString() + this.name;
    }
}
