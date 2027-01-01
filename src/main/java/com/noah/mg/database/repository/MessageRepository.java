package com.noah.mg.database.repository;

import java.util.List;

/** Messages are keyed by their type name, e.g. "motd". */
public interface MessageRepository {

    /** @return the stored messages for the type, or an empty list. Never {@code null}. */
    List<String> findAll(String type) throws RepositoryException;

    void add(String type, String message) throws RepositoryException;

    void remove(String type, String message) throws RepositoryException;

}
