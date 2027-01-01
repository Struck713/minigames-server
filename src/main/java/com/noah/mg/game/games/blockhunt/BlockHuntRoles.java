package com.noah.mg.game.games.blockhunt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

/**
 * Who is seeking and who is hiding. Immutable: every change returns new roles.
 *
 * @param startingSeekers the seekers who win if every hider is found, including any who were eliminated
 * @param seekers everyone seeking now, including found hiders
 * @param hiders everyone not found yet
 */
public record BlockHuntRoles<T>(List<T> startingSeekers, List<T> seekers, List<T> hiders) {

    public static final int PLAYERS_PER_STARTING_SEEKER = 6;

    public static int startingSeekerCount(int playerCount) {
        return Math.max(1, playerCount / PLAYERS_PER_STARTING_SEEKER);
    }

    public static <T> BlockHuntRoles<T> none() {
        return new BlockHuntRoles<>(List.of(), List.of(), List.of());
    }

    public static <T> BlockHuntRoles<T> assign(List<T> players, Random random) {
        List<T> shuffledPlayers = new ArrayList<>(players);
        Collections.shuffle(shuffledPlayers, random);

        int seekerCount = Math.min(startingSeekerCount(players.size()), players.size());
        List<T> seekers = List.copyOf(shuffledPlayers.subList(0, seekerCount));
        List<T> hiders = List.copyOf(shuffledPlayers.subList(seekerCount, shuffledPlayers.size()));
        return new BlockHuntRoles<>(seekers, seekers, hiders);
    }

    public BlockHuntRoles<T> withHiderFound(T hider) {
        return new BlockHuntRoles<>(this.startingSeekers, including(this.seekers, hider), excluding(this.hiders, hider));
    }

    /** A hider takes the place of a seeker who left, so they also win as a starting seeker would. */
    public BlockHuntRoles<T> withReplacementSeeker(T hider) {
        return new BlockHuntRoles<>(including(this.startingSeekers, hider), including(this.seekers, hider), excluding(this.hiders, hider));
    }

    public BlockHuntRoles<T> withSeekerEliminated(T seeker) {
        return new BlockHuntRoles<>(this.startingSeekers, excluding(this.seekers, seeker), this.hiders);
    }

    public BlockHuntRoles<T> without(T player) {
        return new BlockHuntRoles<>(excluding(this.startingSeekers, player), excluding(this.seekers, player), excluding(this.hiders, player));
    }

    public boolean isSeeker(T player) { return this.seekers.contains(player); }
    public boolean isHider(T player) { return this.hiders.contains(player); }

    public boolean isDecided() { return this.hiders.isEmpty() || this.seekers.isEmpty(); }

    /**
     * The winners if the round ended now: whoever is still hidden, otherwise the starting seekers.
     * If every starting seeker left the game, the seekers who finished the job win instead.
     */
    public List<T> winners() {
        if (!this.hiders.isEmpty()) return this.hiders;
        return this.startingSeekers.isEmpty() ? this.seekers : this.startingSeekers;
    }

    private static <T> List<T> including(List<T> players, T player) {
        return Stream.concat(players.stream(), Stream.of(player)).distinct().toList();
    }

    private static <T> List<T> excluding(List<T> players, T player) {
        return players.stream().filter(other -> !other.equals(player)).toList();
    }

}
