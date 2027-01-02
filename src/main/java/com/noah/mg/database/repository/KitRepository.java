package com.noah.mg.database.repository;

import java.util.List;
import java.util.UUID;

public interface KitRepository {

    /** Default kit (may be {@code null}) and owned kit names for one game. Never returns {@code null}. */
    OwnedKits find(UUID uuid, String game) throws RepositoryException;

    void addOwned(UUID uuid, String game, String kit) throws RepositoryException;

    /**
     * Takes {@code price} coins and adds the kit in one transaction.
     *
     * @param balance the player's current balance. The stored one can be behind it, so it is replaced.
     * @return {@code false}, changing nothing, if the balance is too low or the kit is already owned.
     */
    boolean purchase(UUID uuid, String game, String kit, int balance, int price) throws RepositoryException;

    record OwnedKits(String defaultKit, List<String> owned) { }

}
