package com.noah.mg.game.mode.murdermystery;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameScoreboard;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;
import org.bukkit.ChatColor;
import org.bukkit.scoreboard.Team;

import java.util.Arrays;
import java.util.List;

public class MurderMysteryScoreboard extends GameScoreboard {

    private MurderMystery murderMystery;

    public MurderMysteryScoreboard(MurderMystery murderMystery) {
        super(murderMystery);
        this.murderMystery = murderMystery;
    }

    @Override
    public List<String> init() {
        return Arrays.asList(
                "The game has not started.",
                ScoreboardWrapper.BLANK,
                "Your role is undecided.",
                ScoreboardWrapper.BLANK,
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, SlimePlayer player) {

        if (this.murderMystery.getState() == Game.State.PRE_STARTED) {
            String role;
            if (this.murderMystery.isMurder(player)) role = MurderMystery.MURDERER_TAG;
            else if (this.murderMystery.isSheriff(player)) role = MurderMystery.SHERIFF_TAG;
            else role = MurderMystery.INNOCENT_TAG;
            wrapper.setLine(4, "Your role is " + role + ChatColor.WHITE + ".");
        }

        if (this.murderMystery.getState() == Game.State.STARTED) {
            if (this.murderMystery.isMurder(player)) wrapper.setLine(3, ChatColor.WHITE + "You have " + ServerConstants.PRIMARY_COLOR + Lang.number(this.murderMystery.getKills(), "kill") + ChatColor.WHITE + ".");
            else wrapper.setLine(3, ChatColor.WHITE + "You have " + ServerConstants.PRIMARY_COLOR + Lang.number(this.murderMystery.getParts(player), "part") + ChatColor.WHITE + ".");
            wrapper.setLine(6, ChatColor.WHITE + "Game ends in " + ServerConstants.PRIMARY_COLOR + TimeUtil.formatSmall(this.murderMystery.getLobby().getTime() * 1000L) + ChatColor.WHITE + ".");
        }

    }

    private static final String HIDDEN_NAME_TAGS = "Players";

    @Override
    public void team(ScoreboardWrapper wrapper, SlimePlayer playerData) {
        wrapper.joinTeam(HIDDEN_NAME_TAGS, playerData.getName(), team -> {
            team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
            team.addEntry(Corpse.NAME);
        });
    }

}
