package com.noah.mg.game.map;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TreeMap;

public final class MapValidation {

    private MapValidation() {}

    /**
     * @param requiredPoints the least number of points a game needs in each group
     * @return everything that stops the map being played, empty if nothing does
     */
    public static List<String> problems(MapInformation information, Map map, java.util.Map<String, Integer> requiredPoints) {
        List<String> problems = new ArrayList<>();
        if (isBlank(information.getName())) problems.add("config.json has no name");
        if (isBlank(information.getDescription())) problems.add("config.json has no description");

        new TreeMap<>(requiredPoints).forEach((group, minimum) -> {
            List<MapPoint> points = Objects.requireNonNullElse(map.getPoints(group), List.of());
            if (points.stream().anyMatch(Objects::isNull)) problems.add("data.json has an empty entry in \"" + group + "\"");
            else if (points.size() < minimum) problems.add("data.json needs at least " + minimum + " points in \"" + group + "\" but has " + points.size());
        });
        return problems;
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

}
