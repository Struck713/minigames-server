package com.noah.mg.player.punish;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.repository.PunishmentRepository;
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
        Punishment punishment = new Punishment(
                player.getUUID(),
                player.getDisplayName(),
                Punishment.Type.BAN,
                reason,
                expiration == null ? null : Date.from(expiration),
                new Date()
        );
        this.write(player, "ban " + target, () -> this.repository.setBan(target, punishment), () -> created.accept(punishment));
    }

    public void revokeBan(SlimePlayer issuer, UUID target, Runnable revoked) {
        this.write(issuer, "unban " + target, () -> this.repository.clearBan(target), revoked);
    }

    public void createMute(SlimePlayer player, UUID target, String reason, Instant expiration, Consumer<Punishment> created) {
        Punishment punishment = new Punishment(
                player.getUUID(),
                player.getDisplayName(),
                Punishment.Type.MUTED,
                reason,
                expiration == null ? null : Date.from(expiration),
                new Date()
        );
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
        Punishment punishment = new Punishment(
                player.getUUID(),
                player.getDisplayName(),
                Punishment.Type.WARNING,
                reason,
                null,
                new Date()
        );
        this.write(player, "warn " + target, () -> this.repository.addWarning(target, punishment), () -> created.accept(punishment));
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
