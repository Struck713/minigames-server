package com.noah.mg.database.repository;

import java.util.List;
import java.util.UUID;

public interface KitRepository {

    /** Default kit (may be {@code null}) and owned kit names for one game. Never returns {@code null}. */
    OwnedKits find(UUID uuid, String game) throws RepositoryException;

    void addOwned(UUID uuid, String game, String kit) throws RepositoryException;

    record OwnedKits(String defaultKit, List<String> owned) { }

}
