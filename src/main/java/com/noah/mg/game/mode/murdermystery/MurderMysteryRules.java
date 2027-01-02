package com.noah.mg.game.mode.murdermystery;

import java.util.List;

public final class MurderMysteryRules {

    private MurderMysteryRules() {}

    /** The murderer had the whole round to finish the job, so surviving it is a win for the others. */
    public static <T> List<T> winnersWhenTimeRunsOut(List<T> alivePlayers, T murderer) {
        return alivePlayers.stream().filter(player -> !player.equals(murderer)).toList();
    }

}
