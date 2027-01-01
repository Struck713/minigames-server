package com.noah.mg.database.repository;

import com.noah.mg.player.punish.Punishment;
import com.noah.mg.player.punish.PunishmentData;

import java.util.UUID;

public interface PunishmentRepository {

    /** @return the stored punishments, empty if the player has none. Never {@code null}. */
    PunishmentData find(UUID uuid) throws RepositoryException;

    void setBan(UUID uuid, Punishment ban) throws RepositoryException;
    void clearBan(UUID uuid) throws RepositoryException;

    void setMute(UUID uuid, Punishment mute) throws RepositoryException;
    void clearMute(UUID uuid) throws RepositoryException;

    void addWarning(UUID uuid, Punishment warning) throws RepositoryException;

}
