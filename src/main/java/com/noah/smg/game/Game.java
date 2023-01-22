package com.noah.smg.game;

import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.payout.Payout;
import com.noah.smg.game.payout.PayoutItem;
import com.noah.smg.game.payout.PayoutType;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.TitleUtil;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.UUID;

@Getter @Setter
public abstract class Game {

    public enum State {
        LOBBY("Lobby", ChatColor.YELLOW),
        PRESTARTED("Prestarted", ChatColor.BLUE),
        STARTED("Started", ChatColor.GREEN),
        ENDED("Ended", ChatColor.RED),
        STOPPED("Stopped", ChatColor.DARK_RED);

        private String name;
        private ChatColor color;

        private State(final String name, final ChatColor color) {
            this.name = name;
            this.color = color;
        }

        public String getName() {
            return this.name;
        }

        public ChatColor getColor() {
            return this.color;
        }

        public String getDisplayedName() {
            return this.color.toString() + this.name;
        }
    }

    private String name;
    private String shortName;
    private Game.State state;
    private int maxPlayers;
    private int minPlayers;
    private ArrayList<PlayerData> players;
    private ArrayList<PlayerData> alive;
    private ArrayList<PlayerData> dead;
    private int gameTime;
    private int lobbyTime;
    private int pregameTime = 10;
    private Map selectedMap;

    private UUID winner;
    private ScoreboardWrapper gameScoreboard;

    private KitManager kitManager;

    //base methods
    public abstract void load();

    public abstract void start();

    public void preUpdate() {}
    public abstract void update();

    public abstract void stop();

    //events
    public boolean playerHitPlayer(PlayerData playerData, PlayerData attacker) {
        return false;
    }

    public boolean playerTakeDamage(PlayerData playerData) { return false; }

    public boolean playerMove(PlayerData playerData) {
        return false;
    }

    public boolean playerInteractAtBlock(PlayerData playerData, Block block) {
        return false;
    }

    public boolean playerDeath(PlayerData playerData, PlayerData killer) {
        return false;
    }

    public boolean vehicleExit(PlayerData playerData) {
        return true;
    }

    public void kill(final PlayerData player, final String reason) {
        Player bukkitPlayer = player.toBukkit();
        bukkitPlayer.setGameMode(GameMode.SPECTATOR);
        bukkitPlayer.getInventory().clear();

        this.sendGameMessage(ChatColor.WHITE + bukkitPlayer.getName() + " " + ChatColor.GRAY + reason);
        this.alive.remove(player);
        this.dead.add(player);
    }

    public Payout getPayout(final PlayerData player) {
        final Payout payout = new Payout(player);
        payout.add(new PayoutItem(PayoutType.COIN, 50, "Participation"));
        payout.add(new PayoutItem(PayoutType.EXPERIENCE, 5, "Participation"));
        return payout;
    }

    public void sendGameMessage(String message) {
        message = Lang.get(this.name, message);
        for (final PlayerData player : this.players) {
            player.toBukkit().sendMessage(message);
        }
    }

    public void sendGameActionBar(final String message) {
        for (final PlayerData player : this.players) {
            TitleUtil.sendActionBar(player.toBukkit(), message);
        }
    }

    public void sendGameTitle(final String title, final String subtitle) {
        for (final PlayerData player : this.players) {
            TitleUtil.sendTitle(player.toBukkit(), title, subtitle, 1, 3, 1);
        }
    }

    public boolean hasKitManager() { return this.kitManager != null; }

}
