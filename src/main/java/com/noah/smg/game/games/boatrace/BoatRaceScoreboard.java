package com.noah.smg.game.games.boatrace;

import com.noah.smg.game.Game;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.scoreboard.boards.GameScoreboard;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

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

        if (this.boatRace.getState() == Game.State.PRESTARTED) return;

        if (this.boatRace.getState() == Game.State.ENDED) {
            UUID uuid = this.boatRace.getWinner();
            wrapper.setBlank(6);
            wrapper.setLine(7, "The game has ended.");

            if (uuid == null) {
                wrapper.setLine(8, "Nobody won.");
                return;
            }

            PlayerData lastAlive = this.playerManager.getByUUID(uuid);
            wrapper.setLine(8, ServerConstants.PRIMARY_COLOR + lastAlive.toBukkit().getName() + ChatColor.WHITE + " won.");
            return;
        }

        List<String> topPlayers = this.boatRace.getTopPlayers();
        for (int i = 0; i < topPlayers.size(); i++) {
            wrapper.setLine(8 - i, ChatColor.GRAY + "#" + (i + 1) + " " + ChatColor.WHITE + topPlayers.get(i));
        }
    }
}

