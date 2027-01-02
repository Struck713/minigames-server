package com.noah.mg.player.punish;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.PunishmentRepository;
import com.noah.mg.player.LoginData;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.statistics.StatisticsManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class PunishmentManagerTest {

    private static class InMemoryPunishments extends PunishmentRepository {
        private final Map<UUID, Punishment> mutes = new HashMap<>();

        InMemoryPunishments() { super(null); }

        @Override public PunishmentData find(UUID uuid) { return new PunishmentData(null, this.mutes.get(uuid), List.of()); }
        @Override public void setBan(UUID uuid, Punishment ban) { }
        @Override public void clearBan(UUID uuid) { }
        @Override public void setMute(UUID uuid, Punishment mute) { this.mutes.put(uuid, mute); }
        @Override public void clearMute(UUID uuid) { this.mutes.remove(uuid); }
        @Override public void addWarning(UUID uuid, Punishment warning) { }
    }

    private final Map<UUID, SlimePlayer> onlinePlayers = new HashMap<>();
    // Callbacks run on the database thread here, so waiting for the queue waits for them too.
    private final DatabaseExecutor database = new DatabaseExecutor(Runnable::run, Logger.getLogger("PunishmentManagerTest"));
    private final PlayerManager playerManager = new PlayerManager(null, null, null, null, null) {
        @Override
        public SlimePlayer getByUUID(UUID uuid) { return onlinePlayers.get(uuid); }
    };
    private final PunishmentManager punishmentManager = new PunishmentManager(new InMemoryPunishments(), this.playerManager, this.database);
    private final SlimePlayer staff = new SlimePlayer(UUID.randomUUID());

    @AfterEach
    void stopDatabase() { this.database.shutdown(); }

    private void waitForDatabase() { this.database.submit(() -> null).join(); }

    private SlimePlayer online() {
        SlimePlayer player = new SlimePlayer(UUID.randomUUID());
        this.onlinePlayers.put(player.getUUID(), player);
        return player;
    }

    @Test
    void mutingAndUnmutingAnOnlinePlayerAppliesImmediately() {
        SlimePlayer target = online();

        this.punishmentManager.createMute(this.staff, target.getUUID(), "spam", null, mute -> { });
        this.waitForDatabase();
        assertTrue(target.isMuted());

        this.punishmentManager.revokeMute(this.staff, target.getUUID(), () -> { });
        this.waitForDatabase();
        assertFalse(target.isMuted());
    }

    @Test
    void onlinePlayersMuteLapsesAtItsExpiry() {
        SlimePlayer target = online();

        this.punishmentManager.createMute(this.staff, target.getUUID(), "spam", Instant.now().minusSeconds(1), mute -> { });
        this.waitForDatabase();

        assertFalse(target.isMuted());
    }

    @Test
    void storedMuteIsRestoredOnJoin() {
        StatisticsManager statisticsManager = new StatisticsManager(null, null) {
            @Override
            public void setTimeStatistics(SlimePlayer player, TimeStatistics stats) { }
        };
        PlayerManager joiningPlayers = new PlayerManager(null, null, null, statisticsManager, this.database);
        Punishment mute = new Punishment(this.staff.getUUID(), "Staff", Punishment.Type.MUTED, "spam",
                Date.from(Instant.now().plusSeconds(60)), new Date());

        SlimePlayer joining = joiningPlayers.load(null, new LoginData(new SlimePlayer(UUID.randomUUID()),
                new StatisticsManager.TimeStatistics(0, 0), new PunishmentData(null, mute, List.of()), List.of()));

        assertTrue(joining.isMuted());
    }

}
