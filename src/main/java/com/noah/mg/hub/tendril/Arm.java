package com.noah.mg.hub.tendril;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.util.Vector;

@Getter
public class Arm {

    @Getter
    @Setter
    @AllArgsConstructor
    static class Segment {

        private Location base;
        private Vector span;
        private double thickness;

        public void follow(Location target) {
            this.span.copy(target.toVector().subtract(this.base.toVector()).normalize().multiply(this.span.length()));
            this.base = target.clone().subtract(this.span);
        }

    }

    private Location location;
    private Segment[] segments;

    public Arm(Location location, Segment... segments) {
        this.location = location;
        this.segments = segments;
    }

    public void connectSegments() {
        Location clone = this.location.clone();
        for (Segment segment : this.segments) {
            segment.setBase(clone.clone());
            clone.add(segment.getSpan());
        }
    }

    public void follow(Location target) {
        for (int i = (this.segments.length - 1); i >= 0; i--) {
            Segment segment = this.segments[i];
            segment.follow(target);
            target = segment.getBase();
        }
        Vector resolve = this.segments[0].getBase().toVector().subtract(this.location.toVector());
        for (Segment segment : this.segments) segment.base.subtract(resolve);
    }

    public void followIncrementally(Location target, double length) {
        Location tip = this.getTip();
        if (target.toVector().distance(tip.toVector()) > length) {
            Vector change = target.toVector().subtract(tip.toVector()).normalize().multiply(length);
            follow(tip.add(change));
        } else follow(target);
    }

    public Location getTip() {
        Segment lastSegment = this.segments[this.segments.length - 1];
        return lastSegment.getBase().clone().add(lastSegment.getSpan());
    }

    public void draw() {
        for (Segment segment : this.segments) drawLine(segment.getBase(), segment.getSpan(), segment.getThickness());
    }

    private static void drawLine(Location origin, Vector line, double thickness) {
        int segments = (int) (line.length() * 10);
        World world = origin.getWorld();
        for (Location location : getPointsOnLine(origin, line, segments))
            world.spawnParticle(Particle.ELECTRIC_SPARK, location, (int) Math.max(1, thickness * 20), thickness / 2, thickness / 2, thickness / 2, 0.0);
    }

    private static Location[] getPointsOnLine(Location location, Vector line, int segments) {
        Location[] outs = new Location[segments];
        Vector stride = line.clone().multiply(1 / (double)segments);

        Location currentPoint = location.clone();
        for (int i = 0; i < segments; i++) {
            outs[i] = currentPoint.clone();
            currentPoint.add(stride);
        }

        return outs;
    }

}
