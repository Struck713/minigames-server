package com.noah.smg.hub.parkour;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ParkourManager {

    private List<Parkour> parkours;

    public ParkourManager() {
        this.parkours = new ArrayList<>();
    }

    public Parkour find(String name) {
        return this.parkours.stream()
                .filter(parkour -> parkour.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public void add(Parkour parkour) {
        this.parkours.add(parkour);
    }

    public void clean() {
        this.parkours.forEach(Parkour::destroy);
    }

    public List<String> getNames() {
        return this.parkours.stream()
                .map(Parkour::getName)
                .collect(Collectors.toList());
    }
}
