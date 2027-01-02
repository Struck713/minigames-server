package com.noah.mg.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/** Hands out a map's spawns, sharing them only once there are more players than spawns. */
public final class SpawnAssignment {

    private SpawnAssignment() {}

    public static <T> List<T> assign(List<T> spawns, int playerCount, Random random, String mapName) {
        if (spawns == null || spawns.isEmpty()) throw new IllegalStateException("Map '" + mapName + "' has no spawn points.");

        List<T> shuffled = new ArrayList<>(spawns);
        Collections.shuffle(shuffled, random);
        return IntStream.range(0, playerCount)
                .mapToObj(player -> shuffled.get(player % shuffled.size()))
                .toList();
    }

}
