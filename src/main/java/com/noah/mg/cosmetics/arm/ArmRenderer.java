package com.noah.mg.cosmetics.arm;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.util.Vector;

public class ArmRenderer {

    public static void drawArm(Arm arm) {
        for (Arm.Segment segment : arm.getSegments()) drawLine(segment.getBase(), segment.getSpan(), segment.getThickness());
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
