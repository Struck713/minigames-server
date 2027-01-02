package com.noah.mg.game.mode.zombiesurvival;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ZombieWavesTest {

    @ParameterizedTest
    @CsvSource({"1, 10", "2, 12", "25, 58", "26, 60", "27, 60", "50, 60"})
    void eachWaveHasTwoMoreZombiesUpToTheCap(int wave, int expectedZombies) {
        assertEquals(expectedZombies, ZombieWaves.zombiesInWave(wave));
    }

    @ParameterizedTest
    @CsvSource({
            "0, 1, 0, EVERYONE_DEAD",
            "0, 50, 0, EVERYONE_DEAD",
            "3, 4, 1, FIGHTING",
            "3, 50, 12, FIGHTING",
            "3, 0, 0, NEXT_WAVE",
            "3, 49, 0, NEXT_WAVE",
            "3, 50, 0, ALL_WAVES_CLEARED"
    })
    void decidesWhatTheRoundDoesNext(int playersAlive, int wave, int zombiesLeft, ZombieWaves.Progress expected) {
        assertEquals(expected, ZombieWaves.progress(playersAlive, wave, zombiesLeft));
    }

    @ParameterizedTest
    @CsvSource({"10, 10, 1.0", "5, 10, 0.5", "0, 10, 0.0", "11, 10, 1.0", "-1, 10, 0.0", "0, 0, 0.0"})
    void bossBarProgressStaysWithinItsBounds(int zombiesLeft, int zombiesInWave, double expectedProgress) {
        assertEquals(expectedProgress, ZombieWaves.bossBarProgress(zombiesLeft, zombiesInWave));
    }

    @Test
    void theLastWaveIsTheFiftieth() {
        assertEquals(50, ZombieWaves.FINAL_WAVE);
    }
}
