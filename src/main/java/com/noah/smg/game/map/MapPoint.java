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
        return toLocation(world, false);
    }

    /**
     *
     * Change the map point into a location
     *
     * @param world the world
     * @param highestY ignore the given y, get the highest y at this x and z
     * @return
     */
    public Location toLocation(final World world, boolean highestY) {
        if (highestY) {
            return new Location(world, this.x, world.getHighestBlockYAt((int)x, (int)z), this.z);
        }
        return new Location(world, this.x, this.y, this.z);
    }

}
