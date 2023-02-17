package com.noah.mg.game.games.boatrace;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameScoreboard;
import com.noah.mg.util.Lang;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class BoatRaceScoreboard extends GameScoreboard {

    private BoatRace boatRace;
    private PlayerManager playerManager;

    public BoatRaceScoreboard(BoatRace boatRace, PlayerManager playerManager) {
        super(boatRace);
        this.boatRace = boatRace;
        this.playerManager = playerManager;
    }

    @Override
    public List<String> init() {
        return Arrays.asList(
                ChatColor.WHITE + "The boats will spawn soon!",
                ScoreboardWrapper.BLANK,
                ScoreboardWrapper.BLANK,
                ScoreboardWrapper.BLANK,
                ChatColor.WHITE + "Get to the finish line as",
                ChatColor.WHITE + "quick as possible!",
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

        if (this.boatRace.getState() == Game.State.PRE_STARTED) return;

        if (this.boatRace.getState() == Game.State.ENDED) {
            List<PlayerData> winner = this.boatRace.getWinners();
            wrapper.setBlank(6);
            wrapper.setLine(7, "The game has ended.");

            if (winner == null) {
                wrapper.setLine(8, "Nobody won.");
                return;
            }

            wrapper.setLine(8, ServerConstants.PRIMARY_COLOR + Lang.number(winner.size(), "player") + ChatColor.WHITE + " won.");
            return;
        }

        List<String> topPlayers = this.boatRace.getTopPlayers();
        for (int i = 0; i < topPlayers.size(); i++) {
            wrapper.setLine(8 - i, ChatColor.GRAY + "#" + (i + 1) + " " + ChatColor.WHITE + topPlayers.get(i));
        }
    }
}

