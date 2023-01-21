package com.noah.smg.game.games.boatrace;

import com.noah.smg.game.GameState;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.boards.GameScoreboard;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;

import java.util.UUID;

public class BoatRaceScoreboard extends GameScoreboard {

    private BoatRace boatRace;
    private PlayerDataManager playerManager;

    public BoatRaceScoreboard(BoatRace boatRace, PlayerDataManager playerManager) {
        super(boatRace);
        this.boatRace = boatRace;
        this.playerManager = playerManager;
    }

    @Override
    public void init() {
        this.addLine(ServerConstants.PRIMARY_COLOR + "play.smg.com"); //0
        this.addBlankSpace();
        this.addLine(ChatColor.WHITE + "quick as possible!");
        this.addLine(ChatColor.WHITE + "Get to the finish line as");
        this.addBlankSpace();
        this.addLine(ChatColor.WHITE + "the countdown hits 0!");
        this.addLine(ChatColor.WHITE + "Be ready to race as soon as"); //6
    }

    @Override
    public void update(PlayerData player) {

        if (this.boatRace.getGameState() == GameState.ENDED) {
            UUID uuid = this.boatRace.getWinner();
            this.setLine(5, "The game has ended.");

            if (uuid == null) {
                this.setLine(6, "Nobody won.");
                return;
            }

            PlayerData lastAlive = this.playerManager.getByUUID(uuid);
            this.setLine(6, ServerConstants.PRIMARY_COLOR + lastAlive.toBukkit().getName() + ChatColor.WHITE + " won.");
            return;
        }

        this.setLine(5, "You are on lap " + ServerConstants.PRIMARY_COLOR + this.boatRace.getLaps(player) + ChatColor.WHITE + ".");
        this.setLine(6, ServerConstants.PRIMARY_COLOR + this.boatRace.getPlayerNameInFirst() + ChatColor.WHITE + " is in first!");
    }
}

