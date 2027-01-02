package com.noah.mg.game;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MapVotesTest {

    private static final List<String> MAPS = List.of("castle", "desert", "forest");

    private final MapVotes<String, String> votes = new MapVotes<>();

    /** Picks the given position among the tied maps, so each can be chosen on purpose. */
    private static Random picking(int position) {
        return new Random() {
            @Override
            public int nextInt(int bound) {
                return position;
            }
        };
    }

    @Test
    void theMapWithTheMostVotesWins() {
        this.votes.vote("one", "desert");
        this.votes.vote("two", "desert");
        this.votes.vote("three", "forest");

        assertEquals(List.of("desert"), this.votes.leading(MAPS));
        assertEquals("desert", this.votes.winner(MAPS, new Random()));
    }

    @Test
    void anyTiedMapCanWin() {
        this.votes.vote("one", "castle");
        this.votes.vote("two", "forest");

        assertEquals(List.of("castle", "forest"), this.votes.leading(MAPS));
        assertEquals("castle", this.votes.winner(MAPS, picking(0)));
        assertEquals("forest", this.votes.winner(MAPS, picking(1)));
    }

    @Test
    void withNoVotesEveryMapCanWin() {
        List<String> winners = IntStream.range(0, MAPS.size())
                .mapToObj(position -> this.votes.winner(MAPS, picking(position)))
                .toList();

        assertEquals(MAPS, winners);
    }

    @Test
    void thereIsNoWinnerWithoutMaps() {
        assertNull(this.votes.winner(List.of(), new Random()));
    }

    @Test
    void aPlayerHasOneVoteWhichCanMove() {
        assertTrue(this.votes.vote("one", "castle"));
        assertFalse(this.votes.vote("one", "castle"));
        assertTrue(this.votes.vote("one", "desert"));

        assertEquals(0, this.votes.count("castle"));
        assertEquals(1, this.votes.count("desert"));
    }

    @Test
    void removedAndClearedVotesStopCounting() {
        this.votes.vote("one", "castle");
        this.votes.vote("two", "castle");

        this.votes.remove("one");
        assertEquals(1, this.votes.count("castle"));

        this.votes.clear();
        assertEquals(0, this.votes.count("castle"));
    }

}
