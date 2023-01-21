package com.noah.smg.game.games.gulag;

import com.noah.smg.game.GameState;
import com.noah.smg.player.data.PlayerData;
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
    public void init() {
        this.addLine(ServerConstants.PRIMARY_COLOR + "play.smg.com"); //1
        this.addBlankSpace();
        this.addLine(ChatColor.WHITE + "Last man standing wins!");
        this.addLine(ChatColor.WHITE + "It's the gulags comrade!");
        this.addBlankSpace();
        this.addLine(ChatColor.WHITE + " - " + ServerConstants.PRIMARY_COLOR + "None");
        this.addLine(ChatColor.WHITE + " - " + ServerConstants.PRIMARY_COLOR + "None");
        this.addLine(ChatColor.WHITE + "Currently fighting:"); //8
    }

    @Override
    public void update(PlayerData player) {

        if (gulag.getGameState() == GameState.STARTED) {
            PlayerData redPlayer = this.gulag.getRedPlayer();
            PlayerData bluePlayer = this.gulag.getBluePlayer();

            this.setLine(5, ChatColor.WHITE + " - " + ServerConstants.PRIMARY_COLOR + (redPlayer == null ? "None" : redPlayer.getName()));
            this.setLine(6, ChatColor.WHITE + " - " + ServerConstants.PRIMARY_COLOR + (bluePlayer == null ? "None" : bluePlayer.getName()));
            //this.setLine(7, ChatColor.WHITE + "Currently fighting:");
        }

        if (gulag.getGameState() == GameState.ENDED) {
            ArrayList<PlayerData> players = gulag.getAlive();
            if (players.isEmpty()) return;
            PlayerData lastAlive = players.get(0);
            this.setLine(6, ChatColor.BOLD.toString() + ChatColor.GOLD + " ");
            this.setLine(7, "The game has ended.");
            this.setLine(8, ServerConstants.PRIMARY_COLOR + lastAlive.toBukkit().getName() + ChatColor.WHITE + " won.");
        }

    }

}
