package com.noah.smg.game.map;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class MapData {

    private String name;
    private String description;
    private List<String> authors;
    private ArrayList<MapPoint> points;

}
