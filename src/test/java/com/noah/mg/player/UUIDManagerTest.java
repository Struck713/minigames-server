package com.noah.mg.player;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.NameRepository;
import com.noah.mg.database.Pending;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class UUIDManagerTest {

    private final UUID stored = UUID.randomUUID();
    private final SlimePlayer online = new SlimePlayer(UUID.randomUUID());

    private final DatabaseExecutor database = new DatabaseExecutor(Runnable::run, Logger.getAnonymousLogger());
    private final NameRepository repository = new NameRepository(null) {
        @Override public UUID findUuid(String name) { return List.of("Ann", "Ben").contains(name) ? stored : null; }
        @Override public String findName(UUID uuid) { return uuid.equals(stored) ? "Ann" : null; }
    };
    private final PlayerManager playerManager = new PlayerManager(null, null, null) {
        @Override public SlimePlayer getByName(String name) { return name.equals("Ben") ? online : null; }
    };
    private final UUIDManager uuidManager = new UUIDManager(this.repository, this.playerManager, this.database);

    @AfterEach
    void stopDatabase() { this.database.shutdown(); }

    private <T> T read(Pending<T> pending) { return this.database.submit(pending::now).join(); }

    @Test
    void anOnlinePlayerComesBeforeAStoredName() {
        assertEquals(this.online.getUUID(), this.read(this.uuidManager.findUuid("Ben")));
        assertEquals(this.stored, this.read(this.uuidManager.findUuid("Ann")));
        assertNull(this.read(this.uuidManager.findUuid("Cat")));
    }

    @Test
    void aBannedPlayerIsFoundEvenIfSomeoneOnlineTookTheirName() {
        assertEquals(this.stored, this.read(this.uuidManager.findStoredUuid("Ben")));
    }

    @Test
    void namesKeepTheirOrderAndListUnknownPlayers() {
        UUID unknown = UUID.randomUUID();

        Map<UUID, String> names = this.read(this.uuidManager.findNames(List.of(unknown, this.stored)));

        assertEquals(List.of(unknown, this.stored), List.copyOf(names.keySet()));
        assertEquals(Arrays.asList(null, "Ann"), names.values().stream().toList());
    }

}
