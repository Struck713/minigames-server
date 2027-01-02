package com.noah.mg.database.postgres;

import com.noah.mg.database.repository.*;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.postgresql.ds.PGSimpleDataSource;

import java.sql.SQLException;

/** Owns the connection pool and the Postgres implementation of every repository. */
public final class PostgresDataStore implements DataStore {

    private final HikariDataSource dataSource;
    private final PlayerRepository players;
    private final NameRepository names;
    private final StatisticsRepository statistics;
    private final KitRepository kits;
    private final CosmeticRepository cosmetics;
    private final FriendRepository friends;
    private final PunishmentRepository punishments;
    private final LogRepository logs;
    private final MessageRepository messages;
    private final ParkourRepository parkour;

    private PostgresDataStore(HikariDataSource dataSource) {
        this.dataSource = dataSource;
        PostgresPlayerRepository playersRepository = new PostgresPlayerRepository(dataSource);
        this.players = playersRepository;
        this.names = new PostgresNameRepository(dataSource);
        this.statistics = new PostgresStatisticsRepository(dataSource);
        this.kits = new PostgresKitRepository(dataSource);
        this.cosmetics = new PostgresCosmeticRepository(dataSource);
        this.friends = new PostgresFriendRepository(dataSource);
        this.punishments = new PostgresPunishmentRepository(dataSource);
        this.logs = new PostgresLogRepository(dataSource, playersRepository);
        this.messages = new PostgresMessageRepository(dataSource);
        this.parkour = new PostgresParkourRepository(dataSource);
    }

    /**
     * Connects, applies any pending migrations and returns a ready store.
     * Throws {@link SQLException} if the database is unreachable or a migration fails.
     */
    public static PostgresDataStore open(String jdbcUrl, String user, String password) throws SQLException {
        // Passing the DataSource directly avoids DriverManager lookups, which fail inside plugin classloaders.
        PGSimpleDataSource source = new PGSimpleDataSource();
        source.setUrl(jdbcUrl);
        source.setUser(user);
        source.setPassword(password);

        HikariConfig config = new HikariConfig();
        config.setDataSource(source);
        config.setPoolName("minigames-db");
        config.setMaximumPoolSize(8);

        HikariDataSource pool = new HikariDataSource(config);
        try {
            SchemaMigrator.migrate(pool);
            return new PostgresDataStore(pool);
        } catch (SQLException | RuntimeException e) {
            pool.close();
            throw e;
        }
    }

    @Override public PlayerRepository players() { return this.players; }
    @Override public NameRepository names() { return this.names; }
    @Override public StatisticsRepository statistics() { return this.statistics; }
    @Override public KitRepository kits() { return this.kits; }
    @Override public CosmeticRepository cosmetics() { return this.cosmetics; }
    @Override public FriendRepository friends() { return this.friends; }
    @Override public PunishmentRepository punishments() { return this.punishments; }
    @Override public LogRepository logs() { return this.logs; }
    @Override public MessageRepository messages() { return this.messages; }
    @Override public ParkourRepository parkour() { return this.parkour; }

    @Override
    public void close() {
        this.dataSource.close();
    }

}
