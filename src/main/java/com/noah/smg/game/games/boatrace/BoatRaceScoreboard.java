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
        this.addBlankSpace();
        this.addBlankSpace();
        this.addLine(ChatColor.WHITE + "The boats will spawn soon!"); //6
    }

    @Override
    public void update(PlayerData player) {

        if (this.boatRace.getGameState() == GameState.PRESTARTED) return;

        if (this.boatRace.getGameState() == GameState.ENDED) {
            UUID uuid = this.boatRace.getWinner();
            this.setLine(5, ChatColor.RED + ChatColor.BOLD.toString() + "");
            this.setLine(6, "The game has ended.");

            if (uuid == null) {
                this.setLine(7, "Nobody won.");
                return;
            }

            PlayerData lastAlive = this.playerManager.getByUUID(uuid);
            this.setLine(7, ServerConstants.PRIMARY_COLOR + lastAlive.toBukkit().getName() + ChatColor.WHITE + " won.");
            return;
        }

        this.setLine(5, ChatColor.GOLD + "#3 " + ChatColor.WHITE + this.boatRace.getPlayerNameInFirst());
        this.setLine(6, ChatColor.GRAY + "#2 " + ChatColor.WHITE + this.boatRace.getPlayerNameInFirst());
        this.setLine(7, ChatColor.YELLOW + "#1 " + ChatColor.WHITE + this.boatRace.getPlayerNameInFirst());
    }
}

