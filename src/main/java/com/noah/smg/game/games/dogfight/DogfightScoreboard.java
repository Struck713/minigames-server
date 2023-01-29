package com.noah.smg.game.games.dogfight;

import com.noah.smg.game.Game;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.scoreboard.boards.GameScoreboard;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DogfightScoreboard extends GameScoreboard {

    private Dogfight dogfight;

    public DogfightScoreboard(Dogfight dogfight) {
        super(dogfight);
        this.dogfight = dogfight;
    }

    @Override
    public List<String> init() {
        return Arrays.asList(
                ChatColor.WHITE + "Currently fighting:",
                ChatColor.WHITE + " - " + ServerConstants.PRIMARY_COLOR + "None",
                ChatColor.WHITE + " - " + ServerConstants.PRIMARY_COLOR + "None",
                ScoreboardWrapper.BLANK,
                ChatColor.WHITE + "It's the gulags comrade!",
                ChatColor.WHITE + "Last man standing wins!",
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

        if (dogfight.getState() == Game.State.STARTED) {
            PlayerData redPlayer = this.dogfight.getRedPlayer();
            PlayerData bluePlayer = this.dogfight.getBluePlayer();

            wrapper.setLine(6, ChatColor.WHITE + " - " + ServerConstants.PRIMARY_COLOR + (redPlayer == null ? "None" : redPlayer.getName()));
            wrapper.setLine(7, ChatColor.WHITE + " - " + ServerConstants.PRIMARY_COLOR + (bluePlayer == null ? "None" : bluePlayer.getName()));
            //this.setLine(7, ChatColor.WHITE + "Currently fighting:");
        }

        if (dogfight.getState() == Game.State.ENDED) {
            ArrayList<PlayerData> players = dogfight.getAlive();
            if (players.isEmpty()) return;
            PlayerData lastAlive = players.get(0);
            wrapper.setLine(6, ChatColor.BOLD.toString() + ChatColor.GOLD + " ");
            wrapper.setLine(7, "The game has ended.");
            wrapper.setLine(8, ServerConstants.PRIMARY_COLOR + lastAlive.toBukkit().getName() + ChatColor.WHITE + " won.");
        }

    }

}
