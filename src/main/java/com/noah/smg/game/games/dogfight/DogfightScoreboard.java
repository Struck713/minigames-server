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
import java.util.Map;

public class DogfightScoreboard extends GameScoreboard {

    private Dogfight dogfight;

    public DogfightScoreboard(Dogfight dogfight) {
        super(dogfight);
        this.dogfight = dogfight;
    }

    @Override
    public List<String> init() {
        return Arrays.asList(

        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

        if (dogfight.getState() == Game.State.PRESTARTED) {
            wrapper.setLine(8, ChatColor.WHITE + "The game has not started yet.");
            wrapper.setBlank(7);
            wrapper.setLine(6,ChatColor.WHITE + "It's time to test your");
            wrapper.setLine(5, ChatColor.WHITE + "flight skills! Who will");
            wrapper.setLine(4, ChatColor.WHITE + "win the dogfight?");
            wrapper.setBlank(3);
            wrapper.setBlank(2);
            wrapper.setLine(1, ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL);
        }

        if (dogfight.getState() == Game.State.STARTED) {
            Map<PlayerData, Dogfight.Team> teams = dogfight.getTeams();
            int i = teams.size() + 2;
            for (Map.Entry<PlayerData, Dogfight.Team> entry : teams.entrySet()) {
                PlayerData playerData = entry.getKey();
                Dogfight.Team team = entry.getValue();
                if (dogfight.getAlive().contains(playerData)) wrapper.setLine(i, team.getColor() + playerData.getName());
                else wrapper.setLine(i, ChatColor.GRAY.toString() + ChatColor.ITALIC + playerData.getName());
                i--;
            }
            wrapper.setBlank(2);
            wrapper.setLine(1, ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL);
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
