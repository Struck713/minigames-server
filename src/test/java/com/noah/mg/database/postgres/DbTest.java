package com.noah.mg.database.postgres;

import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.BiPredicate;

import static org.junit.jupiter.api.Assertions.*;

class DbTest {

    /**
     * A data source whose one connection throws from the calls {@code fails} picks, as a connection
     * that dropped mid-transaction would. Every other call succeeds; auto-commit starts on.
     */
    private static DataSource connectionThatFails(BiPredicate<Method, Object[]> fails) {
        Connection connection = (Connection) Proxy.newProxyInstance(
                DbTest.class.getClassLoader(), new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                    if (fails.test(method, args)) throw new SQLException(method.getName() + " failed");
                    return method.getName().equals("getAutoCommit") ? Boolean.TRUE : null;
                });
        return (DataSource) Proxy.newProxyInstance(
                DbTest.class.getClassLoader(), new Class<?>[]{DataSource.class}, (proxy, method, args) -> {
                    if (method.getName().equals("getConnection")) return connection;
                    throw new UnsupportedOperationException(method.getName());
                });
    }

    /** The reset back to auto-commit in Db.write's finally block; setAutoCommit(false) still works. */
    private static boolean isReset(Method method, Object[] args) {
        return method.getName().equals("setAutoCommit") && Boolean.TRUE.equals(args[0]);
    }

    @Test
    void keepsTheOriginalErrorWhenRollbackAndResetFail() {
        DataSource dataSource = connectionThatFails((m, a) -> m.getName().equals("rollback") || isReset(m, a));
        SQLException original = new SQLException("duplicate key");

        PostgresException thrown = assertThrows(PostgresException.class, () -> Db.write(dataSource, c -> {
            throw original;
        }));

        assertSame(original, thrown.getCause());
        Throwable[] suppressed = original.getSuppressed();
        assertEquals(2, suppressed.length);
        assertEquals("rollback failed", suppressed[0].getMessage());
        assertEquals("setAutoCommit failed", suppressed[1].getMessage());
    }

    @Test
    void reportsTheResetFailureWhenNothingElseFailed() {
        DataSource dataSource = connectionThatFails(DbTest::isReset);

        PostgresException thrown = assertThrows(PostgresException.class, () -> Db.write(dataSource, c -> "ok"));

        assertEquals("setAutoCommit failed", thrown.getCause().getMessage());
    }

}
