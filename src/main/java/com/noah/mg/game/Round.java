package com.noah.mg.game;

import com.noah.mg.game.map.Map;
import com.noah.mg.player.SlimePlayer;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** What lasts for one round, from the lobby countdown to the payout. A new round replaces it. */
@Getter @Setter
public class Round {

    public static final int END_SECONDS = 10;
    /** The map is chosen this long before the countdown ends. */
    private static final int MAP_CHOSEN_SECONDS_BEFORE_START = 10;

    private final GameSettings settings;

    private final ArrayList<SlimePlayer> alive = new ArrayList<>();
    private final ArrayList<SlimePlayer> spectators = new ArrayList<>();
    private final java.util.Map<SlimePlayer, Long> trackedTime = new HashMap<>();
    private Map map;
    /** Null until the round is decided. An empty list means it was decided that nobody won. */
    private List<SlimePlayer> winners;
    private long startTime;
    private boolean soloMode;
    private boolean timeMode;

    private int lobbySecondsLeft;
    private int votingSecondsLeft;
    private int pregameSecondsLeft;
    private int gameSecondsLeft;
    private int endSecondsLeft = END_SECONDS;
    private boolean mapChosen;
    private boolean forced;

    public Round(GameSettings settings) {
        this.settings = settings;
        this.lobbySecondsLeft = settings.lobbyDurationSeconds();
        this.votingSecondsLeft = settings.lobbyDurationSeconds() - MAP_CHOSEN_SECONDS_BEFORE_START;
        this.pregameSecondsLeft = settings.pregameDurationSeconds();
        this.gameSecondsLeft = settings.gameDurationSeconds();
    }

    public boolean isCountingDown() {
        return this.lobbySecondsLeft != this.settings.lobbyDurationSeconds();
    }

    /**
     * Whether a running round has to end now. Games end themselves when one side has won, so this
     * only covers running out of time and having nobody left to play.
     */
    public boolean isOver() {
        boolean isOutOfTime = !this.settings.unending() && this.gameSecondsLeft <= 0;
        return isOutOfTime || this.alive.isEmpty();
    }

}
