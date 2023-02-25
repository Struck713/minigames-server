package com.noah.mg.game.games.dogfight;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameScoreboard;
import org.bukkit.ChatColor;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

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
        return Arrays.asList();
    }

    @Override
    public void update(ScoreboardWrapper wrapper, SlimePlayer player) {

        if (dogfight.getState() == Game.State.PRE_STARTED) {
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
            Map<SlimePlayer, Dogfight.Team> teams = dogfight.getTeams();
            int i = teams.size() + 2;
            for (Map.Entry<SlimePlayer, Dogfight.Team> entry : teams.entrySet()) {
                SlimePlayer playerData = entry.getKey();
                Dogfight.Team team = entry.getValue();
                if (dogfight.getAlive().contains(playerData)) wrapper.setLine(i, team.getColor() + playerData.getName());
                else wrapper.setLine(i, ChatColor.GRAY.toString() + ChatColor.ITALIC + playerData.getName());
                i--;
            }
            wrapper.setBlank(2);
            wrapper.setLine(1, ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL);
        }

        if (dogfight.getState() == Game.State.ENDED) {
            ArrayList<SlimePlayer> players = dogfight.getAlive();
            if (players.isEmpty()) return;
            SlimePlayer lastAlive = players.get(0);
            wrapper.setLine(6, ChatColor.BOLD.toString() + ChatColor.GOLD + " ");
            wrapper.setLine(7, "The game has ended.");
            wrapper.setLine(8, ServerConstants.PRIMARY_COLOR + lastAlive.toBukkit().getName() + ChatColor.WHITE + " won.");
        }

    }

    @Override
    public void team(ScoreboardWrapper wrapper, SlimePlayer playerData) {
        Scoreboard scoreboard = wrapper.getScoreboard();

        String name = playerData.getName();
        Team team = scoreboard.getTeam(name);
        if (team == null) {
            team = scoreboard.registerNewTeam(name);
            team.setPrefix(this.dogfight.getTeams().getOrDefault(playerData, Dogfight.Team.BLUE).getColor().toString());
        }
        if (team.hasEntry(name)) return;

        Team oldTeam = scoreboard.getEntryTeam(name);
        if (oldTeam != null) oldTeam.removeEntry(name);
        team.addEntry(name);
    }
}
