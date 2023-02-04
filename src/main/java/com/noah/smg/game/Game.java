package com.noah.smg.game;

import com.noah.smg.Hub;
import com.noah.smg.game.games.Limbo;
import com.noah.smg.game.games.boatrace.BoatRace;
import com.noah.smg.game.games.dogfight.Dogfight;
import com.noah.smg.game.games.tnttag.TNTTag;
import com.noah.smg.game.games.zombie.ZombieSurvival;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.payout.Payout;
import com.noah.smg.game.payout.PayoutItem;
import com.noah.smg.game.payout.PayoutType;
import com.noah.smg.hub.GameItems;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.boards.GameScoreboard;
import com.noah.smg.util.Lang;
import com.noah.smg.util.player.PlayerUtil;
import com.noah.smg.util.player.TitleUtil;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Getter @Setter
public abstract class Game {

    public static Game newInstance(String name, PlayerManager playerDataManager) {
        switch (name) {
            case "TNT Tag": return new TNTTag(playerDataManager);
            case "Boat Race": return new BoatRace(playerDataManager);
            case "Dogfight": return new Dogfight(playerDataManager);
            case "Zombie Survival": return new ZombieSurvival();
            case "Limbo": return new Limbo();
            default: return null;
        }
    }

    public enum State {
        LOBBY("Lobby", ChatColor.YELLOW),
        PRESTARTED("Prestarted", ChatColor.BLUE),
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
    private GameLobby lobby;

    private String name;
    private String shortName;
    private List<String> information;
    private Game.State state;
    private int maxPlayers;
    private int minPlayers;
    private int gameTime;
    private int lobbyTime;
    private int pregameTime = 10;

    private ArrayList<PlayerData> players;
    private ArrayList<PlayerData> alive;
    private ArrayList<PlayerData> dead;
    private Map selectedMap;

    private boolean canDropItems = false;

    private PlayerData winner;
    private GameScoreboard gameScoreboard;

    private KitManager kitManager;

    //base methods
    public abstract void load();

    public abstract void start();

    public void preUpdate() {}
    public abstract void update();

    public abstract void stop();

    /**
     * This event is called when a player takes damage
     *
     * @param player The player who got attacked
     * @param attacker The attacker
     * @return True to cancel the event, false to not
     */
    public boolean playerDamage(PlayerData player, PlayerData attacker) {
        return false;
    }

    public boolean playerDamage(PlayerData player) {
        return true;
    }

    public boolean playerMove(PlayerData playerData) {
        return false;
    }

    public boolean playerInteractAtBlock(PlayerData playerData, Block block) {
        return false;
    }

    public boolean playerInteractWithItem(PlayerData playerData, GameListener.ClickType type, ItemStack itemStack) {
        return false;
    }

    public boolean playerDeath(PlayerData playerData, PlayerData killer) {
        return false;
    }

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
        if (isWinner(player)) {
            payout.add(new PayoutItem(PayoutType.COIN, 100, "Winning"));
            payout.add(new PayoutItem(PayoutType.EXPERIENCE, 20, "Winning"));
        }

        payout.add(new PayoutItem(PayoutType.COIN, 50, "Participation"));
        payout.add(new PayoutItem(PayoutType.EXPERIENCE, 5, "Participation"));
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
