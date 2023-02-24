package com.noah.mg.game.games.murder;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameScoreboard;
import org.bukkit.ChatColor;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.Arrays;
import java.util.List;

public class MurderMysteryScoreboard extends GameScoreboard {

    private MurderMystery murderMystery;
    private PlayerManager playerManager;

    public MurderMysteryScoreboard(MurderMystery murderMystery, PlayerManager playerManager) {
        super(murderMystery);
        this.murderMystery = murderMystery;
        this.playerManager = playerManager;
    }

    @Override
    public List<String> init() {
        return Arrays.asList(
                "Your role is undecided.",
                ScoreboardWrapper.BLANK,
                ScoreboardWrapper.BLANK,
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

        if (this.murderMystery.getState() == Game.State.PRE_STARTED) wrapper.setLine(5, "Your role is " + ChatColor.GREEN + "Innocent" + ChatColor.WHITE + ".");

    }

    public static final String SHOW_NAME_TAGS = "Players";

    @Override
    public void team(ScoreboardWrapper wrapper, PlayerData playerData) {
        Scoreboard scoreboard = wrapper.getScoreboard();

        Team team = scoreboard.getTeam(SHOW_NAME_TAGS);
        if (team == null) {
            team = scoreboard.registerNewTeam(SHOW_NAME_TAGS);
            team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
            team.addEntry("DEAD");
        }

        String name = playerData.getName();
        if (team.hasEntry(name)) return;

        Team oldTeam = scoreboard.getEntryTeam(name);
        if (oldTeam != null) oldTeam.removeEntry(name);
        team.addEntry(name);
    }
}

