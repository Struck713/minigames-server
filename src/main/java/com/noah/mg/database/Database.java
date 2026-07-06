package com.noah.mg.database;

import org.bson.Document;
import org.bukkit.plugin.java.JavaPlugin;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.noah.mg.Hub;

public class Database {

    private JavaPlugin plugin;
    private MongoClient client;
    private String databaseName;
    private String url;

    public Database(Hub plugin, String databaseName, String password) {
        this.plugin = plugin;
        this.databaseName = databaseName;
        this.url = "mongodb://localhost:27017/" + databaseName;

        System.setProperty("DEBUG.MONGO", "false");
        this.connect();
    }

    public void connect() {
        if (this.client != null) return;
        this.client = MongoClients.create(this.url);
    }

    public void close() {
        this.client.close();
    }

    public MongoCollection<Document> get(String collection) {
        MongoDatabase database = this.client.getDatabase(this.databaseName);
        return database.getCollection(collection);
    }

}
