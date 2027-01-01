package com.noah.mg.player.punish;

import com.noah.mg.database.repository.PunishmentRepository;
import com.noah.mg.player.SlimePlayer;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.UUID;

public class PunishmentManager {

    private PunishmentRepository repository;

    public PunishmentManager(PunishmentRepository repository) {
        this.repository = repository;
    }

    public PunishmentData load(SlimePlayer target) {
        return this.load(target.getUUID());
    }

    public PunishmentData load(UUID uuid) {
        PunishmentData stored = this.repository.find(uuid);
        return stored == null ? new PunishmentData() : stored;
    }

    public Punishment createBan(SlimePlayer player, UUID target, String reason, LocalDateTime expiration) {
        Punishment punishment = new Punishment(
                player.getUUID(),
                player.getDisplayName(),
                Punishment.Type.BAN,
                reason,
                expiration == null ? null : Date.from(expiration.toInstant(ZoneOffset.UTC)),
                new Date()
        );
        this.repository.setBan(target, punishment);
        return punishment;
    }

    public void revokeBan(UUID target) {
        this.repository.clearBan(target);
    }

    public Punishment createMute(SlimePlayer player, UUID target, String reason, LocalDateTime expiration) {
        Punishment punishment = new Punishment(
                player.getUUID(),
                player.getDisplayName(),
                Punishment.Type.MUTED,
                reason,
                expiration == null ? null : Date.from(expiration.toInstant(ZoneOffset.UTC)),
                new Date()
        );
        this.repository.setMute(target, punishment);
        return punishment;
    }

    public void revokeMute(UUID target) {
        this.repository.clearMute(target);
    }

    public Punishment createWarning(SlimePlayer player, UUID target, String reason) {
        Punishment punishment = new Punishment(
                player.getUUID(),
                player.getDisplayName(),
                Punishment.Type.WARNING,
                reason,
                null,
                new Date()
        );
        this.repository.addWarning(target, punishment);
        return punishment;
    }

}
