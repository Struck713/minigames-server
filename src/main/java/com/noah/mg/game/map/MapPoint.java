package com.noah.mg.game.map;

import org.bukkit.Location;
import org.bukkit.World;

public record MapPoint(double x, double y, double z, float yaw, float pitch) {

    public MapPoint(double x, double y, double z) {
        this(x, y, z, 0, 0);
    }

    public static MapPoint fromLocation(final Location location) {
        return new MapPoint(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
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
            return new Location(world, this.x, world.getHighestBlockYAt((int)x, (int)z), this.z, this.yaw, this.pitch);
        }
        return new Location(world, this.x, this.y, this.z, this.yaw, this.pitch);
    }

}
