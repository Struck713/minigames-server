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

import java.util.Arrays;
import java.util.List;

public class GameLobbyScoreboard implements ScoreboardType {

    private Game game;
    private int id;

    public GameLobbyScoreboard(Game game, int id) {
        this.game = game;
        this.id = id;
    }

    @Override
    public List<String> init() {
        return Arrays.asList(
                ChatColor.GRAY + "Waiting for players...",
                ScoreboardWrapper.BLANK,
                this.formatLine("Name", "Loading.."),
                this.formatLine("Rank", "Loading.."),
                ScoreboardWrapper.BLANK,
                this.formatLine("Map", "None"),
                this.formatLine("Kit", "None"),
                ScoreboardWrapper.BLANK,
                this.formatLine("Coins", "Loading.."),
                ScoreboardWrapper.BLANK,
                this.formatLine("Level", "Loading.."),
                this.formatLine("Exp", "Loading..."),
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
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
