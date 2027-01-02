package com.noah.mg.player.punish;

import org.bukkit.ChatColor;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PunishmentTest {

    private static final Instant NOW = Instant.parse("2027-01-01T12:00:00Z");

    private static Punishment mute(Instant expiration) {
        return new Punishment(UUID.randomUUID(), "Admin", Punishment.Type.MUTED, "spam",
                expiration == null ? null : Date.from(expiration), Date.from(NOW));
    }

    @Test
    void punishmentWithoutExpiryStaysActive() {
        assertTrue(mute(null).isActive(NOW.plusSeconds(1_000_000_000L)));
    }

    @Test
    void punishmentLapsesAtItsExpiry() {
        assertTrue(mute(NOW).isActive(NOW.minusMillis(1)));
        assertFalse(mute(NOW).isActive(NOW));
        assertFalse(mute(NOW).isActive(NOW.plusMillis(1)));
    }

    @Test
    void expiredPunishmentsNoLongerBanOrMute() {
        Punishment expired = mute(Instant.now().minusSeconds(60));
        PunishmentData data = new PunishmentData(expired, expired, List.of());
        assertFalse(data.isBanned());
        assertFalse(data.isMuted());
    }

    @Test
    void noticeNamesThePunishment() {
        String notice = ChatColor.stripColor(mute(null).toString());
        assertTrue(notice.contains("MUTE\n"));
        assertTrue(notice.contains("You were muted by Admin for\n\"spam\""));
    }

    @Test
    void permanentExpiryIsDescribedAsSuch() {
        assertEquals("does not expire", Punishment.describeExpiry(null, NOW, ZoneId.of("US/Eastern")));
    }

    @Test
    void expiryIsDescribedWithTimeZoneAndTimeLeft() {
        Date expiration = Date.from(NOW.plusSeconds(7 * 86400));
        assertEquals("expires in 7 days, on 01-08-2027 07:00 EST",
                Punishment.describeExpiry(expiration, NOW.plusMillis(5), ZoneId.of("US/Eastern")));
    }

}
