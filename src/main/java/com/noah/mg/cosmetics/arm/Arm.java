package com.noah.mg.cosmetics.arm;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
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

}
