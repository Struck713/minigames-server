package com.noah.smg.game.games.gulag;

import com.noah.smg.game.Game;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.RandomUtil;
import com.noah.smg.util.player.TitleUtil;
import org.bukkit.ChatColor;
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
    }

    @Override
    public void load() {

    }

    private MapPoint redPoint;
    private MapPoint bluePoint;
    private PlayerData redPlayer;
    private PlayerData bluePlayer;
    private List<MapPoint> spectatorPoints;

    @Override
    public void start() {

        Map map = this.getSelectedMap();
        World world = map.getWorld();
        ArrayList<MapPoint> filePoints = map.getData().getPoints();
        this.redPoint = filePoints.get(0);
        this.bluePoint = filePoints.get(1);

        for (int i = 1; i<filePoints.size(); i++) {
            spectatorPoints.add(filePoints.get(i));
        }

        for (PlayerData player : getAlive()) {
            MapPoint rand = RandomUtil.random(spectatorPoints);
            Player bukkitPlayer = player.toBukkit();

            bukkitPlayer.teleport(rand.toLocation(world));
        }

        this.beginningWait = 10;
        this.matchTime = 30;

    }

    private int beginningWait;
    private int matchTime;

    @Override
    public void update() {
        if (this.beginningWait >= 0) {
            --this.beginningWait;
            if (beginningWait <= 5) {
                for (PlayerData player : getAlive()) {
                    TitleUtil.sendTitle(player.toBukkit(),
                            ChatColor.RED + "Gulag",
                            ChatColor.WHITE + "Sending players in " + ChatColor.GRAY + beginningWait + ChatColor.WHITE + "..");
                }
            }
            if (this.beginningWait == 0) {
                this.sendToGulag();
            }
            return;
        }

        sendGameActionBar(ChatColor.WHITE + "The match will end " + ChatColor.GRAY + this.matchTime + "s");
        this.matchTime--;
        if (this.matchTime <= 0) {

            if (RandomUtil.random()) {
                kill(redPlayer, "ran out of time.");
            } else {
                kill(bluePlayer, "ran out of time.");
            }

            this.matchTime = 30;
            this.sendToGulag();
        }

    }

    @Override
    public void stop() {

    }

    @Override
    public boolean playerHitPlayer(PlayerData player, PlayerData attacker) {
        if (isTeam(player) && isTeam(attacker)) {
            return false;
        }
        return true;
    }

    @Override
    public boolean playerDeath(PlayerData player, PlayerData killer) {

        return false;
    }

    public boolean isTeam(PlayerData attacker) {
        return attacker.equals(this.bluePlayer) || attacker.equals(this.redPlayer);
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

    }

}
