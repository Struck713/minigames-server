package com.noah.smg.scoreboard;

import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.ServerConstants;

public interface ScoreboardType {

    void init(ScoreboardWrapper wrapper);
    void update(ScoreboardWrapper wrapper, PlayerData player);

    String getTitle();
    String getName();

    default String formatLine(final String label, final String value) {
        return label + ": " + ServerConstants.PRIMARY_COLOR + value;
    }

}
