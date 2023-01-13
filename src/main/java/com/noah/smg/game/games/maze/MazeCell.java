package com.noah.smg.game.games.maze;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
public class MazeCell {

    public static final int TOP = 0;
    public static final int RIGHT = 1;
    public static final int BOTTOM = 2;
    public static final int LEFT = 3;

    private boolean[] walls = { true, true, true, true }; // top, right, bottom, left
    @Getter @Setter private boolean visited = false;
    @Getter @NonNull private int x;
    @Getter @NonNull private int y;

    public boolean has(int wall) {
        return this.walls[wall];
    }

    public void remove(int wall) {
        this.walls[wall] = false;
    }

}
