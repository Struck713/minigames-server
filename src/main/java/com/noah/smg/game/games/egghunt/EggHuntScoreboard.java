package com.noah.smg.game.games.egghunt;

import com.noah.smg.game.GameState;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.PlayerManager;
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
        this.addLine(ChatColor.WHITE + "3. " + ChatColor.YELLOW + "None" + ChatColor.WHITE + " - " + ChatColor.YELLOW + "0");
        this.addLine(ChatColor.WHITE + "2. " + ChatColor.YELLOW + "None" + ChatColor.WHITE + " - " + ChatColor.YELLOW + "0");
        this.addLine(ChatColor.WHITE + "1. " + ChatColor.YELLOW + "None" + ChatColor.WHITE + " - " + ChatColor.YELLOW + "0");
    }

    @Override
    public void update(ConnectedPlayer player) {
        if (eggHunt.getGameState() == GameState.ENDED) {
            this.setLine(5, ChatColor.BLUE + ChatColor.BOLD.toString() + " ");
            this.setLine(6, ChatColor.RED + ChatColor.BOLD.toString() +  " ");
            this.setLine(7, "The game has ended.");

            UUID winner = eggHunt.getWinner();
            if (winner == null) {
                this.setLine(8, ChatColor.WHITE + "Nobody won.");
                return;
            }
            String name = Bukkit.getPlayer(winner).getName();
            this.setLine(8, ChatColor.YELLOW +  name + ChatColor.WHITE + " won.");
            return;
        }

        int prespawn = eggHunt.getPrespawn();
        if (prespawn > 0) {
            this.setLine(5, ChatColor.WHITE + "The eggs will spawn in " + ChatColor.YELLOW + prespawn + "s");
            return;
        }

        this.setLine(5, ChatColor.WHITE + "The eggs will randomize in " + ChatColor.YELLOW + eggHunt.getRandomize() + "s");

        UUID[] highests = eggHunt.getHighestScorers();
        for (int i = 0; i<highests.length; i++) {
            UUID highest = highests[i];

            int score = eggHunt.getFoundEggs().getOrDefault(highest, 0);
            int index = 8 - i;
            int scorePosition = i + 1;

            if (highest == null) {
                this.setLine(index, ChatColor.WHITE.toString() + scorePosition + ". " + ChatColor.YELLOW + "None" + ChatColor.WHITE + " - " + ChatColor.YELLOW + "0");
                return;
            }

            String name = Bukkit.getPlayer(highest).getName();
            this.setLine(index, ChatColor.WHITE.toString() + scorePosition + ". " + ChatColor.YELLOW + name + ChatColor.WHITE + " - " + ChatColor.YELLOW + score);
        }
    }

}
