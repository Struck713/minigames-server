package com.noah.mg.game;

import com.noah.mg.player.SlimePlayer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameWinnersTest {

    private final SlimePlayer first = new SlimePlayer(UUID.randomUUID());
    private final SlimePlayer second = new SlimePlayer(UUID.randomUUID());

    private final Game game = new Game(GameSettings.builder().build()) {
        @Override public void load() {}
        @Override public void start() {}
        @Override public void update() {}
        @Override public void stop() {}
    };

    @Test
    void winnersStartUndecided() {
        assertFalse(this.game.hasDecidedWinners());
        assertFalse(this.game.isWinner(this.first));
    }

    @Test
    void decidingOnNobodyIsStillADecision() {
        this.game.setWinners(List.of());

        assertTrue(this.game.hasDecidedWinners());
    }

    @Test
    void aNewRoundIsUndecidedAgain() {
        this.game.setWinners(this.first);

        this.game.startNewRound();

        assertFalse(this.game.hasDecidedWinners());
        assertFalse(this.game.isWinner(this.first));
    }

    @Test
    void winnersDoNotChangeWithTheListTheyCameFrom() {
        ArrayList<SlimePlayer> alive = new ArrayList<>(List.of(this.first));

        this.game.setWinners(alive);
        alive.clear();

        assertTrue(this.game.isWinner(this.first));
    }

    @Test
    void theLivingWinWhenTimeRunsOut() {
        this.game.getAlive().addAll(List.of(this.first, this.second));

        List<SlimePlayer> winners = this.game.winnersWhenTimeRunsOut();
        this.game.getAlive().clear();

        assertEquals(List.of(this.first, this.second), winners);
    }

}
