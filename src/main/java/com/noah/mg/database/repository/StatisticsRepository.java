package com.noah.mg.database.repository;

import com.noah.mg.player.StatisticsManager.GameStatistics;
import com.noah.mg.player.StatisticsManager.RewardsStatistics;
import com.noah.mg.player.StatisticsManager.TimeStatistics;

import java.util.Map;
import java.util.UUID;

/** Reads always return a value; missing statistics come back zeroed. */
public interface StatisticsRepository {

    TimeStatistics findTime(UUID uuid);
    void saveTime(UUID uuid, TimeStatistics stats);

    RewardsStatistics findRewards(UUID uuid);
    void saveRewards(UUID uuid, RewardsStatistics stats);

    GameStatistics findGame(UUID uuid, String game);

    /** @return a mutable map of game name to stats, for games that have stats stored. */
    Map<String, GameStatistics> findGames(UUID uuid);

    /** Adds one played game (and a win if {@code won}) for the given game. */
    void recordResult(UUID uuid, String game, boolean won);

}
