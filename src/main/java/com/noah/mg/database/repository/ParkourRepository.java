package com.noah.mg.database.repository;

import java.util.UUID;

public interface ParkourRepository {

    /**
     * Records that the player has completed the course. Safe to call concurrently.
     *
     * @return true only for the first completion of this course by this player.
     */
    boolean recordFirstCompletion(UUID uuid, String course) throws RepositoryException;

}
