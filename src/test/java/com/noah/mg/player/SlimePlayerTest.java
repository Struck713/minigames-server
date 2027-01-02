package com.noah.mg.player;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SlimePlayerTest {

    @Test
    void twoObjectsForTheSamePlayerFindEachOthersMapEntries() {
        UUID uuid = UUID.randomUUID();
        Map<SlimePlayer, String> votes = new HashMap<>();
        votes.put(new SlimePlayer(uuid), "Castle");

        assertEquals("Castle", votes.get(new SlimePlayer(uuid)));
        assertNull(votes.get(new SlimePlayer(UUID.randomUUID())));
    }

}
