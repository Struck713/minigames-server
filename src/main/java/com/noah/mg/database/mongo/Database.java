package com.noah.mg.database.mongo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

/** Owns the MongoDB client for one database. */
public class Database {

    private final MongoClient client;
    private final String databaseName;

    public Database(String url, String databaseName) {
        this.databaseName = databaseName;
        System.setProperty("DEBUG.MONGO", "false");
        this.client = MongoClients.create(url);
    }

    public void close() {
        this.client.close();
    }

    public MongoCollection<Document> get(String collection) {
        MongoDatabase database = this.client.getDatabase(this.databaseName);
        return database.getCollection(collection);
    }

}
