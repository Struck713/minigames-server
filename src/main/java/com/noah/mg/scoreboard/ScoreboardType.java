package com.noah.mg.scoreboard;

import com.noah.mg.ServerConstants;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.List;

public interface ScoreboardType {

    List<String> init();
    void update(ScoreboardWrapper wrapper, PlayerData player);
    default void team(ScoreboardWrapper wrapper, PlayerData playerData) {
        String name = playerData.getName();
        Ranks rank = playerData.getRank();

        // check if they're on the right team
        Scoreboard scoreboard = wrapper.getScoreboard();
        Team team = scoreboard.getTeam(rank.getName());
        if (team == null) {
            team = scoreboard.registerNewTeam(rank.getName());
            String prefix = rank.getPrefix();
            team.setPrefix(prefix.isEmpty() ? "" : prefix + " ");
        }
        if (team.hasEntry(name)) return;

        // not on the right team! remove and switch teams
        Team oldTeam = scoreboard.getEntryTeam(name);
        if (oldTeam != null) oldTeam.removeEntry(name);
        team.addEntry(name);
    }

    default boolean doTeamReset() { return true; };

    String getTitle();
    String getName();

    default String formatLine(final String label, Object value) {
        if (value instanceof Integer) value = Lang.groupNumber((int) value);
        return label + ": " + ServerConstants.PRIMARY_COLOR + value.toString();
    }
}
