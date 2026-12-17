package com.noah.mg.player.punish;

import com.noah.mg.database.repository.PunishmentRepository;
import com.noah.mg.player.SlimePlayer;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.UUID;

public class PunishmentManager {

    private PunishmentRepository punishments;

    public PunishmentManager(PunishmentRepository punishments) {
        this.punishments = punishments;
    }

    public PunishmentData load(SlimePlayer target) {
        return this.load(target.getUUID());
    }

    public PunishmentData load(UUID uuid) {
        PunishmentData stored = this.punishments.find(uuid);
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
        this.punishments.setBan(target, punishment);
        return punishment;
    }

    public void revokeBan(UUID target) {
        this.punishments.clearBan(target);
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
        this.punishments.setMute(target, punishment);
        return punishment;
    }

    public void revokeMute(UUID target) {
        this.punishments.clearMute(target);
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
        this.punishments.addWarning(target, punishment);
        return punishment;
    }

}
