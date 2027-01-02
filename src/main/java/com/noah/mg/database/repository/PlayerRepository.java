package com.noah.mg.database.repository;

import com.noah.mg.player.SlimePlayer;

import java.util.UUID;

public interface PlayerRepository {

    /** @return the stored player, or {@code null} if none exists. */
    SlimePlayer find(UUID uuid) throws RepositoryException;

    void save(SlimePlayer player) throws RepositoryException;

    /** Adds to the stored balance; negative takes away. For a player who is no longer in memory. */
    void addCoins(UUID uuid, int coins) throws RepositoryException;

}
