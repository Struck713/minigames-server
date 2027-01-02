package com.noah.mg.database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Connections, transactions and statements for the repositories. Holds no queries. */
final class Db {

    @FunctionalInterface
    interface Work<T> {
        T apply(Connection connection) throws SQLException;
    }

    /** Reads the row the result set is on. */
    @FunctionalInterface
    interface Row<T> {
        T read(ResultSet resultSet) throws SQLException;
    }

    private Db() { }

    /** @return every row, in the order the query gives them. */
    static <T> List<T> query(DataSource dataSource, String sql, Row<T> row, Object... parameters) {
        return read(dataSource, connection -> {
            try (PreparedStatement statement = prepare(connection, sql, parameters);
                 ResultSet resultSet = statement.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (resultSet.next()) rows.add(row.read(resultSet));
                return rows;
            }
        });
    }

    /** @return the first row, or {@code null} if there is none. */
    static <T> T queryFirst(DataSource dataSource, String sql, Row<T> row, Object... parameters) {
        List<T> rows = query(dataSource, sql, row, parameters);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    /**
     * Runs one statement in a transaction of its own.
     *
     * @return the number of rows it changed.
     */
    static int execute(DataSource dataSource, String sql, Object... parameters) {
        return write(dataSource, connection -> execute(connection, sql, parameters));
    }

    /** Runs one statement of a larger {@link #write}. */
    static int execute(Connection connection, String sql, Object... parameters) throws SQLException {
        try (PreparedStatement statement = prepare(connection, sql, parameters)) {
            return statement.executeUpdate();
        }
    }

    private static PreparedStatement prepare(Connection connection, String sql, Object... parameters) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        try {
            for (int i = 0; i < parameters.length; i++) statement.setObject(i + 1, parameters[i]);
            return statement;
        } catch (SQLException | RuntimeException e) {
            statement.close();
            throw e;
        }
    }

    /** Runs a read with auto-commit, on a connection taken from the pool. */
    static <T> T read(DataSource dataSource, Work<T> work) {
        try (Connection connection = dataSource.getConnection()) {
            return work.apply(connection);
        } catch (SQLException e) {
            throw new RepositoryException("Database read failed", e);
        }
    }

    /** Runs a write in one transaction: all of it commits, or none of it does. */
    static <T> T write(DataSource dataSource, Work<T> work) {
        try (Connection connection = dataSource.getConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            Exception failure = null;
            try {
                T result = work.apply(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                failure = e;
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    // Keep the original failure as the primary cause; the rollback error is secondary.
                    e.addSuppressed(rollbackFailure);
                }
                throw e;
            } finally {
                try {
                    connection.setAutoCommit(autoCommit);
                } catch (SQLException resetFailure) {
                    // On a broken connection the reset fails too; it must not replace the error that broke it.
                    if (failure == null) throw resetFailure;
                    failure.addSuppressed(resetFailure);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Database write failed", e);
        }
    }

}
