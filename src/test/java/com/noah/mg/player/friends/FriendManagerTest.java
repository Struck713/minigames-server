package com.noah.mg.player.friends;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.FriendRepository;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import org.bukkit.ChatColor;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class FriendManagerTest {

    private static class Recipient extends SlimePlayer {
        private final String name;
        private final List<String> messages = new ArrayList<>();

        Recipient(String name) {
            super(UUID.randomUUID());
            this.name = name;
        }

        @Override public String getName() { return this.name; }
        @Override public void sendMessage(String message) { this.messages.add(ChatColor.stripColor(message)); }
    }

    private final Recipient player = new Recipient("Ann");
    private final Recipient online = new Recipient("Ben");
    private final FriendRepository repository = new FriendRepository(null) {
        @Override public void sendRequest(UUID sender, UUID target) { }
        @Override public void acceptRequest(UUID accepter, UUID requester) { }
        @Override public void denyRequest(UUID denier, UUID requester) { }
        @Override public void remove(UUID player, UUID other) { throw new IllegalStateException("the database is down"); }
    };
    private final PlayerManager playerManager = new PlayerManager(null, null, null, null, null) {
        @Override public SlimePlayer getByUUID(UUID uuid) { return uuid.equals(online.getUUID()) ? online : null; }
    };
    private final DatabaseExecutor database = new DatabaseExecutor(Runnable::run, Logger.getLogger("FriendManagerTest"));
    private final FriendManager friendManager = new FriendManager(this.repository, this.playerManager, this.database);

    @Test
    void anOnlinePlayerIsToldAboutARequestAndItsAcceptance() {
        this.friendManager.sendFriendRequest(this.player, this.online.getUUID(), "Ben");
        this.friendManager.acceptFriendRequest(this.player, this.online.getUUID(), "Ben");
        this.database.shutdown();

        assertEquals(List.of("Friends - Sent a friend request to Ben.", "Friends - You accepted the friend request from Ben."), this.player.messages);
        assertEquals(List.of("Friends - Ann sent you a friend request.", "Friends - Ann accepted your friend request."), this.online.messages);
    }

    @Test
    void nobodyIsToldThatTheyWereDenied() {
        this.friendManager.denyFriendRequest(this.player, this.online.getUUID(), "Ben");
        this.database.shutdown();

        assertEquals(List.of("Friends - You denied the friend request from Ben."), this.player.messages);
        assertTrue(this.online.messages.isEmpty());
    }

    @Test
    void aFailedChangeIsReportedInsteadOfConfirmed() {
        this.friendManager.removeFriend(this.player, this.online.getUUID(), "Ben");
        this.database.shutdown();

        assertEquals(List.of("Friends - Something went wrong. Please try again."), this.player.messages);
    }

}
