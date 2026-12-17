package com.noah.mg.migration;

import java.sql.SQLException;

/**
 * Entry point for {@code ./gradlew importMongo}. Exits 0 when the import is committed or a dry
 * run finishes, 1 when rows were rejected and nothing was written, and 2 for bad arguments.
 */
public final class MongoImport {

    private MongoImport() { }

    public static void main(String[] args) throws SQLException {
        ImportOptions options;
        try {
            options = ImportOptions.parse(args);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.err.println(ImportOptions.usage());
            System.exit(2);
            return;
        }

        ImportReport report = Importer.run(options);
        System.out.print(report.render());

        if (report.hasRejections()) {
            System.out.println("Import stopped: fix the rejected rows, then run it again. Nothing was written.");
            System.exit(1);
        }
        System.out.println(options.dryRun() ? "Dry run complete: everything was rolled back." : "Import committed.");
    }

}
