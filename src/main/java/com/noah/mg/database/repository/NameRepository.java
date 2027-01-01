package com.noah.mg.database.repository;

import java.util.UUID;

public interface NameRepository {

    /** @return the current name, or {@code null} if the UUID is unknown. */
    String findName(UUID uuid) throws RepositoryException;

    /** @return the UUID for an exact name match, or {@code null}. */
    UUID findUuid(String name) throws RepositoryException;

    void insert(UUID uuid, String name) throws RepositoryException;

    /** Moves {@code previousName} into the history and sets {@code newName} as current. */
    void rename(UUID uuid, String previousName, String newName) throws RepositoryException;

}
