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

    @Test
    void aSnapshotDoesNotFollowLaterChanges() {
        SlimePlayer player = SlimePlayer.restore(UUID.randomUUID(), SlimeRank.MOD, 10, 2, 3, 4);

        SlimePlayer snapshot = player.snapshot();
        player.setCoins(99);
        player.getLevels().setExp(99);

        assertEquals(10, snapshot.getCoins());
        assertEquals(4, snapshot.getLevels().getExp());
        assertEquals(SlimeRank.MOD, snapshot.getRank());
        assertEquals(2, snapshot.getCrates());
        assertEquals(3, snapshot.getLevels().getLevel());
    }

}
