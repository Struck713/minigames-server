package com.noah.mg.game.games.zombie;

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

public class ZombieSurvivalScoreboard extends GameScoreboard {

    private ZombieSurvival zombieSurvival;
    private PlayerManager playerManager;

    public ZombieSurvivalScoreboard(ZombieSurvival zombieSurvival, PlayerManager playerManager) {
        super(zombieSurvival);
        this.zombieSurvival = zombieSurvival;
        this.playerManager = playerManager;
    }

    @Override
    public List<String> init() {
        return Arrays.asList(
                "Welcome to Zombie Survival!",
                "The game will begin shortly.",
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

        if (this.zombieSurvival.getState() == Game.State.PRE_STARTED) return;

        int gems = this.zombieSurvival.getGems(player);
        wrapper.setTitle(ServerConstants.PRIMARY_COLOR + ChatColor.BOLD + "Wave " + this.zombieSurvival.getWave());

        wrapper.setBlank(4); // clear 4
        wrapper.setLine(3, "You have " + ServerConstants.PRIMARY_COLOR + gems + ChatColor.WHITE + " gems.");
    }

    @Override
    public void team(ScoreboardWrapper wrapper, PlayerData player) {
        Scoreboard scoreboard = wrapper.getScoreboard();

        String teamName = player.getUUID().toString();
        Team team = scoreboard.getTeam(teamName);
        if (team == null) team = scoreboard.registerNewTeam(teamName);

        String name = player.getName();
        team.setSuffix(" " + ChatColor.RESET + ChatColor.GOLD + this.zombieSurvival.getGems(player));
        if (team.hasEntry(name)) return;

        Team oldTeam = scoreboard.getEntryTeam(name);
        if (oldTeam != null) oldTeam.removeEntry(name);
        team.addEntry(name);
    }

}

