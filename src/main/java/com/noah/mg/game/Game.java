package com.noah.mg.game;

import com.noah.mg.Hub;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.payout.Payout;
import com.noah.mg.game.payout.PayoutItem;
import com.noah.mg.game.payout.PayoutMultiplier;
import com.noah.mg.game.payout.PayoutType;
import com.noah.mg.listeners.PlayerGameListener;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.scoreboard.boards.GameScoreboard;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.PlayerUtil;
import com.noah.mg.util.player.TitleUtil;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter @Setter
public abstract class Game {

    public enum State {
        LOBBY("Lobby", ChatColor.YELLOW),
        PRE_STARTED("Prestarted", ChatColor.BLUE),
        STARTED("Started", ChatColor.GREEN),
        ENDED("Ended", ChatColor.RED),
        STOPPED("Stopped", ChatColor.DARK_RED);

        private String name;
        private ChatColor color;

        State(String name, ChatColor color) {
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

    // some references
    private Hub plugin;
    private PlayerManager playerManager;
    private GameManager gameManager;
    private GameLobby lobby;
    private GameItems gameItem;

    private String name;
    private String shortName;
    private List<String> information;
    private Game.State state;
    private int maxPlayers;
    private int minPlayers;
    private int gameTime;
    private int lobbyTime;
    private int pregameTime = 10;

    private boolean unending;
    private boolean competitive;

    private ArrayList<PlayerData> players;
    private ArrayList<PlayerData> alive;
    private ArrayList<PlayerData> dead;
    private Map selectedMap;

    private Ranks requiredRank = Ranks.MEMBER;
    private boolean canDropItems = false;
    private boolean canSwapHands = false;

    private PlayerData winner;
    private GameScoreboard gameScoreboard;

    private KitManager kitManager;

    //base methods
    public abstract void load();

    public abstract void start();

    public void preUpdate() {}
    public abstract void update();

    public abstract void stop();

    public boolean playerDamage(PlayerData player, PlayerData attacker) { return false; }
    public boolean playerDamage(PlayerData player) { return true; }
    public boolean playerDeath(PlayerData playerData, PlayerData killer) { return false; }
    public boolean playerMove(PlayerData playerData) { return false; }

    public boolean playerInteractAtBlock(PlayerData playerData, Block block) { return false; }
    public boolean playerInteractWithItem(PlayerData playerData, PlayerGameListener.ClickType type, ItemStack itemStack) { return false; }

    public boolean playerLaunchProjectile(PlayerData player, Projectile projectile) { return true; }
    public boolean playerHitProjectile(PlayerData player, Projectile projectile, Entity target, Block block) { return true; }

    public boolean vehicleExit(PlayerData playerData) {
        return true;
    }

    public void kill(PlayerData player, String reason) {
        if (!this.getAlive().contains(player)) return;

        Player bukkitPlayer = player.toBukkit();
        bukkitPlayer.setGameMode(GameMode.SPECTATOR);
        bukkitPlayer.getInventory().clear();

        if (!this.alive.isEmpty()) bukkitPlayer.teleport(this.alive.get(0).toBukkit());
        if (reason != null) this.sendGameMessage(ChatColor.WHITE + bukkitPlayer.getName() + " " + ChatColor.GRAY + reason);

        this.alive.remove(player);
        this.dead.add(player);
    }

    public Payout getPayout(PlayerData player) {
        Payout payout = new Payout(player);

        payout.add(new PayoutItem(PayoutType.COIN, 25, "Participation"));
        payout.add(new PayoutItem(PayoutType.EXPERIENCE, 5, "Participation"));

        // "⭐ DOUBLE COINS"
        if (this.isBoosted()) {
            payout.add(new PayoutMultiplier(PayoutType.COIN, 2, Lang.DOUBLE_COINS));
        }

        // competitive only!
        if (this.isCompetitive()) {
            if (isWinner(player)) {
                payout.add(new PayoutItem(PayoutType.COIN, 100, "Winning"));
                payout.add(new PayoutItem(PayoutType.EXPERIENCE, 20, "Winning"));
            }

            double multiplier = Ranks.getMultiplier(player.getRank());
            if (multiplier > 0) {
                String reason = player.getRank().getPrefix() + ChatColor.WHITE + " rank";
                payout.add(new PayoutMultiplier(PayoutType.COIN, multiplier, reason));
                payout.add(new PayoutMultiplier(PayoutType.EXPERIENCE, multiplier, reason));
            }
        }

        return payout;
    }

    public void sendGameMessage(String message) {
        this.players.forEach(player -> player.toBukkit().sendMessage(Lang.get(this.name, message)));
    }

    public void sendGameActionBar(String message) {
        this.players.forEach(data -> TitleUtil.sendActionBar(data.toBukkit(), message));
    }

    public void sendGameTitle(String title, String subtitle) {
        this.players.forEach(data -> TitleUtil.sendTitle(data.toBukkit(), title, subtitle, 1, 3, 1));
    }

    public boolean hasKitManager() { return this.kitManager != null; }
    public boolean isWinner(PlayerData player) { return player.equals(this.winner); }
    public boolean isBoosted() { return this.gameManager.isBoosted(this.gameItem); }
    public boolean isCompetitive() { return this.competitive; }

    public void setInformation(String... information) {
        this.information = Arrays.asList(information);
    }

    public void showInformation(PlayerData playerData) {
        Player player = playerData.toBukkit();
        PlayerUtil.clearChat(player);
        player.sendMessage(
                Lang.DIVIDER,
                ChatColor.GREEN.toString() + ChatColor.BOLD + this.name,
                GameItems.from(this.name).getDescription(),
                " ",
                this.getInformation(),
                " ",
                Lang.DIVIDER);
    }

    public String getInformation() {
        if (this.information == null || this.information.isEmpty()) return "There is no information for this game.";
        return ChatColor.GRAY + StringUtils.join(this.information, "\n" + ChatColor.GRAY);
    }
}
