package com.noah.mg.scoreboard;

import com.noah.mg.ServerConstants;
import com.noah.mg.player.data.PlayerData;

import java.util.List;

public interface ScoreboardType {

    List<String> init();
    void update(ScoreboardWrapper wrapper, PlayerData player);

    String getTitle();
    String getName();

    default String formatLine(final String label, final String value) {
        return label + ": " + ServerConstants.PRIMARY_COLOR + value;
    }

}
