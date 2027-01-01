package com.noah.mg.database.postgres;

import com.noah.mg.database.postgres.SchemaMigrator.Migration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class SchemaMigratorTest {

    @TempDir
    Path temp;

    private static List<Migration> discover(Path root) throws IOException, SQLException {
        // No parent, so only the given root is searched and not the project's own db/ directory.
        try (URLClassLoader loader = new URLClassLoader(new URL[]{root.toUri().toURL()}, null)) {
            return SchemaMigrator.discover(loader);
        }
    }

    private Path directoryWith(String... fileNames) throws IOException {
        Path db = Files.createDirectories(this.temp.resolve("classes/db"));
        for (String fileName : fileNames) Files.createFile(db.resolve(fileName));
        return db.getParent();
    }

    @Test
    void findsTheProjectsOwnMigrations() throws SQLException {
        assertEquals(new Migration(1, "001_initial.sql"),
                SchemaMigrator.discover(SchemaMigrator.class.getClassLoader()).getFirst());
    }

    @Test
    void listsADirectoryInVersionOrderAndIgnoresOtherFiles() throws Exception {
        Path root = directoryWith("002_second.sql", "001_first.sql", "README.md");

        assertEquals(List.of(new Migration(1, "001_first.sql"), new Migration(2, "002_second.sql")), discover(root));
    }

    @Test
    void listsAJarBecauseThatIsHowThePluginShips() throws Exception {
        Path jar = this.temp.resolve("plugin.jar");
        try (OutputStream file = Files.newOutputStream(jar); JarOutputStream out = new JarOutputStream(file)) {
            for (String entry : List.of("db/", "db/002_second.sql", "db/001_first.sql", "other/003_third.sql")) {
                out.putNextEntry(new JarEntry(entry));
                out.closeEntry();
            }
        }

        assertEquals(List.of(new Migration(1, "001_first.sql"), new Migration(2, "002_second.sql")), discover(jar));
    }

    @Test
    void rejectsGapsDuplicatesAndAnEmptyDirectory() throws Exception {
        Path root = directoryWith();
        assertThrows(SQLException.class, () -> discover(root));

        Files.createFile(root.resolve("db/001_first.sql"));
        Files.createFile(root.resolve("db/003_third.sql"));
        assertThrows(SQLException.class, () -> discover(root));

        Files.createFile(root.resolve("db/002_second.sql"));
        assertEquals(3, discover(root).size());

        Files.createFile(root.resolve("db/002_again.sql"));
        assertThrows(SQLException.class, () -> discover(root));
    }

}
