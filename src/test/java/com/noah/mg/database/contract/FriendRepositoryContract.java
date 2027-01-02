package com.noah.mg.database.contract;

import com.noah.mg.database.repository.RepositoryException;
import com.noah.mg.player.friends.FriendData;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public abstract class FriendRepositoryContract extends StoreContract {

    @Test
    void unknownPlayerHasNoFriendsOrRequests() {
        FriendData data = store.friends().find(uuid());
        assertTrue(data.getFriends().isEmpty());
        assertTrue(data.getRequests().isEmpty());
        assertTrue(data.getSentRequests().isEmpty());
    }

    @Test
    void sentRequestAppearsOnBothSides() {
        UUID sender = storedPlayer();
        UUID target = storedPlayer();
        store.friends().sendRequest(sender, target);

        assertTrue(store.friends().find(target).getRequests().contains(sender));
        assertTrue(store.friends().find(sender).getSentRequests().contains(target));
    }

    @Test
    void acceptingMakesAMutualFriendshipAndClearsRequests() {
        UUID sender = storedPlayer();
        UUID target = storedPlayer();
        store.friends().sendRequest(sender, target);

        store.friends().acceptRequest(target, sender);

        assertTrue(store.friends().find(sender).getFriends().contains(target));
        assertTrue(store.friends().find(target).getFriends().contains(sender));
        assertTrue(store.friends().find(target).getRequests().isEmpty());
        assertTrue(store.friends().find(sender).getSentRequests().isEmpty());
    }

    @Test
    void denyingRemovesOnlyThatPendingRequest() {
        UUID denier = storedPlayer();
        UUID denied = storedPlayer();
        UUID other = storedPlayer();
        store.friends().sendRequest(denied, denier);
        store.friends().sendRequest(other, denier);
        store.friends().sendRequest(denier, denied);

        store.friends().denyRequest(denier, denied);

        assertEquals(List.of(other), store.friends().find(denier).getRequests());
        assertTrue(store.friends().find(denier).getSentRequests().contains(denied));
        assertTrue(store.friends().find(denier).getFriends().isEmpty());
    }

    @Test
    void denyingTheWrongDirectionOrNothingDoesNothing() {
        UUID sender = storedPlayer();
        UUID target = storedPlayer();
        store.friends().sendRequest(sender, target);

        store.friends().denyRequest(sender, target);
        store.friends().denyRequest(uuid(), uuid());

        assertTrue(store.friends().find(target).getRequests().contains(sender));
    }

    @Test
    void removeDeletesTheFriendshipOnBothSides() {
        UUID a = storedPlayer();
        UUID b = storedPlayer();
        store.friends().sendRequest(a, b);
        store.friends().acceptRequest(b, a);

        store.friends().remove(a, b);

        assertFalse(store.friends().find(a).getFriends().contains(b));
        assertFalse(store.friends().find(b).getFriends().contains(a));
    }

    @Test
    void requestsInvolvingAnUnknownPlayerThrow() {
        UUID known = storedPlayer();
        UUID unknown = uuid();
        assertThrows(RepositoryException.class, () -> store.friends().sendRequest(known, unknown));
        assertThrows(RepositoryException.class, () -> store.friends().sendRequest(unknown, known));
        assertThrows(RepositoryException.class, () -> store.friends().acceptRequest(known, unknown));
        assertNull(store.players().find(unknown));
    }

}
