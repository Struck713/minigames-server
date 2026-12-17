package com.noah.mg.database.mongo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.noah.mg.database.repository.DataStore;
import org.bson.Document;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.List;
import java.util.UUID;

/** Shared MongoDB container and store factory for the Mongo contract tests. */
final class MongoContracts {

    private static final MongoDBContainer MONGO = new MongoDBContainer(DockerImageName.parse("mongo:7.0"));

    static {
        MONGO.start();
    }

    private MongoContracts() { }

    /** A store in a database of its own, with the message types seeded as empty lists. */
    static DataStore newStore() {
        String databaseName = "test_" + UUID.randomUUID().toString().replace("-", "");
        try (MongoClient client = MongoClients.create(MONGO.getConnectionString())) {
            var messages = client.getDatabase(databaseName).getCollection("messages");
            for (String type : List.of("motd", "changelog", "announcements")) {
                messages.insertOne(new Document("type", type).append("items", List.of()));
            }
        }
        return new MongoDataStore(MONGO.getConnectionString(), databaseName);
    }

}
