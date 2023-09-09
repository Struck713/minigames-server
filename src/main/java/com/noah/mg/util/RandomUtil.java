package com.noah.mg.util;

import java.util.AbstractMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Stream;

import org.bukkit.Location;

import com.noah.mg.game.map.MapPoint;

public class RandomUtil {

    public static final Random RANDOM = new Random();

    public static MapPoint random(final MapPoint a, final MapPoint b) {
        final double aX = a.getX();
        final double aY = a.getY();
        final double aZ = a.getZ();
        final double bX = b.getX();
        final double bY = b.getY();
        final double bZ = b.getZ();
        int x = 0;
        int y = 0;
        int z = 0;
        if (aX > bX) {
            x = random(bX, aX);
        }
        if (bX > aX) {
            x = random(aX, bX);
        }
        if (aY > bY) {
            y = random(bY, aY);
        }
        if (bY > aY) {
            y = random(aY, bY);
        }
        if (aZ > bZ) {
            z = random(bZ, aZ);
        }
        if (bZ > aZ) {
            z = random(aZ, bZ);
        }
        return new MapPoint(x, y, z);
    }

    public static Location randomLocation(Location a, Location b) {
        final double aX = a.getX();
        final double aY = a.getY();
        final double aZ = a.getZ();
        final double bX = b.getX();
        final double bY = b.getY();
        final double bZ = b.getZ();
        int x = 0;
        int y = 0;
        int z = 0;
        if (aX > bX) {
            x = random(bX, aX);
        }
        if (bX > aX) {
            x = random(aX, bX);
        }
        if (aY > bY) {
            y = random(bY, aY);
        }
        if (bY > aY) {
            y = random(aY, bY);
        }
        if (aZ > bZ) {
            z = random(bZ, aZ);
        }
        if (bZ > aZ) {
            z = random(aZ, bZ);
        }
        return new Location(a.getWorld(), x, y, z);
    }

    public static int random(final int min, final int max) {
        RANDOM.setSeed(System.nanoTime());
        return RANDOM.ints(min, max).findFirst().getAsInt();
    }

    public static boolean random() {
        return new Random().nextBoolean();
    }

    public static int random(final double min, final double max) {
        return random((int) min, (int) max);
    }

    public static <T> T random(List<T> list) {
        return list.get(random(0, list.size()));
    }

    public static <T> T random(T... list) {
        return RandomUtil.random(Arrays.asList(list));
    }

    public static <E> E weightedRandom(Stream<Map.Entry<E, Double>> weights, Random random) {
        return weights
                .map(e -> new AbstractMap.SimpleEntry<>(e.getKey(), -Math.log(random.nextDouble()) / e.getValue()))
                .min(Map.Entry.comparingByValue())
                .orElseThrow(IllegalArgumentException::new).getKey();
    }

}
