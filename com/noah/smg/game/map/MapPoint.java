package com.noah.smg.game.map;

import org.bukkit.Location;
import org.bukkit.World;

public class MapPoint {
    private double x;
    private double y;
    private double z;

    public MapPoint(final double x, final double y, final double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    public Location toLocation(final World world) {
        return new Location(world, this.x, this.y, this.z);
    }
}
