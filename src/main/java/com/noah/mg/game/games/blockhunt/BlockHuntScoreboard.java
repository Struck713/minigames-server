package com.noah.mg.game.games.blockhunt;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameScoreboard;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;
import org.bukkit.ChatColor;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.Arrays;
import java.util.List;

public class BlockHuntScoreboard extends GameScoreboard {

    private static final String HIDERS_TEAM = "Hiders";
    private static final String SEEKERS_TEAM = "Seekers";

    private static final int ROLE_LINE = 8;
    private static final int HIDERS_LINE = 6;
    private static final int SEEKERS_LINE = 5;
    private static final int DISGUISE_LINE = 4;
    private static final int TIME_LINE = 3;

    private final BlockHunt blockHunt;

    public BlockHuntScoreboard(BlockHunt blockHunt) {
        super(blockHunt);
        this.blockHunt = blockHunt;
    }

    @Override
    public List<String> init() {
        return Arrays.asList(
                "Your role is undecided.",
                ScoreboardWrapper.BLANK,
                ScoreboardWrapper.BLANK,
                ScoreboardWrapper.BLANK,
                ScoreboardWrapper.BLANK,
                "The game has not started.",
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, SlimePlayer player) {
        Game.State state = this.blockHunt.getState();
        if (state != Game.State.PRE_STARTED && state != Game.State.STARTED) return;

        BlockHuntRoles<SlimePlayer> roles = this.blockHunt.getRoles();
        wrapper.setLine(ROLE_LINE, describeRole(roles, player));
        wrapper.setLine(HIDERS_LINE, ServerConstants.PRIMARY_COLOR + Lang.number(roles.hiders().size(), "hider") + ChatColor.WHITE + " left");
        wrapper.setLine(SEEKERS_LINE, ServerConstants.PRIMARY_COLOR + Lang.number(roles.seekers().size(), "seeker") + ChatColor.WHITE + " left");
        if (state == Game.State.PRE_STARTED) return;

        wrapper.setLine(DISGUISE_LINE, roles.isHider(player) ? this.describeDisguise(player) : ScoreboardWrapper.BLANK);
        wrapper.setLine(TIME_LINE, this.blockHunt.isHidingPhase()
                ? ChatColor.WHITE + "Seekers released in " + ServerConstants.PRIMARY_COLOR + this.blockHunt.getHidingSecondsLeft() + "s"
                : ChatColor.WHITE + "Game ends in " + ServerConstants.PRIMARY_COLOR + TimeUtil.formatSmall(this.blockHunt.getLobby().getTime() * 1000L));
    }

    @Override
    public void team(ScoreboardWrapper wrapper, SlimePlayer playerData) {
        Scoreboard scoreboard = wrapper.getScoreboard();
        Team team = this.blockHunt.getRoles().isHider(playerData) ? hidersTeam(scoreboard) : seekersTeam(scoreboard);

        String name = playerData.getName();
        if (team.hasEntry(name)) return;

        Team oldTeam = scoreboard.getEntryTeam(name);
        if (oldTeam != null) oldTeam.removeEntry(name);
        team.addEntry(name);
    }

    private static String describeRole(BlockHuntRoles<SlimePlayer> roles, SlimePlayer player) {
        if (roles.isHider(player)) return ChatColor.WHITE + "You are a " + BlockHunt.HIDER_TAG;
        if (roles.isSeeker(player)) return ChatColor.WHITE + "You are a " + BlockHunt.SEEKER_TAG;
        return ChatColor.WHITE + "You are spectating";
    }

    private String describeDisguise(SlimePlayer player) {
        if (this.blockHunt.isSolid(player)) return ChatColor.GREEN + "You are solid";
        if (!this.blockHunt.canSolidifyHere(player)) return ChatColor.RED + "You can't go solid here";
        return ChatColor.YELLOW + "Stand still to go solid";
    }

    private static Team hidersTeam(Scoreboard scoreboard) {
        Team existingTeam = scoreboard.getTeam(HIDERS_TEAM);
        if (existingTeam != null) return existingTeam;

        Team team = scoreboard.registerNewTeam(HIDERS_TEAM);
        team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
        team.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
        // otherwise hiders would see each other as ghosts
        team.setCanSeeFriendlyInvisibles(false);
        return team;
    }

    private static Team seekersTeam(Scoreboard scoreboard) {
        Team existingTeam = scoreboard.getTeam(SEEKERS_TEAM);
        return existingTeam == null ? scoreboard.registerNewTeam(SEEKERS_TEAM) : existingTeam;
    }

}
