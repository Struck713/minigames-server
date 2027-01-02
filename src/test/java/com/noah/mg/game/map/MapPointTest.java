package com.noah.mg.game.map;

import com.noah.mg.Hub;
import org.bukkit.Location;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapPointTest {

    @Test
    void facesTheWayItsYawAndPitchSay() {
        Location location = new MapPoint(1.5, 65, -2.5, -90f, 15f).toLocation(null);

        assertEquals(1.5, location.getX());
        assertEquals(65, location.getY());
        assertEquals(-2.5, location.getZ());
        assertEquals(-90f, location.getYaw());
        assertEquals(15f, location.getPitch());
    }

    @Test
    void keepsPositionAndDirectionOfALocation() {
        MapPoint point = MapPoint.fromLocation(new Location(null, 1.5, 65, -2.5, -130f, 15f));

        assertEquals(new MapPoint(1.5, 65, -2.5, -130f, 15f), point);
    }

    @Test
    void readsYawAndPitchFromJson() {
        MapPoint point = Hub.GSON.fromJson("{ \"x\": 1.5, \"y\": 65, \"z\": -2.5, \"yaw\": -90, \"pitch\": 15 }", MapPoint.class);

        assertEquals(new MapPoint(1.5, 65, -2.5, -90f, 15f), point);
    }

    @Test
    void readsAMissingYawAndPitchAsZero() {
        MapPoint point = Hub.GSON.fromJson("{ \"x\": 1.5, \"y\": 65, \"z\": -2.5 }", MapPoint.class);

        assertEquals(new MapPoint(1.5, 65, -2.5, 0f, 0f), point);
    }

}
