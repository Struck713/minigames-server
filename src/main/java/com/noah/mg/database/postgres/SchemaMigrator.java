package com.noah.mg.database.postgres;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Comparator;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Applies the numbered SQL files under {@code db/} on the classpath, in order.
 * Each file runs in one transaction together with its version record, and an
 * advisory lock stops two servers from migrating at the same time.
 *
 * <p>To change the schema, add the next file, such as {@code 002_add_guilds.sql}; it is picked up
 * by name. Never edit one that has been applied.
 */
public final class SchemaMigrator {

    private static final String DIRECTORY = "db";
    private static final Pattern FILE_NAME = Pattern.compile("(\\d+)_\\w+\\.sql");

    /**
     * Names the advisory lock. Postgres identifies these locks by number only, so the name is hashed
     * into one. Every server must use the same name, or they would not wait for each other.
     */
    private static final String LOCK_NAME = "minigames:schema_version";

    record Migration(int version, String fileName) { }

    private SchemaMigrator() { }

    public static void migrate(DataSource dataSource) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                migrate(connection);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private static void migrate(Connection connection) throws SQLException {
        // Take the lock before touching schema_version. Two servers starting together
        // would otherwise race on CREATE TABLE IF NOT EXISTS, which is not safe concurrently.
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT pg_advisory_xact_lock(hashtextextended(?, 0))")) {
            statement.setString(1, LOCK_NAME);
            statement.execute();
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS schema_version ("
                    + "version integer PRIMARY KEY, applied_at timestamptz NOT NULL DEFAULT now())");
        }

        int current;
        try (Statement statement = connection.createStatement();
             var rs = statement.executeQuery("SELECT COALESCE(MAX(version), 0) FROM schema_version")) {
            rs.next();
            current = rs.getInt(1);
        }

        ClassLoader loader = SchemaMigrator.class.getClassLoader();
        for (Migration migration : discover(loader)) {
            if (migration.version() <= current) continue;
            try (Statement statement = connection.createStatement()) {
                statement.execute(read(loader, migration.fileName()));
                statement.execute("INSERT INTO schema_version (version) VALUES (" + migration.version() + ")");
            }
        }
    }

    /**
     * Lists the migrations in version order. Fails if there are none, or if the versions are not
     * exactly 1, 2, 3 and so on, because a gap or duplicate means a file is missing or misnumbered.
     */
    static List<Migration> discover(ClassLoader loader) throws SQLException {
        List<Migration> migrations = fileNames(loader).stream()
                .map(FILE_NAME::matcher)
                .filter(Matcher::matches)
                .map(matcher -> new Migration(Integer.parseInt(matcher.group(1)), matcher.group()))
                .sorted(Comparator.comparingInt(Migration::version))
                .toList();

        List<Integer> versions = migrations.stream().map(Migration::version).toList();
        List<Integer> expected = IntStream.rangeClosed(1, migrations.size()).boxed().toList();
        if (migrations.isEmpty() || !versions.equals(expected)) {
            throw new SQLException("Migrations in " + DIRECTORY + "/ must be numbered 1, 2, 3...; found " + migrations);
        }
        return migrations;
    }

    /** File names directly inside the migration directory, whether it is in a jar or on disk. */
    private static List<String> fileNames(ClassLoader loader) throws SQLException {
        URL url = loader.getResource(DIRECTORY);
        if (url == null) throw new SQLException("Missing migration directory " + DIRECTORY + "/");
        try {
            if (url.openConnection() instanceof JarURLConnection connection) {
                // Without this the jar is shared with the class loader, and closing it would break class loading.
                connection.setUseCaches(false);
                String prefix = DIRECTORY + "/";
                try (JarFile jar = connection.getJarFile()) {
                    return jar.stream()
                            .map(JarEntry::getName)
                            .filter(name -> name.startsWith(prefix))
                            .map(name -> name.substring(prefix.length()))
                            .toList();
                }
            }
            try (Stream<Path> files = Files.list(Path.of(url.toURI()))) {
                return files.map(file -> file.getFileName().toString()).toList();
            }
        } catch (IOException | URISyntaxException e) {
            throw new SQLException("Could not list migrations in " + url, e);
        }
    }

    private static String read(ClassLoader loader, String fileName) throws SQLException {
        String path = DIRECTORY + "/" + fileName;
        try (InputStream in = loader.getResourceAsStream(path)) {
            if (in == null) throw new SQLException("Missing migration resource " + path);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SQLException("Could not read migration " + path, e);
        }
    }

}
