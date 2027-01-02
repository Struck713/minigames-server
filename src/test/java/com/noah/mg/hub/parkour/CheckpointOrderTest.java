package com.noah.mg.hub.parkour;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CheckpointOrderTest {

    @Test
    void onlyTheNextCheckpointCounts() {
        assertTrue(CheckpointOrder.isNext(0, 1));
        assertTrue(CheckpointOrder.isNext(2, 3));
        assertFalse(CheckpointOrder.isNext(0, 2));
        assertFalse(CheckpointOrder.isNext(0, 3));
        assertFalse(CheckpointOrder.isNext(2, 2));
        assertFalse(CheckpointOrder.isNext(2, 1));
    }

}
