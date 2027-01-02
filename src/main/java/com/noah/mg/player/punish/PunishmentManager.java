package com.noah.mg.player.punish;

import com.noah.mg.database.repository.PunishmentRepository;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

public class PunishmentManager {

    private PunishmentRepository repository;
    private PlayerManager playerManager;

    public PunishmentManager(PunishmentRepository repository, PlayerManager playerManager) {
        this.repository = repository;
        this.playerManager = playerManager;
    }

    public PunishmentData load(SlimePlayer target) {
        return this.load(target.getUUID());
    }

    /** Puts the stored mute on a player who has just joined. */
    public void restoreMute(SlimePlayer target) {
        target.setMute(this.load(target.getUUID()).getMute());
    }

    public PunishmentData load(UUID uuid) {
        return this.repository.find(uuid);
    }

    public Punishment createBan(SlimePlayer player, UUID target, String reason, Instant expiration) {
        Punishment punishment = new Punishment(
                player.getUUID(),
                player.getDisplayName(),
                Punishment.Type.BAN,
                reason,
                expiration == null ? null : Date.from(expiration),
                new Date()
        );
        this.repository.setBan(target, punishment);
        return punishment;
    }

    public void revokeBan(UUID target) {
        this.repository.clearBan(target);
    }

    public Punishment createMute(SlimePlayer player, UUID target, String reason, Instant expiration) {
        Punishment punishment = new Punishment(
                player.getUUID(),
                player.getDisplayName(),
                Punishment.Type.MUTED,
                reason,
                expiration == null ? null : Date.from(expiration),
                new Date()
        );
        this.repository.setMute(target, punishment);
        this.updateOnlineMute(target, punishment);
        return punishment;
    }

    public void revokeMute(UUID target) {
        this.repository.clearMute(target);
        this.updateOnlineMute(target, null);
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

    private void updateOnlineMute(UUID target, Punishment mute) {
        SlimePlayer online = this.playerManager.getByUUID(target);
        if (online != null) online.setMute(mute);
    }

}
