package com.noah.smg.game.games.boatrace;

import com.noah.smg.game.Game;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.scoreboard.boards.GameScoreboard;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;

import java.util.List;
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
    public void init(ScoreboardWrapper wrapper) {
        wrapper.addLine(ServerConstants.PRIMARY_COLOR + "play.smg.com"); //0
        wrapper.addBlankSpace();
        wrapper.addLine(ChatColor.WHITE + "quick as possible!");
        wrapper.addLine(ChatColor.WHITE + "Get to the finish line as");
        wrapper.addBlankSpace();
        wrapper.addBlankSpace();
        wrapper.addBlankSpace();
        wrapper.addLine(ChatColor.WHITE + "The boats will spawn soon!"); //6
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

        if (this.boatRace.getState() == Game.State.PRESTARTED) return;

        if (this.boatRace.getState() == Game.State.ENDED) {
            UUID uuid = this.boatRace.getWinner();
            wrapper.setLine(5, ChatColor.RED + ChatColor.BOLD.toString() + "");
            wrapper.setLine(6, "The game has ended.");

            if (uuid == null) {
                wrapper.setLine(7, "Nobody won.");
                return;
            }

            PlayerData lastAlive = this.playerManager.getByUUID(uuid);
            wrapper.setLine(7, ServerConstants.PRIMARY_COLOR + lastAlive.toBukkit().getName() + ChatColor.WHITE + " won.");
            return;
        }

        List<String> topPlayers = this.boatRace.getTopPlayers();
        for (int i = 0; i < topPlayers.size(); i++) {
            wrapper.setLine(7 - i, ChatColor.GRAY + "#" + (i + 1) + " " + ChatColor.WHITE + topPlayers.get(i));
        }
    }
}

