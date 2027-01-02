package com.noah.mg.hub.parkour;

/** Checkpoints are numbered from 0, the start, and must be reached in order. */
final class CheckpointOrder {

    private CheckpointOrder() { }

    static boolean isNext(int current, int reached) {
        return reached == current + 1;
    }

}
