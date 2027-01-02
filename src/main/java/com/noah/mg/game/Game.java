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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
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

    private final GameSettings settings;
    @Setter(AccessLevel.NONE) private Round round;

    private ArrayList<SlimePlayer> players;

    private GameScoreboard gameScoreboard;
    private KitManager kitManager;

    protected Game(GameSettings settings) {
        this.settings = settings;
        this.round = new Round(settings);
    }

    /** Drops everything about the last round. */
    void startNewRound() { this.round = new Round(this.settings); }

    public int getMinPlayers() { return this.settings.minPlayers(); }
    public int getMaxPlayers() { return this.settings.maxPlayers(); }
    public int getGameTime() { return this.settings.gameDurationSeconds(); }
    public int getLobbyTime() { return this.settings.lobbyDurationSeconds(); }
    public int getPregameTime() { return this.settings.pregameDurationSeconds(); }
    public SlimeRank getRequiredRank() { return this.settings.requiredRank(); }
    public boolean isUnending() { return this.settings.unending(); }
    public boolean canDropItems() { return this.settings.canDropItems(); }
    public boolean canSwapHands() { return this.settings.canSwapHands(); }
    public boolean canManageInventory() { return this.settings.canManageInventory(); }
    public boolean doDamage() { return this.settings.doDamage(); }
    public boolean doSaturation() { return this.settings.doSaturation(); }

    public ArrayList<SlimePlayer> getAlive() { return this.round.getAlive(); }
    public ArrayList<SlimePlayer> getSpectators() { return this.round.getSpectators(); }
    public Map getMap() { return this.round.getMap(); }
    public List<SlimePlayer> getWinners() { return this.round.getWinners(); }
    public java.util.Map<SlimePlayer, Long> getTrackedTime() { return this.round.getTrackedTime(); }
    public long getStartTime() { return this.round.getStartTime(); }
    public boolean isSoloMode() { return this.round.isSoloMode(); }
    public boolean isTimeMode() { return this.round.isTimeMode(); }
    public void setTimeMode(boolean timeMode) { this.round.setTimeMode(timeMode); }

    /**
     * The type a map's data.json is read into. A game whose maps hold more than points returns
     * its own {@link Map} subclass, with a field for each extra entry.
     */
    public Class<? extends Map> getMapClass() { return Map.class; }

    /** Seconds since the round started, counted from the lobby's countdown. Only meaningful in STARTED. */
    public int getElapsedSeconds() { return this.getGameTime() - this.lobby.getTime(); }

    /** The least number of points of each group a map needs. Maps with fewer are not offered. */
    public java.util.Map<String, Integer> getRequiredPoints() { return java.util.Map.of("spawns", 1); }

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
    public boolean playerDamage(SlimePlayer player, SlimePlayer attacker, double damage) { return !this.doDamage(); }

    /** @return true to cancel damage with no attacking player, such as a fall */
    public boolean playerDamage(SlimePlayer player, double damage) { return !this.doDamage(); }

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
    public boolean entityDamage(SlimePlayer player, LivingEntity entity, double damage) { return !this.doDamage(); }

    /** @return true to cancel the hit that would kill a creature, keeping it alive */
    public boolean entityDeath(SlimePlayer player, LivingEntity entity) { return !this.doDamage(); }

    /** @return true to keep the player in the vehicle */
    public boolean vehicleExit(SlimePlayer playerData) {
        return true;
    }

    public void kill(SlimePlayer player, String reason) {
        if (!this.getAlive().contains(player)) return;

        if (this.isTimeMode()) this.getTrackedTime().put(player, System.currentTimeMillis() - this.getStartTime());

        Player bukkitPlayer = player.toBukkit();
        bukkitPlayer.setGameMode(GameMode.SPECTATOR);
        bukkitPlayer.getInventory().clear();

        if (!this.getAlive().isEmpty()) bukkitPlayer.teleport(this.getAlive().get(0).toBukkit());
        if (reason != null) this.sendGameMessage(ChatColor.WHITE + bukkitPlayer.getName() + " " + ChatColor.GRAY + reason);

        this.getAlive().remove(player);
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
    public void setWinners(List<SlimePlayer> winners) { this.round.setWinners(new ArrayList<>(winners)); }
    public boolean hasDecidedWinners() { return this.getWinners() != null; }

    /** Who wins a round that ends before the game has decided: time ran out, it was stopped or too many left. */
    public List<SlimePlayer> winnersWhenTimeRunsOut() { return new ArrayList<>(this.getAlive()); }

    public String listWinners() {
        List<SlimePlayer> winners = this.getWinners();
        if (winners == null || winners.isEmpty()) return ChatColor.GRAY + "No winner"; // no winners, list is empty or null

        // list the first winner
        String list = ChatColor.WHITE + winners.get(0).getName();
        if (winners.size() == 2) list += ChatColor.GRAY + " and " + ChatColor.WHITE + winners.get(1).getName(); // if it's two, list first and second
        else if (winners.size() > 2) list += ChatColor.GRAY + " and " + ChatColor.WHITE + (winners.size() - 1) + " others"; // if more than 2, first winner + amount of others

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
            long time = this.getTrackedTime().getOrDefault(player, 0L) / 1000;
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
    public boolean isWinner(SlimePlayer player) { return this.hasDecidedWinners() && this.getWinners().contains(player); }
    public boolean isBoosted() { return this.gameManager.isBoosted(this.gameItem); }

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
