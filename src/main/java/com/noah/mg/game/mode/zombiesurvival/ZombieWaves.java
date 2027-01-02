package com.noah.mg.game.mode.zombiesurvival;

/** The rules for how waves grow and when a round is over. */
public final class ZombieWaves {

    public static final int FINAL_WAVE = 50;

    private static final int FIRST_WAVE_ZOMBIES = 10;
    private static final int EXTRA_ZOMBIES_PER_WAVE = 2;
    private static final int MOST_ZOMBIES_PER_WAVE = 60;

    public enum Progress { FIGHTING, NEXT_WAVE, ALL_WAVES_CLEARED, EVERYONE_DEAD }

    private ZombieWaves() {}

    public static int zombiesInWave(int wave) {
        return Math.min(MOST_ZOMBIES_PER_WAVE, FIRST_WAVE_ZOMBIES + EXTRA_ZOMBIES_PER_WAVE * (wave - 1));
    }

    public static Progress progress(int playersAlive, int wave, int zombiesLeft) {
        if (playersAlive <= 0) return Progress.EVERYONE_DEAD;
        if (zombiesLeft > 0) return Progress.FIGHTING;
        return wave >= FINAL_WAVE ? Progress.ALL_WAVES_CLEARED : Progress.NEXT_WAVE;
    }

    public static double bossBarProgress(int zombiesLeft, int zombiesInWave) {
        if (zombiesInWave <= 0) return 0;
        return Math.max(0, Math.min(1, zombiesLeft / (double) zombiesInWave));
    }

}
