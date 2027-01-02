package com.noah.mg.game;

import com.noah.mg.Hub;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.game.payout.Payout;
import com.noah.mg.game.payout.PayoutBonus;
import com.noah.mg.game.payout.PayoutItem;
import com.noah.mg.game.payout.PayoutType;
import com.noah.mg.listeners.PlayerGameListener;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.scoreboard.boards.GameScoreboard;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.player.PlayerUtil;
import com.noah.mg.util.player.TitleUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@Getter @Setter
public abstract class Game {

    /** A player at or below this height has fallen out of the map. */
    public static final int VOID_HEIGHT = 5;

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

    private ArrayList<SlimePlayer> players;
    private ArrayList<SlimePlayer> alive;
    private ArrayList<SlimePlayer> spectators;
    private Map map;

    private SlimeRank requiredRank = SlimeRank.MEMBER;
    @Accessors(fluent = true) private boolean canDropItems = false;
    @Accessors(fluent = true) private boolean canSwapHands = false;
    @Accessors(fluent = true) private boolean canManageInventory = false;
    @Accessors(fluent = true) private boolean doDamage = false;
    @Accessors(fluent = true) private boolean doSaturation = false;
    private boolean unending = false;

    private boolean soloMode;
    private boolean timeMode;

    /** Null until the round is decided. An empty list means it was decided that nobody won. */
    private List<SlimePlayer> winners;
    private java.util.Map<SlimePlayer, Long> trackedTime;
    private long startTime;

    private GameScoreboard gameScoreboard;
    private KitManager kitManager;

    /**
     * The type a map's data.json is read into. A game whose maps hold more than points returns
     * its own {@link Map} subclass, with a field for each extra entry.
     */
    public Class<? extends Map> getMapClass() { return Map.class; }

    /** Seconds since the round started, counted from the lobby's countdown. Only meaningful in STARTED. */
    public int getElapsedSeconds() { return this.getGameTime() - this.lobby.getTime(); }

    //base methods
    public abstract void load();
    public abstract void start();
    public void preUpdate() {}
    public abstract void update();
    public abstract void stop();

    // The hooks below that return a boolean answer one question: should the Bukkit event be cancelled?
    // True stops what the player did, false lets it happen.

    /**
     * This event is executed when a player leaves mid-game
     * @param data the player who left
     */
    public void leave(SlimePlayer data) {}

    /** @return true to cancel damage dealt by another player */
    public boolean playerDamage(SlimePlayer player, SlimePlayer attacker, double damage) { return !this.doDamage; }

    /** @return true to cancel damage with no attacking player, such as a fall */
    public boolean playerDamage(SlimePlayer player, double damage) { return !this.doDamage; }

    /** @return true to cancel the movement */
    public boolean playerMove(SlimePlayer playerData) { return false; }

    /**
     * Lets a game tell walking from looking around, which {@link #playerMove(SlimePlayer)} cannot.
     * @return true to cancel the movement
     */
    public boolean playerMove(SlimePlayer playerData, Location from, Location to) { return this.playerMove(playerData); }

    /**
     * An alive player swung their main arm, whether or not it hit anything.
     */
    public void playerSwing(SlimePlayer playerData) {}

    /** An alive player selected another hotbar slot. */
    public void playerChangeHeldItem(SlimePlayer playerData) {}

    /** @return true to cancel the interaction with the block */
    public boolean playerInteractAtBlock(SlimePlayer playerData, Block block) { return false; }

    /**
     * Lets a game tell a left-click on a block from a right-click.
     * @return true to cancel the click
     */
    public boolean playerInteractAtBlock(SlimePlayer playerData, PlayerGameListener.ClickType type, Block block) { return this.playerInteractAtBlock(playerData, block); }

    /** @return true to cancel using the held item */
    public boolean playerInteractWithItem(SlimePlayer playerData, PlayerGameListener.ClickType type, ItemStack itemStack) { return false; }

    /** @return true to leave the item on the ground */
    public boolean playerPickupItem(SlimePlayer playerData, Item item) { return !this.canDropItems(); }

    /** @return true to stop the projectile being launched */
    public boolean playerLaunchProjectile(SlimePlayer player, Projectile projectile) { return true; }

    /** @return true to cancel the hit on {@code target} or {@code block}, whichever is not null */
    public boolean playerHitProjectile(SlimePlayer player, Projectile projectile, Entity target, Block block) { return true; }

    /** @return true to cancel damage a player deals to a creature */
    public boolean entityDamage(SlimePlayer player, LivingEntity entity, double damage) { return !this.doDamage; }

    /** @return true to cancel the hit that would kill a creature, keeping it alive */
    public boolean entityDeath(SlimePlayer player, LivingEntity entity) { return !this.doDamage; }

