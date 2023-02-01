package com.noah.smg.hub.parkour;

import com.noah.smg.game.map.MapPoint;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.world.EntityUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;

public class Parkour {

    private String name;
    private MapPoint point;
    private int prize;
    private int lowBound;

    private ArmorStand header;
    private ArmorStand command;
    private ArmorStand prizeHeader;

    public Parkour(String name, MapPoint point, int prize, int lowBound) {
        this.name = name;
        this.point = point;
        this.prize = prize;
        this.lowBound = lowBound;

        World world = Bukkit.getWorld(ServerConstants.HUB_WORLD);
        Location location = point.toLocation(world);
        this.header = EntityUtil.spawnStand(location, ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + name);
        this.prizeHeader = EntityUtil.spawnStand(location.subtract(0, EntityUtil.DISTANCE_BETWEEN_ARMOR_STANDS, 0), ChatColor.GRAY + "Complete this course for " + ChatColor.WHITE + this.prize + " coins" + ChatColor.GRAY + "!");
        this.command = EntityUtil.spawnStand(location.subtract(0, EntityUtil.DISTANCE_BETWEEN_ARMOR_STANDS, 0), ChatColor.GRAY + "Use " + ChatColor.WHITE + "/parkour start " + name + ChatColor.GRAY + " to join.");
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

    public Location getLocation(World world) {
        return this.point.toLocation(world);
    }

    public void destroy() {
        EntityUtil.kill(this.header, this.prizeHeader, this.command);
    }

}
