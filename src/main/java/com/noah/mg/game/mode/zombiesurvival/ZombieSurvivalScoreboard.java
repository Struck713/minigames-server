package com.noah.mg.game.mode.zombiesurvival;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameScoreboard;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;

public class ZombieSurvivalScoreboard extends GameScoreboard {

    private ZombieSurvival zombieSurvival;

    public ZombieSurvivalScoreboard(ZombieSurvival zombieSurvival) {
        super(zombieSurvival);
        this.zombieSurvival = zombieSurvival;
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
    public void update(ScoreboardWrapper wrapper, SlimePlayer player) {

        if (this.zombieSurvival.getState() == Game.State.PRE_STARTED) return;

        int gems = this.zombieSurvival.getGems(player);
        wrapper.setTitle(ServerConstants.PRIMARY_COLOR + ChatColor.BOLD + "Wave " + this.zombieSurvival.getWave());

        wrapper.setBlank(4); // clear 4
        wrapper.setLine(3, "You have " + ServerConstants.PRIMARY_COLOR + gems + ChatColor.WHITE + " gems.");
    }

    @Override
    public void team(ScoreboardWrapper wrapper, SlimePlayer player) {
        // a team each, as the gems behind the name differ
        wrapper.joinTeam(player.getUUID().toString(), player.getName(), team -> { })
                .setSuffix(" " + ChatColor.RESET + ChatColor.GOLD + this.zombieSurvival.getGems(player));
    }

}