    /** @return true to keep the player in the vehicle */
    public boolean vehicleExit(SlimePlayer playerData) {
        return true;
    }

    public void kill(SlimePlayer player, String reason) {
        if (!this.getAlive().contains(player)) return;

        if (this.isTimeMode()) {
            if (this.trackedTime == null) this.trackedTime = new HashMap<>();
            this.trackedTime.put(player, (System.currentTimeMillis() - this.startTime));
        }

        Player bukkitPlayer = player.toBukkit();
        bukkitPlayer.setGameMode(GameMode.SPECTATOR);
        bukkitPlayer.getInventory().clear();

        if (!this.alive.isEmpty()) bukkitPlayer.teleport(this.alive.get(0).toBukkit());
        if (reason != null) this.sendGameMessage(ChatColor.WHITE + bukkitPlayer.getName() + " " + ChatColor.GRAY + reason);

        this.alive.remove(player);
    }

    /** Teleports every living player to one of the map's spawns. */
    public void teleportAliveToSpawns() {
        List<MapPoint> spawns = SpawnAssignment.assign(
                this.getMap().getPoints(), this.getAlive().size(), RandomUtil.RANDOM, this.getMap().getInformation().getName());
        for (int i = 0; i < this.getAlive().size(); i++) {
            this.getAlive().get(i).teleport(spawns.get(i).toLocation(this.getMap().getWorld()));
        }
    }

    public void setWinners(SlimePlayer... winners) { this.setWinners(Arrays.asList(winners)); }
    public void setWinners(List<SlimePlayer> winners) { this.winners = new ArrayList<>(winners); }
    public void clearWinners() { this.winners = null; }
    public boolean hasDecidedWinners() { return this.winners != null; }

    /** Who wins a round that ends before the game has decided: time ran out, it was stopped or too many left. */
    public List<SlimePlayer> winnersWhenTimeRunsOut() { return new ArrayList<>(this.alive); }

    public String listWinners() {
        if (this.winners == null || this.winners.isEmpty()) return ChatColor.GRAY + "No winner"; // no winners, list is empty or null

        // list the first winner
        String list = ChatColor.WHITE + this.winners.get(0).getName();
        if (this.winners.size() == 2) list += ChatColor.GRAY + " and " + ChatColor.WHITE + this.winners.get(1).getName(); // if it's two, list first and second
        else if (this.winners.size() > 2) list += ChatColor.GRAY + " and " + ChatColor.WHITE + (this.winners.size() - 1) + " others"; // if more than 2, first winner + amount of others

        return list + ChatColor.GRAY + " won!";
    }

    public Payout getPayout(SlimePlayer player) {
        Payout payout = new Payout(player, this.isSoloMode());

        payout.add(new PayoutItem(PayoutType.COIN, 25, "Participation"));
        payout.add(new PayoutItem(PayoutType.EXPERIENCE, 5, "Participation"));

        // "⭐ DOUBLE COINS"
        if (this.isBoosted()) payout.add(new PayoutBonus(PayoutType.COIN, 1, Lang.DOUBLE_COINS));

        // competitive only!
        if (!this.isSoloMode()) {
            if (isWinner(player)) {
                payout.add(new PayoutItem(PayoutType.COIN, 100, "Winning"));
                payout.add(new PayoutItem(PayoutType.EXPERIENCE, 20, "Winning"));
            }

            double multiplier = SlimeRank.getMultiplier(player.getRank());
            if (multiplier > 0) {
                String reason = player.getRank().getPrefix() + ChatColor.WHITE + " rank";
                payout.add(new PayoutBonus(PayoutType.COIN, multiplier, reason));
                payout.add(new PayoutBonus(PayoutType.EXPERIENCE, multiplier, reason));
            }

        }

        if (this.isTimeMode()) {
            long time = this.trackedTime.getOrDefault(player, 0L) / 1000;
            if (time > 0) {
                String reason = "surviving " + Lang.number(time, "second");
                int coins = (int) (time / RandomUtil.random(5, 10));
                int exp = (int) (time / RandomUtil.random(15, 20));
                payout.add(new PayoutItem(PayoutType.COIN, coins, reason));
                payout.add(new PayoutItem(PayoutType.EXPERIENCE, exp, reason));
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
    public boolean isWinner(SlimePlayer player) { return this.winners != null && this.winners.contains(player); }
    public boolean isBoosted() { return this.gameManager.isBoosted(this.gameItem); }

    public void setUnending(boolean unending) { this.unending = unending; this.gameTime = 1; }
    public void setInformation(String... information) { this.setInformation(Arrays.asList(information)); }
    public void setInformation(List<String> information) { this.information = information; }

    public void showInformation(SlimePlayer playerData) {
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
