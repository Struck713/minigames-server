package com.noah.smg.player;

import com.noah.smg.player.manager.level.LevelManager;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.scoreboard.boards.LobbyScoreboard;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.UUID;

public class ConnectedPlayer {

    private UUID uuid;
    private Rank rank;
    private int coins;
    private boolean edit;
    private boolean heal;
    private boolean feed;
    private boolean game;

    private LevelManager levelManager;
    private transient ScoreboardWrapper wrapper;

    public ConnectedPlayer(UUID uuid,
                           Rank rank,
                           int coins,
                           LevelManager levelManager) {
        this.uuid = uuid;
        this.rank = rank;
        this.coins = coins;

        this.edit = false;
        this.game = false;
        this.heal = true;
        this.feed = true;

        this.levelManager = levelManager;

        this.wrapper = new LobbyScoreboard();
        final Player player = this.getPlayer();
        this.wrapper.load(player);
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public Rank getRank() {
        return this.rank;
    }

    public void setRank(final Rank rank) {
        this.rank = rank;
    }

    public int getCoins() {
        return this.coins;
    }

    public void setCoins(final int coins) {
        this.coins = coins;
    }

    public LevelManager getLevelManager() {
        return levelManager;
    }

    public ScoreboardWrapper getScoreboardWrapper() {
        return this.wrapper;
    }

    public void setScoreboardWrapper(final ScoreboardWrapper wrapper) {
        this.wrapper = wrapper;
    }

    public boolean isEdit() {
        return this.edit;
    }

    public void setEdit(final boolean edit) {
        this.edit = edit;
    }

    public boolean isHeal() {
        return this.heal;
    }

    public void setHeal(final boolean heal) {
        this.heal = heal;
    }

    public boolean isFeed() {
        return this.feed;
    }

    public void setFeed(final boolean feed) {
        this.feed = feed;
    }

    public boolean isGame() {
        return this.game;
    }

    public void setGame(final boolean game) {
        this.game = game;
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(this.uuid);
    }

    public String getDisplayName() {
        return getDisplayName(ChatColor.WHITE);
    }

    public String getDisplayName(ChatColor seperator) {
        final Player player = Bukkit.getPlayer(this.uuid);
        final String name = player.getName();
        if (this.rank == Rank.MEMBER) {
            return ChatColor.GRAY + name;
        }
        return this.rank.getPrefix() + seperator.toString() + " " + name;
    }

//    public void sendMessage(String message) {
//        this.getPlayer().sendMessage(message);
//    }

}
