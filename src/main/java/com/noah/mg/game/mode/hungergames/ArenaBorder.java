package com.noah.mg.game.mode.hungergames;

import com.noah.mg.game.map.MapPoint;

import java.util.Collection;
import java.util.DoubleSummaryStatistics;

/** Where the world border sits and how wide it is as the round goes on. */
public record ArenaBorder(double centreX, double centreZ, double startSize) {

    public static final int SECONDS_BETWEEN_SHRINKS = 300;

    private static final int SHRINK_STEPS = 6;
    private static final double MARGIN = 20;
    private static final double FINAL_SIZE = 20;

    /** A border with every point inside it. */
    public static ArenaBorder around(Collection<MapPoint> points) {
        DoubleSummaryStatistics x = points.stream().mapToDouble(MapPoint::x).summaryStatistics();
        DoubleSummaryStatistics z = points.stream().mapToDouble(MapPoint::z).summaryStatistics();
        double widest = Math.max(x.getMax() - x.getMin(), z.getMax() - z.getMin());
        return new ArenaBorder((x.getMin() + x.getMax()) / 2, (z.getMin() + z.getMax()) / 2, widest + 2 * MARGIN);
    }

    public double sizeAt(int elapsedSeconds) {
        int steps = Math.min(SHRINK_STEPS, elapsedSeconds / SECONDS_BETWEEN_SHRINKS);
        double finalSize = Math.min(FINAL_SIZE, this.startSize);
        return this.startSize - (this.startSize - finalSize) * steps / SHRINK_STEPS;
    }

}
