package com.noah.smg.game.games.gulag;

import com.noah.smg.game.Game;
import com.noah.smg.game.GameState;
import com.noah.smg.game.games.gulag.kits.DefaultKit;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.RandomUtil;
import com.noah.smg.util.player.PlayerUtil;
import com.noah.smg.util.player.TitleUtil;
import com.noah.smg.util.world.Cuboid;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class Gulag extends Game {

    private PlayerDataManager playerManager;

    public Gulag(PlayerDataManager playerManager) {
        this.playerManager = playerManager;

        this.setName("Gulag");
        this.setShortName("GL");
        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(450);
        this.setGameScoreboard(new GulagScoreboard(this));

        this.setKitManager(new KitManager(
                this,
                new DefaultKit()
        ));

    }

    @Override
    public void load() {

    }

    private MapPoint redPoint;
    private MapPoint bluePoint;
    private PlayerData redPlayer;
    private PlayerData bluePlayer;
    private Cuboid spectatorRegion;

    @Override
    public void start() {

        Map map = this.getSelectedMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = map.getData().getPoints();
        this.redPoint = filePoints.get(0);
        this.bluePoint = filePoints.get(1);

        MapPoint lower = filePoints.get(2);
        MapPoint upper = filePoints.get(3);
        this.spectatorRegion = new Cuboid(lower.toLocation(world), upper.toLocation(world));

        for (PlayerData player : getAlive()) {
            player.toBukkit().teleport(this.spectatorRegion.getRandom());
        }

        this.beginningWait = 10;
        this.matchTime = 120;

    }

    private int beginningWait;
    private int matchTime;

    @Override
    public void update() {

        if (this.getAlive().size() <= 1) {
            setGameState(GameState.ENDED);
            return;
        }

        if (this.beginningWait > 0) {
            --this.beginningWait;
            if (beginningWait <= 5) {
                for (PlayerData player : getAlive()) {
                    TitleUtil.sendTitle(player.toBukkit(),
                            ChatColor.RED + "Gulag",
                            ChatColor.WHITE + "Sending players in " + ChatColor.GRAY + beginningWait + ChatColor.WHITE + "..");
                }
            }
            if (this.beginningWait <= 0) this.sendToGulag();
            return;
        }

        sendGameActionBar(ChatColor.WHITE + "The match will end " + ChatColor.GRAY + this.matchTime + "s");
        this.matchTime--;
        if (this.matchTime <= 0) {
            if (RandomUtil.random()) {
                kill(redPlayer, "ran out of time.");
                this.resetGulag(this.redPlayer, this.bluePlayer);
            } else {
                kill(bluePlayer, "ran out of time.");
                this.resetGulag(this.bluePlayer, this.redPlayer);
            }
        }

    }

    @Override
    public void stop() {

    }

    @Override
    public boolean playerHitPlayer(PlayerData player, PlayerData attacker) {
        return !(attacker.equals(this.bluePlayer) || attacker.equals(this.redPlayer));
    }

    @Override
    public boolean playerDeath(PlayerData player, PlayerData killer) {
        this.resetGulag(player, killer);
        return false;
    }

    public void sendToGulag() {
        PlayerData blue = RandomUtil.random(getAlive());
        PlayerData red = RandomUtil.random(getAlive());

        if (blue.equals(red)) {
            this.sendToGulag();
            return;
        }

        Map map = this.getSelectedMap();
        World world = map.getWorld();

        this.bluePlayer = blue;
        this.redPlayer = red;
        blue.toBukkit().teleport(this.bluePoint.toLocation(world));
        red.toBukkit().teleport(this.redPoint.toLocation(world));

        this.getKitManager().activate(this.redPlayer);
        this.getKitManager().activate(this.bluePlayer);

    }

    public void resetGulag(PlayerData player, PlayerData killer) {

        if (player.equals(this.bluePlayer)) killer = this.redPlayer;
        else killer = this.bluePlayer;

        Player bukkitKiller = killer.toBukkit();
        Player bukkitPlayer = player.toBukkit();

        PlayerUtil.clear(bukkitPlayer);
        bukkitPlayer.teleport(this.spectatorRegion.getRandom());
        PlayerUtil.clear(bukkitKiller);
        bukkitKiller.teleport(this.spectatorRegion.getRandom());

        this.bluePlayer = null;
        this.redPlayer = null;
        this.beginningWait = 15;
        this.matchTime = 120;
    }

    public PlayerData getRedPlayer() {
        return redPlayer;
    }

    public PlayerData getBluePlayer() {
        return bluePlayer;
    }
}
