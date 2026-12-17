package com.noah.mg.database.mongo;

import com.noah.mg.database.repository.*;

public class MongoDataStore implements DataStore {

    private final Database database;
    private final PlayerRepository players;
    private final NameRepository names;
    private final StatisticsRepository statistics;
    private final KitRepository kits;
    private final CosmeticRepository cosmetics;
    private final FriendRepository friends;
    private final PunishmentRepository punishments;
    private final LogRepository logs;
    private final MessageRepository messages;

    public MongoDataStore(String url, String databaseName) {
        this.database = new Database(url, databaseName);
        this.players = new MongoPlayerRepository(this.database);
        this.names = new MongoNameRepository(this.database);
        this.statistics = new MongoStatisticsRepository(this.database);
        this.kits = new MongoKitRepository(this.database);
        this.cosmetics = new MongoCosmeticRepository(this.database);
        this.friends = new MongoFriendRepository(this.database);
        this.punishments = new MongoPunishmentRepository(this.database);
        this.logs = new MongoLogRepository(this.database);
        this.messages = new MongoMessageRepository(this.database);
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

    @Override
    public void close() {
        this.database.close();
    }

}
