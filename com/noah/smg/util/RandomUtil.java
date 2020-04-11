package com.noah.smg.util;

import com.noah.smg.game.map.MapPoint;
import org.bukkit.Location;
import org.bukkit.Material;

import java.util.Random;

public class RandomUtil {
    public static MapPoint randomPoint(final MapPoint a, final MapPoint b) {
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
        final Random ran = new Random();
        return ran.ints(min, max).findFirst().getAsInt();
    }

    public static int random(final double min, final double max) {
        return random((int) min, (int) max);
    }

    public static Material getRandomPane() {
        final int random = random(0, 8);
        switch (random) {
            case 0: {
                return Material.RED_STAINED_GLASS_PANE;
            }
            case 1: {
                return Material.ORANGE_STAINED_GLASS_PANE;
            }
            case 2: {
                return Material.YELLOW_STAINED_GLASS_PANE;
            }
            case 3: {
                return Material.GREEN_STAINED_GLASS_PANE;
            }
            case 4: {
                return Material.BLUE_STAINED_GLASS_PANE;
            }
            case 5: {
                return Material.PURPLE_STAINED_GLASS_PANE;
            }
            case 6: {
                return Material.PINK_STAINED_GLASS_PANE;
            }
            case 7: {
                return Material.MAGENTA_STAINED_GLASS_PANE;
            }
            default: {
                return Material.WHITE_STAINED_GLASS_PANE;
            }
        }
    }
}
