package com.noah.mg.game;

import com.noah.mg.game.map.Map;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoundTest {

    private static final GameSettings SETTINGS = GameSettings.builder()
            .minPlayers(3)
            .maxPlayers(16)
            .gameDurationSeconds(360)
            .lobbyDurationSeconds(60)
            .build();

    private static Round roundWithOneAlive(GameSettings settings) {
        Round round = new Round(settings);
        round.getAlive().add(new SlimePlayer(UUID.randomUUID()));
        return round;
    }

    @Test
    void settingsHaveDefaultsForWhatMostGamesShare() {
        assertEquals(10, SETTINGS.pregameDurationSeconds());
        assertEquals(SlimeRank.MEMBER, SETTINGS.requiredRank());
        assertFalse(SETTINGS.unending());
        assertFalse(SETTINGS.doDamage());
    }

    @Test
    void startsWithTheCountdownsFromTheSettings() {
        Round round = new Round(SETTINGS);

        assertEquals(60, round.getLobbySecondsLeft());
        assertEquals(50, round.getVotingSecondsLeft());
        assertEquals(10, round.getPregameSecondsLeft());
        assertEquals(360, round.getGameSecondsLeft());
        assertFalse(round.isCountingDown());
    }

    @Test
    void carriesOnWithFewerPlayersThanItNeededToStart() {
        assertFalse(roundWithOneAlive(SETTINGS).isOver());
    }

    @Test
    void isOverWhenNobodyIsLeft() {
        assertTrue(new Round(SETTINGS).isOver());
        assertTrue(new Round(GameSettings.builder().unending(true).build()).isOver());
    }

    @Test
    void isOverWhenTimeRunsOut() {
        Round round = roundWithOneAlive(SETTINGS);

        round.setGameSecondsLeft(0);

        assertTrue(round.isOver());
    }

    @Test
    void anUnendingRoundDoesNotRunOutOfTime() {
        assertFalse(roundWithOneAlive(GameSettings.builder().unending(true).build()).isOver());
    }

    @Test
    void theCountdownWaitsOnItsLastSecondForTheMap() {
        Round round = new Round(SETTINGS);
        round.setLobbySecondsLeft(2);

        round.countDownLobby();
        round.countDownLobby();
        assertEquals(1, round.getLobbySecondsLeft());
        assertTrue(round.isWaitingForMap());

        round.setMap(new Map());
        round.countDownLobby();
        assertEquals(0, round.getLobbySecondsLeft());
        assertFalse(round.isWaitingForMap());
    }

}
