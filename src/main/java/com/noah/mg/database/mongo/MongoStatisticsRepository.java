package com.noah.mg.database.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.repository.StatisticsRepository;
import com.noah.mg.player.StatisticsManager.GameStatistics;
import com.noah.mg.player.StatisticsManager.RewardsStatistics;
import com.noah.mg.player.StatisticsManager.TimeStatistics;
import org.bson.Document;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

class MongoStatisticsRepository implements StatisticsRepository {

    private static final String TIME = "time";
    private static final String REWARDS = "rewards";
    private static final String GAME = "game";

    private final Database database;

    MongoStatisticsRepository(Database database) {
        this.database = database;
    }

    private MongoCollection<Document> statistics() {
        return this.database.get("statistics");
    }

    /** Returns the player's statistics document, creating an empty one if it is missing. */
    private Document load(UUID uuid) {
        MongoCollection<Document> collection = this.statistics();
        Document document = collection.find(Filters.eq("uuid", uuid.toString())).first();
        if (document == null) {
            document = new Document("uuid", uuid.toString());
            collection.insertOne(document);
        }
        return document;
    }

    private void set(UUID uuid, String key, Object value) {
        this.statistics().updateOne(
                Filters.eq("uuid", uuid.toString()),
                new Document("$set", new Document(key, value)),
                Queries.UPSERT
        );
    }

    @Override
    public TimeStatistics findTime(UUID uuid) {
        Document document = this.load(uuid).get(TIME, Document.class);
        if (document == null) return new TimeStatistics(0, 0);
        return MongoCodec.decode(document, TimeStatistics.class);
    }

    @Override
    public void saveTime(UUID uuid, TimeStatistics stats) {
        this.set(uuid, TIME, MongoCodec.encode(stats));
    }

    @Override
    public RewardsStatistics findRewards(UUID uuid) {
        Document document = this.load(uuid).get(REWARDS, Document.class);
        if (document == null) return new RewardsStatistics(0, 0, 0);
        return MongoCodec.decode(document, RewardsStatistics.class);
    }

    @Override
    public void saveRewards(UUID uuid, RewardsStatistics stats) {
        this.set(uuid, REWARDS, MongoCodec.encode(stats));
    }

    @Override
    public GameStatistics findGame(UUID uuid, String game) {
        Document games = this.load(uuid).get(GAME, Document.class);
        if (games == null) return new GameStatistics(0, 0);

        Document document = games.get(game, Document.class);
        if (document == null) return new GameStatistics(0, 0);
        return MongoCodec.decode(document, GameStatistics.class);
    }

    @Override
    public Map<String, GameStatistics> findGames(UUID uuid) {
        Map<String, GameStatistics> stats = new HashMap<>();
        Document games = this.load(uuid).get(GAME, Document.class);
        if (games == null) return stats;

        for (String game : games.keySet()) {
            stats.put(game, MongoCodec.decode(games.get(game, Document.class), GameStatistics.class));
        }
        return stats;
    }

    @Override
    public void recordResult(UUID uuid, String game, boolean won) {
        GameStatistics stats = this.findGame(uuid, game);
        stats.add(won);
        this.set(uuid, GAME + "." + game, MongoCodec.encode(stats));
    }

}
