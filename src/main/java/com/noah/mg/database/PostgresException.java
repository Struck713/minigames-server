package com.noah.mg.database;


/** A {@link RepositoryException} caused by a failed JDBC call. */
public class PostgresException extends RepositoryException {

    public PostgresException(String message, Throwable cause) {
        super(message, cause);
    }

}
