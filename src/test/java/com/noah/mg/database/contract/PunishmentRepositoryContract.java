package com.noah.mg.database.contract;

import com.noah.mg.player.punish.Punishment;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public abstract class PunishmentRepositoryContract extends StoreContract {

    private static Punishment punishment(Punishment.Type type, String reason) {
        return new Punishment(UUID.randomUUID(), "Admin", type, reason, null, new Date());
    }

    @Test
    void findReturnsNullWhenAbsent() {
        assertNull(store.punishments().find(uuid()));
    }

    @Test
    void banCanBeSetAndRevoked() {
        UUID id = uuid();
        store.punishments().setBan(id, punishment(Punishment.Type.BAN, "hacking"));

        assertTrue(store.punishments().find(id).isBanned());
        assertEquals("hacking", store.punishments().find(id).getBan().getReason());

        store.punishments().clearBan(id);
        assertFalse(store.punishments().find(id).isBanned());
    }

    @Test
    void muteCanBeSetAndRevoked() {
        UUID id = uuid();
        store.punishments().setMute(id, punishment(Punishment.Type.MUTED, "spam"));

        assertTrue(store.punishments().find(id).isMuted());

        store.punishments().clearMute(id);
        assertFalse(store.punishments().find(id).isMuted());
    }

    @Test
    void warningsAccumulate() {
        UUID id = uuid();
        store.punishments().addWarning(id, punishment(Punishment.Type.WARNING, "one"));
        store.punishments().addWarning(id, punishment(Punishment.Type.WARNING, "two"));

        assertEquals(2, store.punishments().find(id).getWarnings().size());
    }

}
