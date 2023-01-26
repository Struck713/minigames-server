package com.noah.smg.scoreboard.boards;

import com.noah.smg.game.Game;
import com.noah.smg.game.kit.Kit;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class GameLobbyScoreboard extends ScoreboardWrapper {

    private Game game;
    private int id;

    public GameLobbyScoreboard(Game game, int id) {
        super("gameLobby", ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + game.getName() + ChatColor.RESET + " - " + ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + "#" + id);
        this.game = game;
        this.id = id;
    }

    @Override
    public void init() {
        this.addLine(ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL);
        this.addBlankSpace();
        this.addLine("Exp: " + ServerConstants.PRIMARY_COLOR + "0");
        this.addLine("Level: " + ServerConstants.PRIMARY_COLOR + "0");
        this.addBlankSpace();
        this.addLine("Coins: " + ServerConstants.PRIMARY_COLOR + "0");
        this.addBlankSpace();
        this.addLine("Kit: " + ServerConstants.PRIMARY_COLOR + "Kit");
        this.addLine("Map: " + ServerConstants.PRIMARY_COLOR + "None");
        this.addBlankSpace();
        this.addLine("Rank: " + ServerConstants.PRIMARY_COLOR + "Member");
        this.addLine("Name: " + ServerConstants.PRIMARY_COLOR + "Name");
        this.addBlankSpace();
        this.addLine(ChatColor.GRAY + "Waiting for players...");
    }

    @Override
    public void update(PlayerData player) {
        LevelData levelData = player.getLevels();
        Player bukkitPlayer = player.toBukkit();
        this.setLine(11, this.formatLine("Name", bukkitPlayer.getName()));
        this.setLine(10, this.formatLine("Rank", player.getRank().getName()));

        if (this.game.hasKitManager()) {
            KitManager kitManager = this.game.getKitManager();
            Kit kit = kitManager.get(player);
            this.setLine(7, this.formatLine("Kit", (kit == null) ? "None" : kit.getName()));
        } else this.setLine(7, this.formatLine("Kit", "None"));

        this.setLine(5, this.formatLine("Coins", "" + player.getCoins()));

        int level = levelData.getLevel();
        this.setLine(3, this.formatLine("Level", "" + level));
        this.setLine(2, this.formatLine("Exp", "" + LevelData.getTotalExp(level)));
    }
}
