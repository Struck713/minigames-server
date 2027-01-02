package com.noah.mg.player.punish;

import com.noah.mg.database.repository.PunishmentRepository;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PunishmentManagerTest {

    private static class InMemoryPunishments implements PunishmentRepository {
        private final Map<UUID, Punishment> mutes = new HashMap<>();

        @Override public PunishmentData find(UUID uuid) { return new PunishmentData(null, this.mutes.get(uuid), List.of()); }
        @Override public void setBan(UUID uuid, Punishment ban) { }
        @Override public void clearBan(UUID uuid) { }
        @Override public void setMute(UUID uuid, Punishment mute) { this.mutes.put(uuid, mute); }
        @Override public void clearMute(UUID uuid) { this.mutes.remove(uuid); }
        @Override public void addWarning(UUID uuid, Punishment warning) { }
    }

    private final Map<UUID, SlimePlayer> onlinePlayers = new HashMap<>();
    private final PlayerManager playerManager = new PlayerManager(null, null, null, null) {
        @Override
        public SlimePlayer getByUUID(UUID uuid) { return onlinePlayers.get(uuid); }
    };
    private final PunishmentManager punishmentManager = new PunishmentManager(new InMemoryPunishments(), this.playerManager);
    private final SlimePlayer staff = new SlimePlayer(UUID.randomUUID());

    private SlimePlayer online() {
        SlimePlayer player = new SlimePlayer(UUID.randomUUID());
        this.onlinePlayers.put(player.getUUID(), player);
        return player;
    }

    @Test
    void mutingAndUnmutingAnOnlinePlayerAppliesImmediately() {
        SlimePlayer target = online();

        this.punishmentManager.createMute(this.staff, target.getUUID(), "spam", null);
        assertTrue(target.isMuted());

        this.punishmentManager.revokeMute(target.getUUID());
        assertFalse(target.isMuted());
    }

    @Test
    void onlinePlayersMuteLapsesAtItsExpiry() {
        SlimePlayer target = online();

        this.punishmentManager.createMute(this.staff, target.getUUID(), "spam", Instant.now().minusSeconds(1));

        assertFalse(target.isMuted());
    }

    @Test
    void storedMuteIsRestoredOnJoin() {
        UUID uuid = UUID.randomUUID();
        this.punishmentManager.createMute(this.staff, uuid, "spam", Instant.now().plusSeconds(60));
        SlimePlayer joining = new SlimePlayer(uuid);

        this.punishmentManager.restoreMute(joining);

        assertTrue(joining.isMuted());
    }

}
