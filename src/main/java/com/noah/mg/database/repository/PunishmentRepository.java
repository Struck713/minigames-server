package com.noah.mg.database.repository;

import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentData;

import java.util.UUID;

public interface PunishmentRepository {

    /** @return the stored punishments, or {@code null} if the player has none. */
    PunishmentData find(UUID uuid);

    void setBan(UUID uuid, Punishment ban);
    void clearBan(UUID uuid);

    void setMute(UUID uuid, Punishment mute);
    void clearMute(UUID uuid);

    void addWarning(UUID uuid, Punishment warning);

}
