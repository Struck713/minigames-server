package com.noah.mg.game.mode.murdermystery;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MurderMysteryRulesTest {

    @Test
    void everyoneAliveButTheMurdererWinsWhenTimeRunsOut() {
        List<String> winners = MurderMysteryRules.winnersWhenTimeRunsOut(List.of("sheriff", "murderer", "innocent"), "murderer");

        assertEquals(List.of("sheriff", "innocent"), winners);
    }

    @Test
    void nobodyWinsIfOnlyTheMurdererIsAlive() {
        assertEquals(List.of(), MurderMysteryRules.winnersWhenTimeRunsOut(List.of("murderer"), "murderer"));
    }

}
