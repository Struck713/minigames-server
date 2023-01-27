package com.noah.smg.scoreboard.boards;

import com.noah.smg.game.Game;
import com.noah.smg.game.kit.Kit;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.player.data.LevelData;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardType;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class GameLobbyScoreboard implements ScoreboardType {

    private Game game;
    private int id;

    public GameLobbyScoreboard(Game game, int id) {
        this.game = game;
        this.id = id;
    }

    @Override
    public void init(ScoreboardWrapper wrapper) {
        wrapper.setLine(1, ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL);
        wrapper.setBlank(2);
        wrapper.setLine(3, this.formatLine("Exp", "Loading.."));
        wrapper.setLine(4, this.formatLine("Level", "Loading.."));
        wrapper.setBlank(5);
        wrapper.setLine(6, this.formatLine("Coins", "Loading.."));
        wrapper.setBlank(7);
        wrapper.setLine(8, this.formatLine("Kit", "None"));
        wrapper.setLine(9, this.formatLine("Map", "None"));
        wrapper.setBlank(10);
        wrapper.setLine(11, this.formatLine("Rank", "Loading.."));
        wrapper.setLine(12, this.formatLine("Name", "Loading.."));
        wrapper.setBlank(13);
        wrapper.setLine(14, ChatColor.GRAY + "Waiting for players...");
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {
        LevelData levelData = player.getLevels();
        Player bukkitPlayer = player.toBukkit();
        wrapper.setLine(12, this.formatLine("Name", bukkitPlayer.getName()));
        wrapper.setLine(11, this.formatLine("Rank", player.getRank().getName()));

        if (this.game.hasKitManager()) {
            KitManager kitManager = this.game.getKitManager();
            Kit kit = kitManager.get(player);
            wrapper.setLine(8, this.formatLine("Kit", (kit == null) ? "None" : kit.getName()));
        } else wrapper.setLine(8, this.formatLine("Kit", "None"));

        wrapper.setLine(6, this.formatLine("Coins", "" + player.getCoins()));

        int level = levelData.getLevel();
        wrapper.setLine(4, this.formatLine("Level", "" + level));
        wrapper.setLine(3, this.formatLine("Exp", "" + LevelData.getTotalExp(level)));
    }

    @Override
    public String getName() {
        return "gameLobby";
    }

    @Override
    public String getTitle() {
        return ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + game.getName() + ChatColor.RESET + " - " + ServerConstants.PRIMARY_COLOR + ChatColor.BOLD + "#" + id;
    }
}
