package com.noah.smg.scoreboard;

import com.google.common.collect.ImmutableList;
import com.noah.smg.ServerConstants;
import com.noah.smg.player.data.PlayerData;

import java.util.Arrays;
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
