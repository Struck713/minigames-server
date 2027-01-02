package com.noah.mg.game.mode.hungergames;

import com.noah.mg.game.map.MapPoint;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArenaBorderTest {

    private static final List<MapPoint> POINTS = List.of(
            new MapPoint(-100, 60, 10),
            new MapPoint(60, 70, 30),
            new MapPoint(0, 65, -20));

    @Test
    void isCentredOnTheMiddleOfThePoints() {
        ArenaBorder border = ArenaBorder.around(POINTS);

        assertEquals(-20, border.centreX());
        assertEquals(5, border.centreZ());
    }

    @Test
    void startsWithEveryPointInsideAndRoomToSpare() {
        ArenaBorder border = ArenaBorder.around(POINTS);
        double halfSize = border.sizeAt(0) / 2;

        for (MapPoint point : POINTS) {
            assertTrue(Math.abs(point.x() - border.centreX()) <= halfSize - 20);
            assertTrue(Math.abs(point.z() - border.centreZ()) <= halfSize - 20);
        }
    }

    // 160 blocks between the outermost points plus the margin on both sides is 200
    @ParameterizedTest
    @CsvSource({"0, 200", "299, 200", "300, 170", "599, 170", "600, 140", "1500, 50", "1800, 20", "2100, 20"})
    void shrinksInStepsEveryFiveMinutesDownToTheFinalSize(int elapsedSeconds, double expectedSize) {
        assertEquals(expectedSize, ArenaBorder.around(POINTS).sizeAt(elapsedSeconds));
    }

    @Test
    void neverGrows() {
        ArenaBorder tiny = new ArenaBorder(0, 0, 10);

        assertEquals(10, tiny.sizeAt(1800));
    }

}
