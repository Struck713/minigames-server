package com.noah.mg.game;

import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapInformation;
import com.noah.mg.player.SlimePlayer;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    /** Null until the chosen map's world is ready to play on. */
    private Map map;
    private final Set<MapInformation> failedMaps = new HashSet<>();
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

    /** Counts down by a second, but waits on the last one until there is a world to start in. */
    public void countDownLobby() {
        this.lobbySecondsLeft--;
        if (this.lobbySecondsLeft <= 0 && this.map == null) this.lobbySecondsLeft = 1;
    }

    public boolean isWaitingForMap() {
        return this.lobbySecondsLeft == 1 && this.map == null;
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
