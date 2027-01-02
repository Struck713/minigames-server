package com.noah.mg.scoreboard;

import com.noah.mg.ServerConstants;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;

import java.util.List;

public interface ScoreboardType {

    List<String> init();
    void update(ScoreboardWrapper wrapper, SlimePlayer player);
    default void team(ScoreboardWrapper wrapper, SlimePlayer playerData) {
        SlimeRank rank = playerData.getRank();
        String prefix = rank.getPrefix();
        wrapper.joinTeam(rank.getName(), playerData.getName(), team -> team.setPrefix(prefix.isEmpty() ? "" : prefix + " "));
    }

    String getTitle();
    String getName();

    default String formatLine(final String label, Object value) {
        if (value instanceof Integer) value = Lang.groupNumber((int) value);
        return label + ": " + ServerConstants.PRIMARY_COLOR + value.toString();
    }
}
