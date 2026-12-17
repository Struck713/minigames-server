package com.noah.mg.migration;

import java.time.ZoneId;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Command-line options for the importer.
 *
 * <p>{@code --zone} is required: legacy punishment dates were written without a timezone,
 * so the zone the old server ran in has to be supplied.
 */
record ImportOptions(
        String mongoUrl,
        String mongoDatabase,
        String postgresUrl,
        String postgresUser,
        String postgresPassword,
        ZoneId zone,
        boolean dryRun
) {

    static ImportOptions parse(String... args) {
        Map<String, String> values = new HashMap<>();
        boolean dryRun = false;
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.equals("--dry-run")) {
                dryRun = true;
            } else if (arg.startsWith("--") && i + 1 < args.length) {
                values.put(arg.substring(2), args[++i]);
            } else {
                throw new IllegalArgumentException("Unknown or incomplete option: " + arg);
            }
        }

        String zone = values.get("zone");
        if (zone == null) {
            throw new IllegalArgumentException("--zone is required, e.g. --zone Europe/London. Punishment dates have no timezone.");
        }

        return new ImportOptions(
                values.getOrDefault("mongo-url", "mongodb://localhost:27017"),
                values.getOrDefault("mongo-db", "database"),
                values.getOrDefault("pg-url", "jdbc:postgresql://localhost:5433/minigames"),
                values.getOrDefault("pg-user", "minigames"),
                values.getOrDefault("pg-password", "minigames"),
                ZoneId.of(zone),
                dryRun
        );
    }

    static String usage() {
        return String.join("\n",
                "Usage: ./gradlew importMongo -PimportArgs=\"--zone <TZ> [options]\"",
                "  --zone <TZ>            required, timezone the old server ran in (e.g. Europe/London)",
                "  --mongo-url <url>      default mongodb://localhost:27017",
                "  --mongo-db <name>      default database",
                "  --pg-url <jdbc url>    default jdbc:postgresql://localhost:5433/minigames",
                "  --pg-user <user>       default minigames",
                "  --pg-password <pw>     default minigames",
                "  --dry-run              run everything, then roll back and print the report");
    }

    @Override
    public String toString() {
        return "ImportOptions" + Arrays.asList(mongoUrl, mongoDatabase, postgresUrl, zone, dryRun);
    }

}
