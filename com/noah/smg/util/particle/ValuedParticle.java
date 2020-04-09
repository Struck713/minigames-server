package com.noah.smg.util.particle;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;

public class ValuedParticle {
    private Location location;
    private Particle particle;
    private int range;
    private int offsetX;
    private int offsetY;
    private int offsetZ;
    private int speed;
    private int amount;

    public ValuedParticle(final Location location, final Particle particle, final int range) {
        this.amount = 1;
        this.location = location;
        this.particle = particle;
        this.range = range;
    }

    public void play() {
        for (final Player player : this.location.getWorld().getPlayers()) {
            player.spawnParticle(this.particle, this.location, this.amount, (double) this.offsetX, (double) this.offsetY, (double) this.offsetZ, (double) this.speed);
        }
    }

    public Location getLocation() {
        return this.location;
    }

    public void setLocation(final Location location) {
        this.location = location;
    }

    public Particle getParticle() {
        return this.particle;
    }

    public void setParticle(final Particle particle) {
        this.particle = particle;
    }

    public int getRange() {
        return this.range;
    }

    public void setRange(final int range) {
        this.range = range;
    }

    public int getOffsetX() {
        return this.offsetX;
    }

    public void setOffsetX(final int offsetX) {
        this.offsetX = offsetX;
    }

    public int getOffsetY() {
        return this.offsetY;
    }

    public void setOffsetY(final int offsetY) {
        this.offsetY = offsetY;
    }

    public int getOffsetZ() {
        return this.offsetZ;
    }

    public void setOffsetZ(final int offsetZ) {
        this.offsetZ = offsetZ;
    }

    public int getSpeed() {
        return this.speed;
    }

    public void setSpeed(final int speed) {
        this.speed = speed;
    }

    public int getAmount() {
        return this.amount;
    }

    public void setAmount(final int amount) {
        this.amount = amount;
    }
}
