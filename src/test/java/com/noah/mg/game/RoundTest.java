package com.noah.mg.game;

import com.noah.mg.player.SlimeRank;
import org.junit.jupiter.api.Test;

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
    void isOutOfTimeOnceNoSecondsAreLeft() {
        Round round = new Round(SETTINGS);
        assertFalse(round.isOutOfTime());

        round.setGameSecondsLeft(0);

        assertTrue(round.isOutOfTime());
    }

    @Test
    void anUnendingRoundDoesNotRunOutOfTime() {
        assertFalse(new Round(GameSettings.builder().unending(true).build()).isOutOfTime());
    }

}
