package com.noah.mg.player;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PendingLoginsTest {

    private final PendingLogins<String> pending = new PendingLogins<>(1_000);
    private final UUID uuid = UUID.randomUUID();

    @Test
    void aLoginIsTakenOnce() {
        this.pending.put(this.uuid, "data", 0);

        assertEquals("data", this.pending.take(this.uuid, 500));
        assertNull(this.pending.take(this.uuid, 500));
    }

    @Test
    void anExpiredOrDiscardedLoginIsGone() {
        this.pending.put(this.uuid, "data", 0);
        assertNull(this.pending.take(this.uuid, 1_000));

        this.pending.put(this.uuid, "data", 0);
        this.pending.discard(this.uuid);
        assertNull(this.pending.take(this.uuid, 0));
    }

}
