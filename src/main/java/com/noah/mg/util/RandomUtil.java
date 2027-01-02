package com.noah.mg.util;


import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class RandomUtil {

    public static final Random RANDOM = new Random();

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

    public static <T> T random(List<T> list, Predicate<T> predicate) {
        return random(list.stream().filter(predicate).toList());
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
