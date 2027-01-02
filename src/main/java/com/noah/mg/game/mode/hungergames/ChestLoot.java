package com.noah.mg.game.mode.hungergames;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** How much loot a chest gets and where it goes. */
public final class ChestLoot {

    private static final int FEWEST_ITEMS = 3;
    private static final int MOST_ITEMS = 6;

    private ChestLoot() {}

    public static int rollItemCount(Random random) {
        return FEWEST_ITEMS + random.nextInt(MOST_ITEMS - FEWEST_ITEMS + 1);
    }

    /** Distinct slots out of the free ones, fewer than asked for if the chest is nearly full. */
    public static List<Integer> pickSlots(List<Integer> freeSlots, int count, Random random) {
        List<Integer> shuffled = new ArrayList<>(freeSlots);
        Collections.shuffle(shuffled, random);
        return shuffled.subList(0, Math.min(count, shuffled.size()));
    }

}
