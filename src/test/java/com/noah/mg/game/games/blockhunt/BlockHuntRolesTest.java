package com.noah.mg.game.games.blockhunt;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlockHuntRolesTest {

    @ParameterizedTest
    @CsvSource({"2, 1", "6, 1", "7, 1", "11, 1", "12, 2", "16, 2"})
    void startsWithOneSeekerPerSixPlayersAndAtLeastOne(int playerCount, int expectedSeekers) {
        assertEquals(expectedSeekers, BlockHuntRoles.startingSeekerCount(playerCount));
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 6, 7, 12, 16})
    void givesEveryPlayerExactlyOneRole(int playerCount) {
        List<Integer> players = IntStream.range(0, playerCount).boxed().toList();

        BlockHuntRoles<Integer> roles = BlockHuntRoles.assign(players, new Random(7));

        Set<Integer> everyone = new HashSet<>(roles.seekers());
        everyone.addAll(roles.hiders());
        assertEquals(new HashSet<>(players), everyone);
        assertEquals(playerCount, roles.seekers().size() + roles.hiders().size());
        assertEquals(BlockHuntRoles.startingSeekerCount(playerCount), roles.seekers().size());
        assertEquals(roles.seekers(), roles.startingSeekers());
    }

    @Test
    void picksDifferentSeekersFromRoundToRound() {
        List<Integer> players = IntStream.range(0, 16).boxed().toList();
        Random random = new Random(7);

        long distinctSeekers = IntStream.range(0, 50)
                .mapToObj(round -> BlockHuntRoles.assign(players, random).seekers())
                .distinct()
                .count();

        assertTrue(distinctSeekers > 1);
    }

    @Test
    void aFoundHiderSeeksButIsNotAStartingSeeker() {
        BlockHuntRoles<String> roles = roles(List.of("seeker"), List.of("found", "hidden")).withHiderFound("found");

        assertEquals(List.of("seeker", "found"), roles.seekers());
        assertEquals(List.of("hidden"), roles.hiders());
        assertEquals(List.of("seeker"), roles.startingSeekers());
    }

    @Test
    void aReplacementSeekerCountsAsAStartingSeeker() {
        BlockHuntRoles<String> roles = roles(List.of("quitter"), List.of("replacement", "hidden"))
                .without("quitter")
                .withReplacementSeeker("replacement");

        assertEquals(List.of("replacement"), roles.seekers());
        assertEquals(List.of("replacement"), roles.startingSeekers());
        assertEquals(List.of("hidden"), roles.hiders());
    }

    @Test
    void anEliminatedSeekerStopsSeekingButStillWinsWithTheStartingSeekers() {
        BlockHuntRoles<String> roles = roles(List.of("out", "left"), List.of("hider"))
                .withSeekerEliminated("out")
                .withHiderFound("hider");

        assertFalse(roles.isSeeker("out"));
        assertEquals(List.of("out", "left"), roles.winners());
    }

    @Test
    void hidersWinWhileAnyAreStillHidden() {
        BlockHuntRoles<String> roles = roles(List.of("seeker"), List.of("found", "hidden")).withHiderFound("found");

        assertEquals(List.of("hidden"), roles.winners());
    }

    @Test
    void theRemainingSeekersWinIfEveryStartingSeekerLeft() {
        BlockHuntRoles<String> roles = roles(List.of("quitter"), List.of("found", "last"))
                .withHiderFound("found")
                .without("quitter")
                .withHiderFound("last");

        assertEquals(List.of("found", "last"), roles.winners());
    }

    @Test
    void theRoundIsDecidedOnceEitherSideIsEmpty() {
        BlockHuntRoles<String> roles = roles(List.of("seeker"), List.of("hider"));

        assertFalse(roles.isDecided());
        assertTrue(roles.withHiderFound("hider").isDecided());
        assertTrue(roles.withSeekerEliminated("seeker").isDecided());
    }

    private static BlockHuntRoles<String> roles(List<String> seekers, List<String> hiders) {
        return new BlockHuntRoles<>(seekers, seekers, hiders);
    }

}
