package com.noah.mg.database;

import com.noah.mg.player.statistics.StatisticsManager.GameStatistics;
import com.noah.mg.player.statistics.StatisticsManager.RewardsStatistics;
import com.noah.mg.player.statistics.StatisticsManager.TimeStatistics;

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

    /**
     * Records a claim and adds its coins in one transaction.
     *
     * @param claimed the statistics after the claim; its last daily reward is the time of the claim.
     * @param balance the player's current balance. The stored one can be behind it, so it is replaced.
     * @return {@code false}, changing nothing, if the reward was not due yet.
     */
    boolean claimDailyReward(UUID uuid, RewardsStatistics claimed, int balance, int coins) throws RepositoryException;

}
