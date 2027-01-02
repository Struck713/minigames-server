package com.noah.mg.util;

import org.bukkit.util.Vector;

import java.util.List;
import java.util.stream.IntStream;

public class TrigUtil {

    /** Evenly spaced points on a flat circle of radius 1, starting at positive x. */
    public static List<Vector> unitCircle(int points) {
        return IntStream.range(0, points)
                .mapToDouble(index -> index * 2 * Math.PI / points)
                .mapToObj(radians -> new Vector(Math.cos(radians), 0, Math.sin(radians)))
                .toList();
    }

}
