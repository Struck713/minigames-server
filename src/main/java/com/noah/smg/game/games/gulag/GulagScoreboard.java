package com.noah.smg.game.games.gulag;

import com.noah.smg.game.GameState;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.scoreboard.boards.GameScoreboard;
import org.bukkit.ChatColor;

import java.util.ArrayList;

public class GulagScoreboard extends GameScoreboard {

    private Gulag gulag;

    public GulagScoreboard(Gulag gulag) {
        super(gulag);
        this.gulag = gulag;
    }

    @Override
    public void init() {
        this.addLine(ChatColor.YELLOW + "play.smg.com"); //1
        this.addBlankSpace();
        this.addLine(ChatColor.WHITE + "Last man standing wins!");
        this.addLine(ChatColor.WHITE + "It's the gulags comrade!");
        this.addBlankSpace();
        this.addLine(ChatColor.WHITE + " - " + ChatColor.YELLOW + "None");
        this.addLine(ChatColor.WHITE + " - " + ChatColor.YELLOW + "None");
        this.addLine(ChatColor.WHITE + "Currently fighting:"); //8
    }

    @Override
    public void update(ConnectedPlayer player) {

        if (gulag.getGameState() == GameState.ENDED) {
            ArrayList<ConnectedPlayer> players = gulag.getAlive();
            if (players.size() <= 0) {
                return;
            }
            ConnectedPlayer lastAlive = players.get(0);
            this.setLine(6, ChatColor.BOLD.toString() + ChatColor.GOLD + " ");
            this.setLine(7, "The game has ended.");
            this.setLine(8, ChatColor.YELLOW + lastAlive.getPlayer().getName() + ChatColor.WHITE + " won.");
            return;
        }

    }

}
