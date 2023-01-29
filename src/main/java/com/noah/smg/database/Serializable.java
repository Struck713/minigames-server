package com.noah.smg.database;

import com.mongodb.client.MongoCollection;
import com.noah.smg.Hub;
import org.bson.Document;

public interface Serializable<T> {

    static <T extends Serializable> T from(MongoCollection<Document> collection, Document document, T defaultValue) {
        if (document == null) {
            collection.insertOne(defaultValue.serialize());
            return defaultValue;
        }
        String rawJson = document.toJson();
        return (T) Hub.GSON.fromJson(rawJson, defaultValue.getType());
    }

    static <T extends Serializable> T from(Document document, T defaultValue) {
        if (document == null) return defaultValue;
        String rawJson = document.toJson();
        return (T) Hub.GSON.fromJson(rawJson, defaultValue.getType());
    }

    default Document serialize() {
        String rawJson = Hub.GSON.toJson(this);
        return Document.parse(rawJson);
    }

    Class<T> getType();

}
