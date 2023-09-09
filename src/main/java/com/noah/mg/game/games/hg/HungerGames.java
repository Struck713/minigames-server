package com.noah.mg.game.games.hg;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.PlayerInventory;

import com.noah.mg.game.Game;
import com.noah.mg.game.games.hg.loot.LootTable;
import com.noah.mg.game.games.tnttag.kit.DefaultKit;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.SoundUtil;

public class HungerGames extends Game {

    private int gracePeriod;

    @Override
    public void load() {
        this.setName("Hunger Games");
        this.setShortName("HG");
        this.setInformation(
                "Survive, Scavenge, Conquer!",
                "Fight for victory in an ever-shrinking arena, form alliances, and emerge as the ultimate survivor."
        );

        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(2100); // 35 min

        this.setGameScoreboard(new HungerGamesScoreboard(this));
        this.setKitManager(new KitManager(
                this,
                new DefaultKit()
        ));
    }

    @Override
    public void start() {
        Map map = this.getMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = new ArrayList(map.getPoints());

        for (SlimePlayer player : this.getAlive()) {
            MapPoint point = RandomUtil.random(filePoints);
            player.toBukkit().teleport(point.toLocation(world));
            filePoints.remove(point);
        }

        this.gracePeriod = 60;

        // setup some defaults
        refillChests();
    }

    @Override
    public void preUpdate() {
        this.sendGameMessage("The grace period will end in " + ChatColor.WHITE + Lang.number(gracePeriod, "second") + ChatColor.GRAY + ".");
    }

    @Override
    public void update() {
        /*
         * update:
         * - shrink world border every 5 minutes
         * - refill chests every 10 minutes
         * 
         */
        if (this.getGameTime() % 600 == 0) refillChests();
        if (isGracePeriod()) gracePeriod--;
    }

    @Override
    public void stop() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'stop'");
    }

    public void refillChests() {
        Map map = this.getMap();
        World world = map.getWorld();
        List<MapPoint> chests = map.getPoints("chests");
        for (MapPoint chestPoint : chests) {
            Location location = chestPoint.toLocation(world);
            Block block = location.getBlock();
            if (block == null || block.getType() != Material.CHEST) continue;

            Chest chest = (Chest) block.getState();
            Inventory inventory = chest.getInventory();
            for (int i = 0; i < RandomUtil.random(3, 7); i++) {
                inventory.setItem(
                    RandomUtil.random(0, 26), 
                    LootTable.BASIC.random()
                );
            }
        }
    }

    @Override
    public boolean playerDamage(SlimePlayer player, SlimePlayer attacker, double damage) {
        return !isGracePeriod();
    }

    public boolean isGracePeriod() {
        return gracePeriod > 0;
    }

}
