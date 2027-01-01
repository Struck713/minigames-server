package com.noah.mg.game.games.blockhunt;

import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * What a seeker's swing hit. The server sees air where a hider's fake block is, so its own
 * hit and click events cannot answer this.
 *
 * @param foundHider the hider that was hit, or null unless the outcome is {@link Outcome#HIDER}
 */
public record SeekerSwing<T>(Outcome outcome, T foundHider) {

    public enum Outcome { HIDER, BLOCK, AIR }

    private record HiderHit<T>(T hider, double distance) {}

    public static <T> SeekerSwing<T> trace(Vector eyePosition,
                                           Vector direction,
                                           double reach,
                                           Map<T, BoundingBox> hiderBoxes,
                                           OptionalDouble nearestBlockDistance) {
        Optional<HiderHit<T>> nearestHider = hiderBoxes.entrySet().stream()
                .map(entry -> new HiderHit<>(entry.getKey(), distanceTo(entry.getValue(), eyePosition, direction, reach)))
                .filter(hit -> hit.distance() <= reach)
                .min(Comparator.comparingDouble(HiderHit::distance));

        double blockDistance = nearestBlockDistance.orElse(Double.POSITIVE_INFINITY);
        if (nearestHider.isPresent() && nearestHider.get().distance() <= blockDistance) {
            return new SeekerSwing<>(Outcome.HIDER, nearestHider.get().hider());
        }
        return new SeekerSwing<>(blockDistance <= reach ? Outcome.BLOCK : Outcome.AIR, null);
    }

    private static double distanceTo(BoundingBox box, Vector eyePosition, Vector direction, double reach) {
        // from inside a box, rayTrace reports where the ray leaves it
        if (box.contains(eyePosition)) return 0;

        RayTraceResult hit = box.rayTrace(eyePosition, direction, reach);
        return hit == null ? Double.POSITIVE_INFINITY : hit.getHitPosition().distance(eyePosition);
    }

}
