package com.noah.smg.game.map;

import org.bukkit.Location;
import org.bukkit.World;

public class MapPoint {

    private double x;
    private double y;
    private double z;
    private float pitch;
    private float yaw;

    public MapPoint(double x, double y, double z) {
        this(x, y, z, 0, 0);
    }

    public MapPoint(double x, double y, double z, float pitch, float yaw) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.pitch = pitch;
        this.yaw = yaw;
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

    public float getPitch() {
        return this.pitch;
    }

    public float getYaw() {
        return this.yaw;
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
