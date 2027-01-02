package com.noah.mg.game;

import com.noah.mg.player.SlimeRank;
import lombok.Builder;

/**
 * Everything about a game that is the same from round to round.
 *
 * @param unending the round never runs out of time, so {@code gameDurationSeconds} is not counted down
 */
@Builder
public record GameSettings(int minPlayers,
                           int maxPlayers,
                           int gameDurationSeconds,
                           int lobbyDurationSeconds,
                           int pregameDurationSeconds,
                           boolean unending,
                           SlimeRank requiredRank,
                           boolean canDropItems,
                           boolean canSwapHands,
                           boolean canManageInventory,
                           boolean doDamage,
                           boolean doSaturation) {

    public static class GameSettingsBuilder {
        private int pregameDurationSeconds = 10;
        private SlimeRank requiredRank = SlimeRank.MEMBER;
    }

}
