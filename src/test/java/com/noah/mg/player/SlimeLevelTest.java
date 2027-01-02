package com.noah.mg.player;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SlimeLevelTest {

    @Test
    void keepsExperienceShortOfTheNextLevel() {
        SlimeLevel levels = new SlimeLevel(0, 0);

        assertEquals(0, levels.addExp(SlimeLevel.getExp(0) - 1));
        assertLevel(0, SlimeLevel.getExp(0) - 1, levels);
    }

    @Test
    void levelsUpOnExactlyTheExperienceNeeded() {
        SlimeLevel levels = new SlimeLevel(3, 10);

        assertEquals(1, levels.addExp(SlimeLevel.getExp(3) - 10));
        assertLevel(4, 0, levels);
    }

    @Test
    void chargesForEveryLevelGainedAtOnce() {
        SlimeLevel levels = new SlimeLevel(0, 0);
        int threeLevels = SlimeLevel.getExp(0) + SlimeLevel.getExp(1) + SlimeLevel.getExp(2);

        assertEquals(3, levels.addExp(threeLevels + 7));
        assertLevel(3, 7, levels);
    }

    @Test
    void addingNothingSettlesStoredExcess() {
        SlimeLevel levels = new SlimeLevel(0, SlimeLevel.getExp(0) + SlimeLevel.getExp(1) + 2);

        assertEquals(2, levels.addExp(0));
        assertLevel(2, 2, levels);
    }

    @Test
    void stopsAtTheMaximumLevelAndKeepsTheSurplus() {
        SlimeLevel levels = new SlimeLevel(SlimeLevel.MAXIMUM_LEVEL - 1, 0);
        int surplus = SlimeLevel.getExp(SlimeLevel.MAXIMUM_LEVEL) * 5;

        assertEquals(1, levels.addExp(SlimeLevel.getExp(SlimeLevel.MAXIMUM_LEVEL - 1) + surplus));
        assertLevel(SlimeLevel.MAXIMUM_LEVEL, surplus, levels);
        assertEquals(0, levels.addExp(1));
        assertLevel(SlimeLevel.MAXIMUM_LEVEL, surplus + 1, levels);
        assertEquals(1F, levels.getProgress());
    }

    @Test
    void progressIsTheShareOfTheNextLevel() {
        assertEquals(0.5F, new SlimeLevel(0, SlimeLevel.getExp(0) / 2).getProgress());
    }

    @Test
    void anOfflinePlayerStillLevelsUp() {
        SlimePlayer player = new SlimePlayer(java.util.UUID.randomUUID());

        player.addExperience(SlimeLevel.getExp(0) + 1);

        assertLevel(1, 1, player.getLevels());
    }

    private static void assertLevel(int level, int exp, SlimeLevel levels) {
        assertEquals(level, levels.getLevel(), "level");
        assertEquals(exp, levels.getExp(), "exp");
    }
}
