package com.noah.mg.hub.parkour;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.world.EntityUtil;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;

import java.util.List;

public class Parkour {

    private ParkourManager parkourManager;
    private String name;
    private List<MapPoint> checkpoints;
    private int prize;
    private int lowBound;

    private ArmorStand header;
    private ArmorStand command;
    private ArmorStand prizeHeader;

    public Parkour(ParkourManager parkourManager, String name, List<MapPoint> checkpoints, int prize, int lowBound) {
        this.parkourManager = parkourManager;
        this.name = name;
        this.prize = prize;
        this.lowBound = lowBound;
        this.checkpoints = checkpoints;

        World world = Bukkit.getWorld(ServerConstants.HUB_WORLD);
        Location location = getSpawn(world);
        this.header = EntityUtil.spawnStand(location, ServerConstants.PRIMARY_COLOR + ChatColor.BOLD + name);
        this.prizeHeader = EntityUtil.spawnStand(location.subtract(0, EntityUtil.DISTANCE_BETWEEN_ARMOR_STANDS, 0), ChatColor.GRAY + "Complete this course for " + ChatColor.WHITE + this.prize + " coins" + ChatColor.GRAY + "!");
        this.command = EntityUtil.spawnStand(location.subtract(0, EntityUtil.DISTANCE_BETWEEN_ARMOR_STANDS, 0), ChatColor.GRAY + "Use " + ChatColor.WHITE + "/parkour join " + name + ChatColor.GRAY + " to join.");
    }

    public void doCheckpoint(SlimePlayer player) {
        Location location = player.toBukkit().getLocation();
        World world = location.getWorld();
        for (int i = 0; i < this.checkpoints.size(); i++) {
            MapPoint checkpoint = this.checkpoints.get(i);
            if (checkpoint.toLocation(world).distanceSquared(location) <= 1) {
                if (i != player.getParkourCheckpoint() + 1) return; // checkpoints only count in order

                if (i == this.checkpoints.size() - 1) {                    
                    player.setParkour(null);
                    player.teleport(ServerConstants.getSpawnLocation());
                    this.parkourManager.complete(player, this);
                    return;
                }

                player.setParkourCheckpoint(i);
                player.sendMessage(Lang.get("Parkour", "Reached %s!", "Checkpoint #" + i));
                SoundUtil.send(player, Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f);
                return;
            }
        }
    }

    public Location getCheckpoint(SlimePlayer player) {
        Location location = player.toBukkit().getLocation();
        World world = location.getWorld();
        int parkourCheckpoint = player.getParkourCheckpoint();
        return this.checkpoints.get(parkourCheckpoint).toLocation(world);
    }

    public String getName() {
        return this.name;
    }

    public int getPrize() {
        return this.prize;
    }

    public int getLowBound() {
        return lowBound;
    }

    public Location getSpawn(World world) {
        return this.checkpoints.get(0).toLocation(world);
    }

    public void destroy() {
        EntityUtil.kill(this.header, this.prizeHeader, this.command);
    }

}
