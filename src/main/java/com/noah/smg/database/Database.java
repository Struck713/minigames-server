package com.noah.smg.database;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.UpdateOptions;
import com.noah.smg.Hub;
import org.bson.Document;
import org.bukkit.plugin.java.JavaPlugin;

public class Database {

    public static final UpdateOptions UPSERT = new UpdateOptions().upsert(true);

    public static Document elementMatch(String key, Object value) {
        return new Document(key, new Document("$elemMatch", new Document("$eq", value)));
    }

    public static Document set(Document document) {
        return new Document("$set", document);
    }

    private JavaPlugin plugin;
    private MongoClient client;
    private String databaseName;
    private String url;

    public Database(Hub plugin, String databaseName, String password) {
        this.plugin = plugin;
        this.databaseName = databaseName;
        this.url = "mongodb+srv://user:" + password + "@main.vf7r7xt.mongodb.net/?retryWrites=true&w=majority";

        System.setProperty("DEBUG.MONGO", "true");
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
