package com.noah.mg.database.contract;

import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public abstract class PlayerRepositoryContract extends StoreContract {

    @Test
    void findReturnsNullWhenAbsent() {
        assertNull(store.players().find(uuid()));
    }

    @Test
    void savedPlayerIsReturned() {
        UUID id = uuid();
        SlimePlayer player = new SlimePlayer(id);
        player.setCoins(42);
        player.setCrates(3);
        player.getLevels().setLevel(7);
        player.getLevels().setExp(120);

        store.players().save(player);
        SlimePlayer loaded = store.players().find(id);

        assertEquals(id, loaded.getUUID());
        assertEquals(SlimeRank.MEMBER, loaded.getRank());
        assertEquals(42, loaded.getCoins());
        assertEquals(3, loaded.getCrates());
        assertEquals(7, loaded.getLevels().getLevel());
        assertEquals(120, loaded.getLevels().getExp());
    }

    @Test
    void saveReplacesPreviousState() {
        UUID id = uuid();
        SlimePlayer player = new SlimePlayer(id);
        player.setCoins(1);
        store.players().save(player);

        player.setCoins(99);
        store.players().save(player);

        assertEquals(99, store.players().find(id).getCoins());
    }

    @Test
    void coinsCanBeAddedToAStoredPlayer() {
        UUID id = storedPlayer();

        store.players().addCoins(id, 300);
        store.players().addCoins(id, -100);

        assertEquals(200, store.players().find(id).getCoins());
    }

}
