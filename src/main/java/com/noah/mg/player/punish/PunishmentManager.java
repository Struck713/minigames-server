package com.noah.mg.player.punish;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.PunishmentRepository;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import lombok.Getter;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import java.util.function.Consumer;

public class PunishmentManager {

    private PunishmentRepository repository;
    private PlayerManager playerManager;
    @Getter private final DatabaseExecutor database;

    public PunishmentManager(PunishmentRepository repository, PlayerManager playerManager, DatabaseExecutor database) {
        this.repository = repository;
        this.playerManager = playerManager;
        this.database = database;
    }

    public PunishmentData load(SlimePlayer target) {
        return this.load(target.getUUID());
    }

    public PunishmentData load(UUID uuid) {
        return this.repository.find(uuid);
    }

    public void createBan(SlimePlayer player, UUID target, String reason, Instant expiration, Consumer<Punishment> created) {
        Punishment punishment = newPunishment(Punishment.Type.BAN, player, reason, expiration);
        this.write(player, "ban " + target, () -> this.repository.setBan(target, punishment), () -> created.accept(punishment));
    }

    public void revokeBan(SlimePlayer issuer, UUID target, Runnable revoked) {
        this.write(issuer, "unban " + target, () -> this.repository.clearBan(target), revoked);
    }

    public void createMute(SlimePlayer player, UUID target, String reason, Instant expiration, Consumer<Punishment> created) {
        Punishment punishment = newPunishment(Punishment.Type.MUTED, player, reason, expiration);
        this.write(player, "mute " + target, () -> this.repository.setMute(target, punishment), () -> {
            this.updateOnlineMute(target, punishment);
            created.accept(punishment);
        });
    }

    public void revokeMute(SlimePlayer issuer, UUID target, Runnable revoked) {
        this.write(issuer, "unmute " + target, () -> this.repository.clearMute(target), () -> {
            this.updateOnlineMute(target, null);
            revoked.run();
        });
    }

    public void createWarning(SlimePlayer player, UUID target, String reason, Consumer<Punishment> created) {
        Punishment punishment = newPunishment(Punishment.Type.WARNING, player, reason, null);
        this.write(player, "warn " + target, () -> this.repository.addWarning(target, punishment), () -> created.accept(punishment));
    }

    /** @param expiration {@code null} if permanent */
    private static Punishment newPunishment(Punishment.Type type, SlimePlayer issuer, String reason, Instant expiration) {
        return new Punishment(issuer.getUUID(), issuer.getDisplayName(), type, reason,
                expiration == null ? null : Date.from(expiration), new Date());
    }

    private void updateOnlineMute(UUID target, Punishment mute) {
        SlimePlayer online = this.playerManager.getByUUID(target);
        if (online != null) online.setMute(mute);
    }

    /** The issuer is told if the write fails, so that they do not believe it happened. */
    private void write(SlimePlayer issuer, String description, Runnable write, Runnable done) {
        this.database.call(description, () -> {
            write.run();
            return null;
        }, ignored -> done.run(), failure -> issuer.sendMessage(Lang.wrong("Punish", "Could not " + description + ".")));
    }

}
