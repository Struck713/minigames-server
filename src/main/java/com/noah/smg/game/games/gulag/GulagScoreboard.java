package com.noah.smg.game.games.gulag;

import com.noah.smg.game.Game;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.scoreboard.boards.GameScoreboard;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;

import java.util.ArrayList;

public class GulagScoreboard extends GameScoreboard {

    private Gulag gulag;

    public GulagScoreboard(Gulag gulag) {
        super(gulag);
        this.gulag = gulag;
    }

    @Override
    public void init(ScoreboardWrapper wrapper) {
        wrapper.setLine(1, ServerConstants.PRIMARY_COLOR + "play.smg.com"); //1
        wrapper.setBlank(2);
        wrapper.setLine(3, ChatColor.WHITE + "Last man standing wins!");
        wrapper.setLine(4, ChatColor.WHITE + "It's the gulags comrade!");
        wrapper.setBlank(5);
        wrapper.setLine(6, ChatColor.WHITE + " - " + ServerConstants.PRIMARY_COLOR + "None");
        wrapper.setLine(7, ChatColor.WHITE + " - " + ServerConstants.PRIMARY_COLOR + "None");
        wrapper.setLine(8, ChatColor.WHITE + "Currently fighting:"); //8
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

        if (gulag.getState() == Game.State.STARTED) {
            PlayerData redPlayer = this.gulag.getRedPlayer();
            PlayerData bluePlayer = this.gulag.getBluePlayer();

            wrapper.setLine(6, ChatColor.WHITE + " - " + ServerConstants.PRIMARY_COLOR + (redPlayer == null ? "None" : redPlayer.getName()));
            wrapper.setLine(7, ChatColor.WHITE + " - " + ServerConstants.PRIMARY_COLOR + (bluePlayer == null ? "None" : bluePlayer.getName()));
            //this.setLine(7, ChatColor.WHITE + "Currently fighting:");
        }

        if (gulag.getState() == Game.State.ENDED) {
            ArrayList<PlayerData> players = gulag.getAlive();
            if (players.isEmpty()) return;
            PlayerData lastAlive = players.get(0);
            wrapper.setLine(6, ChatColor.BOLD.toString() + ChatColor.GOLD + " ");
            wrapper.setLine(7, "The game has ended.");
            wrapper.setLine(8, ServerConstants.PRIMARY_COLOR + lastAlive.toBukkit().getName() + ChatColor.WHITE + " won.");
        }

    }

}
