package com.noah.mg.game;

/** What came of asking a lobby to force start. */
public enum ForceResult {

    FORCED,
    ALREADY_FORCED,
    NOT_ENOUGH_PLAYERS,
    NO_MAPS;

    public static ForceResult of(boolean alreadyForced, int playerCount, int minimumPlayers, boolean hasMaps) {
        if (alreadyForced) return ALREADY_FORCED;
        if (playerCount < minimumPlayers) return NOT_ENOUGH_PLAYERS;
        if (!hasMaps) return NO_MAPS;
        return FORCED;
    }

}
