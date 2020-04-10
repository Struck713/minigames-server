package com.noah.smg.game.games.egghunt;

import com.noah.smg.game.GameState;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.scoreboard.boards.GameScoreboard;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

import java.util.UUID;

public class EggHuntScoreboard extends GameScoreboard {

    private EggHunt eggHunt;
    private PlayerManager playerManager;

    public EggHuntScoreboard(EggHunt eggHunt, PlayerManager playerManager) {
        super(eggHunt);
        this.eggHunt = eggHunt;
        this.playerManager = playerManager;
    }

    @Override
    public void init() {
        this.addLine(ChatColor.YELLOW + "play.smg.com"); //0
        this.addBlankSpace();
        this.addLine(ChatColor.WHITE + "Whoever has the most, wins the game.");
        this.addLine(ChatColor.WHITE + "Run around and collect eggs!");
        this.addBlankSpace();
        this.addLine(ChatColor.WHITE + "The eggs will soon be spawned."); //6
        this.addLine(ChatColor.WHITE + "Nobody has collected any eggs.");
    }

    @Override
    public void update(ConnectedPlayer player) {
        if (eggHunt.getGameState() == GameState.ENDED) {
            this.setLine(5, "The game has ended.");

            UUID highest = eggHunt.getHighestScorer();
            if (highest == null) {
                this.setLine(6, ChatColor.WHITE + "Nobody won.");
                return;
            }
            String name = Bukkit.getPlayer(highest).getName();
            this.setLine(6, ChatColor.YELLOW +  name + ChatColor.WHITE + " won.");
            return;
        }

        int prespawn = eggHunt.getPrespawn();
        if (prespawn > 0) {
            this.setLine(5, ChatColor.WHITE + "The eggs will spawn in " + ChatColor.YELLOW + prespawn + "s");
            return;
        }

        this.setLine(5, ChatColor.WHITE + "The eggs will randomize in " + ChatColor.YELLOW + eggHunt.getRandomize() + "s");

        UUID highest = eggHunt.getHighestScorer();
        if (highest == null) {
            this.setLine(6, ChatColor.WHITE + "Nobody has collected any eggs.");
            return;
        }
        String name = Bukkit.getPlayer(highest).getName();
        this.setLine(6, ChatColor.YELLOW + name + ChatColor.WHITE + " has the highest score.");
    }

}
