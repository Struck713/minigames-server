package com.noah.mg.database.postgres;

/** Wraps a failed JDBC call. Repository methods do not declare checked exceptions. */
public class PostgresException extends RuntimeException {

    public PostgresException(String message, Throwable cause) {
        super(message, cause);
    }

}
