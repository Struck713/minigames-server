package com.noah.smg.game;

import com.noah.smg.game.map.Map;
import com.noah.smg.game.payout.Payout;
import com.noah.smg.game.payout.PayoutItem;
import com.noah.smg.game.payout.PayoutType;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.TitleUtil;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.UUID;

public abstract class Game {

    private String name;
    private String shortName;
    private GameState gameState;
    private int maxPlayers;
    private int minPlayers;
    private ArrayList<ConnectedPlayer> players;
    private ArrayList<ConnectedPlayer> alive;
    private ArrayList<ConnectedPlayer> dead;
    private int gameTime;
    private int lobbyTime;
    private Map selectedMap;

    private UUID winner;
    private ScoreboardWrapper gameScoreboard;

    //base methods
    public abstract void load();
    public abstract void start();
    public abstract void update();
    public abstract void stop();

    //events
    public boolean playerHitPlayer(ConnectedPlayer player, ConnectedPlayer attacker) {
        return false;
    }
    public boolean playerMove(final Player player) {
        return false;
    }
    public boolean playerInteractAtBlock(Player player, Block block) { return false; }
    public boolean playerDeath(ConnectedPlayer player, ConnectedPlayer killer) { return false; }

    public void kill(final ConnectedPlayer player, final String reason) {
        final Player bukkitPlayer = player.getPlayer();
        bukkitPlayer.setGameMode(GameMode.SPECTATOR);
        bukkitPlayer.getInventory().clear();
        this.sendGameMessage(ChatColor.WHITE + bukkitPlayer.getName() + " " + ChatColor.GRAY + reason);
        this.alive.remove(player);
        this.dead.add(player);
    }

    public Payout getPayout(final ConnectedPlayer player) {
        final Payout payout = new Payout(player);
        payout.add(new PayoutItem(PayoutType.COIN, 50, "Participation"));
        payout.add(new PayoutItem(PayoutType.EXPERIENCE, 5, "Participation"));
        return payout;
    }

    public void sendGameMessage(String message) {
        message = Lang.get(this.name, message);
        for (final ConnectedPlayer player : this.players) {
            player.getPlayer().sendMessage(message);
        }
    }

    public void sendGameActionBar(final String message) {
        for (final ConnectedPlayer player : this.players) {
            TitleUtil.sendActionBar(player.getPlayer(), message);
        }
    }

    public void sendGameTitle(final String title, final String subtitle) {
        for (final ConnectedPlayer player : this.players) {
            TitleUtil.sendTitle(player.getPlayer(), title, subtitle, 1, 3, 1);
        }
    }

    public String getName() {
        return this.name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getShortName() {
        return this.shortName;
    }

    public void setShortName(final String shortName) {
        this.shortName = shortName;
    }

    public GameState getGameState() {
        return this.gameState;
    }

    public void setGameState(final GameState gameState) {
        this.gameState = gameState;
    }

    public int getMaxPlayers() {
        return this.maxPlayers;
    }

    public void setMaxPlayers(final int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public int getMinPlayers() {
        return this.minPlayers;
    }

    public void setMinPlayers(final int minPlayers) {
        this.minPlayers = minPlayers;
    }

    public ArrayList<ConnectedPlayer> getPlayers() {
        return this.players;
    }

    public void setPlayers(final ArrayList<ConnectedPlayer> players) {
        this.players = players;
    }

    public ArrayList<ConnectedPlayer> getAlive() {
        return this.alive;
    }

    public void setAlive(final ArrayList<ConnectedPlayer> alive) {
        this.alive = alive;
    }

    public ArrayList<ConnectedPlayer> getDead() {
        return this.dead;
    }

    public void setDead(final ArrayList<ConnectedPlayer> dead) {
        this.dead = dead;
    }

    public int getGameTime() {
        return this.gameTime;
    }

    public void setGameTime(final int gameTime) {
        this.gameTime = gameTime;
    }

    public int getLobbyTime() {
        return this.lobbyTime;
    }

    public void setLobbyTime(final int lobbyTime) {
        this.lobbyTime = lobbyTime;
    }

    public Map getSelectedMap() {
        return this.selectedMap;
    }

    public void setSelectedMap(final Map selectedMap) {
        this.selectedMap = selectedMap;
    }

    public ScoreboardWrapper getGameScoreboard() {
        return gameScoreboard;
    }

    public void setGameScoreboard(ScoreboardWrapper gameScoreboard) {
        this.gameScoreboard = gameScoreboard;
    }

    public UUID getWinner() {
        return winner;
    }

    public void setWinner(UUID winner) {
        this.winner = winner;
    }
}
