package com.noah.smg.scoreboard;

import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.ServerConstants;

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
