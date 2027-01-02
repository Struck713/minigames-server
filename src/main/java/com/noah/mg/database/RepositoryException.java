package com.noah.mg.database;

/**
 * Thrown by repository methods when the database fails or rejects a write, such as one for
 * a player that is not stored.
 *
 * <p>Unchecked, because most callers can only let it propagate. Finding nothing is not a
 * failure: reads report that through their return value, and removing something absent does nothing.
 */
public class RepositoryException extends RuntimeException {

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }

}
