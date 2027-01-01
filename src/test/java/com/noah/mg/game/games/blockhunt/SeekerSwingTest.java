package com.noah.mg.game.games.blockhunt;

import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SeekerSwingTest {

    private static final double REACH = 4.5;
    private static final Vector EYE = new Vector(0.5, 1.62, 0.5);
    private static final Vector FORWARD = new Vector(0, 0, 1);
    private static final OptionalDouble NO_BLOCK = OptionalDouble.empty();

    @Test
    void findsAHiderInTheOpen() {
        assertFound("hider", swing(Map.of("hider", blockAt(0, 1, 3)), NO_BLOCK));
    }

    @Test
    void doesNotFindAHiderBehindAWall() {
        assertOutcome(SeekerSwing.Outcome.BLOCK, swing(Map.of("hider", blockAt(0, 1, 3)), OptionalDouble.of(1.5)));
    }

    @Test
    void findsAHiderInFrontOfAWall() {
        assertFound("hider", swing(Map.of("hider", blockAt(0, 1, 3)), OptionalDouble.of(3.5)));
    }

    @Test
    void findsTheNearestOfTwoHidersInLine() {
        assertFound("near", swing(Map.of("far", blockAt(0, 1, 4), "near", blockAt(0, 1, 2)), NO_BLOCK));
    }

    @Test
    void hitsAPlainBlock() {
        assertOutcome(SeekerSwing.Outcome.BLOCK, swing(Map.of(), OptionalDouble.of(2)));
    }

    @Test
    void hitsAir() {
        assertOutcome(SeekerSwing.Outcome.AIR, swing(Map.of("beside", blockAt(2, 1, 3)), NO_BLOCK));
    }

    @Test
    void doesNotReachAHiderTooFarAway() {
        assertOutcome(SeekerSwing.Outcome.AIR, swing(Map.of("hider", blockAt(0, 1, 6)), NO_BLOCK));
    }

    @Test
    void findsAHiderTheSeekerIsStandingInside() {
        assertFound("hider", swing(Map.of("hider", blockAt(0, 1, 0)), OptionalDouble.of(0.2)));
    }

    private static SeekerSwing<String> swing(Map<String, BoundingBox> hiderBoxes, OptionalDouble nearestBlockDistance) {
        return SeekerSwing.trace(EYE, FORWARD, REACH, hiderBoxes, nearestBlockDistance);
    }

    private static BoundingBox blockAt(int x, int y, int z) {
        return new BoundingBox(x, y, z, x + 1, y + 1, z + 1);
    }

    private static void assertFound(String hider, SeekerSwing<String> swing) {
        assertEquals(SeekerSwing.Outcome.HIDER, swing.outcome());
        assertEquals(hider, swing.foundHider());
    }

    private static void assertOutcome(SeekerSwing.Outcome outcome, SeekerSwing<String> swing) {
        assertEquals(outcome, swing.outcome());
        assertNull(swing.foundHider());
    }

}
