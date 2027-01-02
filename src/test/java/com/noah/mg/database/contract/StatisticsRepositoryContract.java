package com.noah.mg.database.contract;

import com.noah.mg.database.repository.RepositoryException;
import com.noah.mg.player.StatisticsManager.GameStatistics;
import com.noah.mg.player.StatisticsManager.RewardsStatistics;
import com.noah.mg.player.StatisticsManager.TimeStatistics;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public abstract class StatisticsRepositoryContract extends StoreContract {

    @Test
    void missingStatisticsAreZero() {
        UUID id = storedPlayer();
        assertEquals(0, store.statistics().findTime(id).getOnline());
        assertEquals(0, store.statistics().findRewards(id).getStreakDailyReward());
        assertEquals(0, store.statistics().findGame(id, "game").getPlayed());
        assertTrue(store.statistics().findGames(id).isEmpty());
    }

    @Test
    void timeStatisticsRoundTrip() {
        UUID id = storedPlayer();
        store.statistics().saveTime(id, new TimeStatistics(5_000, 123));

        TimeStatistics loaded = store.statistics().findTime(id);
        assertEquals(5_000, loaded.getOnline());
        assertEquals(123, loaded.getLast());
    }

    @Test
    void rewardStatisticsRoundTrip() {
        UUID id = storedPlayer();
        store.statistics().saveRewards(id, new RewardsStatistics(10, 20, 3));

        RewardsStatistics loaded = store.statistics().findRewards(id);
        assertEquals(10, loaded.getNextDailyReward());
        assertEquals(20, loaded.getLastDailyReward());
        assertEquals(3, loaded.getStreakDailyReward());
    }

    @Test
    void claimingADailyRewardStoresTheClaimAndTheCoins() {
        UUID id = storedPlayer();

        assertTrue(store.statistics().claimDailyReward(id, new RewardsStatistics(2_000, 1_000, 1), 500, 1_010));

        assertEquals(1_510, store.players().find(id).getCoins());
        assertEquals(2_000, store.statistics().findRewards(id).getNextDailyReward());
        assertEquals(1, store.statistics().findRewards(id).getStreakDailyReward());
    }

    @Test
    void aRewardCannotBeClaimedAgainBeforeItIsDue() {
        UUID id = storedPlayer();
        assertTrue(store.statistics().claimDailyReward(id, new RewardsStatistics(2_000, 1_000, 1), 0, 1_000));

        assertFalse(store.statistics().claimDailyReward(id, new RewardsStatistics(2_500, 1_500, 2), 1_000, 1_000));

        assertEquals(1_000, store.players().find(id).getCoins());
        assertEquals(1, store.statistics().findRewards(id).getStreakDailyReward());
    }

    @Test
    void aRewardCanBeClaimedAgainOnceItIsDue() {
        UUID id = storedPlayer();
        assertTrue(store.statistics().claimDailyReward(id, new RewardsStatistics(2_000, 1_000, 1), 0, 1_000));

        assertTrue(store.statistics().claimDailyReward(id, new RewardsStatistics(3_000, 2_000, 2), 1_000, 1_000));

        assertEquals(2_000, store.players().find(id).getCoins());
    }

    @Test
    void recordResultCountsPlayedAndWon() {
        UUID id = storedPlayer();
        store.statistics().recordResult(id, "zombies", true);
        store.statistics().recordResult(id, "zombies", false);

        GameStatistics stats = store.statistics().findGame(id, "zombies");
        assertEquals(2, stats.getPlayed());
        assertEquals(1, stats.getWon());
    }

    @Test
    void findGamesReturnsOnlyRecordedGames() {
        UUID id = storedPlayer();
        store.statistics().recordResult(id, "zombies", true);

        var games = store.statistics().findGames(id);
        assertEquals(1, games.size());
        assertEquals(1, games.get("zombies").getWon());
    }

    @Test
    void writesForAnUnknownPlayerThrow() {
        UUID unknown = uuid();
        assertThrows(RepositoryException.class, () -> store.statistics().saveTime(unknown, new TimeStatistics(1, 1)));
        assertThrows(RepositoryException.class, () -> store.statistics().saveRewards(unknown, new RewardsStatistics(1, 1, 1)));
        assertThrows(RepositoryException.class, () -> store.statistics().recordResult(unknown, "zombies", true));
        assertNull(store.players().find(unknown));
    }

}
