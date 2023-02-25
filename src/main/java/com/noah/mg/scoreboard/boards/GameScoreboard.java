package com.noah.mg.scoreboard.boards;

import com.noah.mg.game.Game;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.scoreboard.ScoreboardType;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

// wrap scoreboard code for games
public abstract class GameScoreboard implements ScoreboardType {

    private Game game;

    public GameScoreboard(Game game) {
        this.game = game;
    }

    @Override
    public String getTitle() {
        return game.getName();
    }

    @Override
    public String getName() {
        return game.getName();
    }

    private static final String PLAYERS = "Players";

    @Override
    public void team(ScoreboardWrapper wrapper, SlimePlayer playerData) {
        Scoreboard scoreboard = wrapper.getScoreboard();

        Team team = scoreboard.getTeam(PLAYERS);
        if (team == null) team = scoreboard.registerNewTeam(PLAYERS);

        String name = playerData.getName();
        if (team.hasEntry(name)) return;

        Team oldTeam = scoreboard.getEntryTeam(name);
        if (oldTeam != null) oldTeam.removeEntry(name);
        team.addEntry(name);
    }

}
