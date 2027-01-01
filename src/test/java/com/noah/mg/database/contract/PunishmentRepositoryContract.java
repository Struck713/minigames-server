package com.noah.mg.database.contract;

import com.noah.mg.database.repository.RepositoryException;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentData;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public abstract class PunishmentRepositoryContract extends StoreContract {

    private static Punishment punishment(Punishment.Type type, String reason) {
        return new Punishment(UUID.randomUUID(), "Admin", type, reason, null, new Date());
    }

    @Test
    void unknownPlayerHasNoPunishments() {
        PunishmentData data = store.punishments().find(uuid());
        assertFalse(data.isBanned());
        assertFalse(data.isMuted());
        assertTrue(data.getWarnings().isEmpty());
    }

    @Test
    void banCanBeSetAndRevoked() {
        UUID id = storedPlayer();
        store.punishments().setBan(id, punishment(Punishment.Type.BAN, "hacking"));

        assertTrue(store.punishments().find(id).isBanned());
        assertEquals("hacking", store.punishments().find(id).getBan().getReason());

        store.punishments().clearBan(id);
        assertFalse(store.punishments().find(id).isBanned());
    }

    @Test
    void muteCanBeSetAndRevoked() {
        UUID id = storedPlayer();
        store.punishments().setMute(id, punishment(Punishment.Type.MUTED, "spam"));

        assertTrue(store.punishments().find(id).isMuted());

        store.punishments().clearMute(id);
        assertFalse(store.punishments().find(id).isMuted());
    }

    @Test
    void warningsAccumulate() {
        UUID id = storedPlayer();
        store.punishments().addWarning(id, punishment(Punishment.Type.WARNING, "one"));
        store.punishments().addWarning(id, punishment(Punishment.Type.WARNING, "two"));

        assertEquals(2, store.punishments().find(id).getWarnings().size());
    }

    @Test
    void punishingAnUnknownPlayerThrows() {
        UUID unknown = uuid();
        assertThrows(RepositoryException.class,
                () -> store.punishments().setBan(unknown, punishment(Punishment.Type.BAN, "hacking")));
        assertThrows(RepositoryException.class,
                () -> store.punishments().setMute(unknown, punishment(Punishment.Type.MUTED, "spam")));
        assertThrows(RepositoryException.class,
                () -> store.punishments().addWarning(unknown, punishment(Punishment.Type.WARNING, "one")));
        assertNull(store.players().find(unknown));
    }

}
