package com.noah.mg.scoreboard.boards;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.game.kit.Kit;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.player.data.LevelData;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.scoreboard.ScoreboardType;
import com.noah.mg.scoreboard.ScoreboardWrapper;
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
                ChatColor.WHITE + "Waiting for players...",
                ScoreboardWrapper.BLANK,
                this.formatLine("Name", "Loading.."),
                this.formatLine("Rank", "Loading.."),
                ScoreboardWrapper.BLANK,
                this.formatLine("Map", "None"),
                this.formatLine("Kit", "None"),
                ScoreboardWrapper.BLANK,
                this.formatLine("Coins", "Loading.."),
                this.formatLine("Crates", "Loading.."),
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
        wrapper.setLine(13, this.formatLine("Name", bukkitPlayer.getName()));
        wrapper.setLine(12, this.formatLine("Rank", player.getRank().getName()));

        if (this.game.hasKitManager()) {
            KitManager kitManager = this.game.getKitManager();
            Kit kit = kitManager.get(player);
            wrapper.setLine(9, this.formatLine("Kit", (kit == null) ? "None" : kit.getName()));
        } else wrapper.setLine(9, this.formatLine("Kit", "None"));

        wrapper.setLine(7, this.formatLine("Coins", player.getCoins()));
        wrapper.setLine(6, this.formatLine("Crates", player.getCrates()));

        int level = levelData.getLevel();
        wrapper.setLine(4, this.formatLine("Level", level));
        wrapper.setLine(3, this.formatLine("Exp", levelData.toString()));
    }

    @Override
    public String getName() {
        return "gameLobby";
    }

    @Override
    public String getTitle() {
        return this.game.getName() + ChatColor.RESET + ChatColor.GRAY + ChatColor.ITALIC + " (#" + this.id + ")";
    }
}
