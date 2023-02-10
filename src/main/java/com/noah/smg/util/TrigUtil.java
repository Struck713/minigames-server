package com.noah.smg.util;

import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;

public class TrigUtil {

    public static final List<Pair<Double, Double>> CIRCLE_12 = TrigUtil.unitCircle(24);

    public static List<Pair<Double, Double>> unitCircle(int points) {
        List<Pair<Double, Double>> pairs = new ArrayList<>();
        for (int index = 0; index < points; index++) {
            double radians = index * ((2 * Math.PI) / points);
            double x = Math.cos(radians);
            double z = Math.sin(radians);
            pairs.add(Pair.of(x, z));
        }
        return pairs;
    }

}
