package com.noah.mg.game.games.hg;

import com.noah.mg.ServerConstants;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameScoreboard;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;

public class HungerGamesScoreboard extends GameScoreboard {

    private HungerGames hungerGames;

    public HungerGamesScoreboard(HungerGames hungerGames) {
        super(hungerGames);
        this.hungerGames = hungerGames;
    }

    @Override
    public List<String> init() {
        return Arrays.asList(
                ChatColor.WHITE + "Welcome to Hunger Games!",
                ScoreboardWrapper.BLANK,
                ChatColor.WHITE + "This game is in " + ServerConstants.PRIMARY_COLOR + "test mode" + ChatColor.WHITE + ".",
                ChatColor.WHITE + "I don't know what else to write.",
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, SlimePlayer player) {
    }
    
}
