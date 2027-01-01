package com.noah.mg.database.repository;

import com.noah.mg.player.StatisticsManager.GameStatistics;
import com.noah.mg.player.StatisticsManager.RewardsStatistics;
import com.noah.mg.player.StatisticsManager.TimeStatistics;

import java.util.Map;
import java.util.UUID;

/** Reads always return a value; missing statistics come back zeroed. */
public interface StatisticsRepository {

    TimeStatistics findTime(UUID uuid) throws RepositoryException;
    void saveTime(UUID uuid, TimeStatistics stats) throws RepositoryException;

    RewardsStatistics findRewards(UUID uuid) throws RepositoryException;
    void saveRewards(UUID uuid, RewardsStatistics stats) throws RepositoryException;

    GameStatistics findGame(UUID uuid, String game) throws RepositoryException;

    /** @return a mutable map of game name to stats, for games that have stats stored. */
    Map<String, GameStatistics> findGames(UUID uuid) throws RepositoryException;

    /** Adds one played game (and a win if {@code won}) for the given game. */
    void recordResult(UUID uuid, String game, boolean won) throws RepositoryException;

}
