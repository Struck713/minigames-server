package com.noah.mg.database.contract;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public abstract class FriendRepositoryContract extends StoreContract {

    @Test
    void findReturnsNullWhenAbsent() {
        assertNull(store.friends().find(uuid()));
    }

    @Test
    void sentRequestAppearsOnBothSides() {
        UUID sender = uuid();
        UUID target = uuid();
        store.friends().sendRequest(sender, target);

        assertTrue(store.friends().find(target).getRequests().contains(sender));
        assertTrue(store.friends().find(sender).getSentRequests().contains(target));
    }

    @Test
    void acceptingMakesAMutualFriendshipAndClearsRequests() {
        UUID sender = uuid();
        UUID target = uuid();
        store.friends().sendRequest(sender, target);

        store.friends().acceptRequest(target, sender);

        assertTrue(store.friends().find(sender).getFriends().contains(target));
        assertTrue(store.friends().find(target).getFriends().contains(sender));
        assertTrue(store.friends().find(target).getRequests().isEmpty());
        assertTrue(store.friends().find(sender).getSentRequests().isEmpty());
    }

    @Test
    void removeDeletesTheFriendshipOnBothSides() {
        UUID a = uuid();
        UUID b = uuid();
        store.friends().sendRequest(a, b);
        store.friends().acceptRequest(b, a);

        store.friends().remove(a, b);

        assertFalse(store.friends().find(a).getFriends().contains(b));
        assertFalse(store.friends().find(b).getFriends().contains(a));
    }

}
