package com.noah.smg.game.map;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
public class MapData {

    private String name;
    private String description;
    private List<String> authors;
    private ArrayList<MapPoint> points;

    public String authors() {
        if (this.authors == null || this.authors.isEmpty()) return "Nobody";

        int authorSize = this.authors.size();
        StringBuilder sb = new StringBuilder(this.authors.get(0));
        if (authorSize == 1) return sb.toString();

        for (int i = 0; i < authorSize; i++) {
            if (i == authorSize - 1) {
                sb.append(" and " + this.authors.get(i));
                continue;
            }
            sb.append(", " + this.authors.get(i));
        }

        sb.trimToSize();
        return sb.toString();
    }

}
