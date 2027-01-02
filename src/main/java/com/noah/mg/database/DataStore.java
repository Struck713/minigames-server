package com.noah.mg.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.postgresql.ds.PGSimpleDataSource;

import java.sql.SQLException;

/** Owns the connection pool and the repositories that share it. */
public final class DataStore implements AutoCloseable {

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

    private DataStore(HikariDataSource dataSource) {
        this.dataSource = dataSource;
        this.players = new PlayerRepository(dataSource);
        this.names = new NameRepository(dataSource);
        this.statistics = new StatisticsRepository(dataSource);
        this.kits = new KitRepository(dataSource);
        this.cosmetics = new CosmeticRepository(dataSource);
        this.friends = new FriendRepository(dataSource);
        this.punishments = new PunishmentRepository(dataSource);
        this.logs = new LogRepository(dataSource, this.players);
        this.messages = new MessageRepository(dataSource);
        this.parkour = new ParkourRepository(dataSource);
    }

    /**
     * Connects, applies any pending migrations and returns a ready store.
     * Throws {@link SQLException} if the database is unreachable or a migration fails.
     */
    public static DataStore open(String jdbcUrl, String user, String password) throws SQLException {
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
            return new DataStore(pool);
        } catch (SQLException | RuntimeException e) {
            pool.close();
            throw e;
        }
    }

    public PlayerRepository players() { return this.players; }
    public NameRepository names() { return this.names; }
    public StatisticsRepository statistics() { return this.statistics; }
    public KitRepository kits() { return this.kits; }
    public CosmeticRepository cosmetics() { return this.cosmetics; }
    public FriendRepository friends() { return this.friends; }
    public PunishmentRepository punishments() { return this.punishments; }
    public LogRepository logs() { return this.logs; }
    public MessageRepository messages() { return this.messages; }
    public ParkourRepository parkour() { return this.parkour; }

    @Override
    public void close() {
        this.dataSource.close();
    }

}
