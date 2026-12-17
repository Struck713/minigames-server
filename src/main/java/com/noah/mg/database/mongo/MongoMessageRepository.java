package com.noah.mg.database.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.repository.MessageRepository;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

class MongoMessageRepository implements MessageRepository {

    private final Database database;

    MongoMessageRepository(Database database) {
        this.database = database;
    }

    private MongoCollection<Document> messages() {
        return this.database.get("messages");
    }

    @Override
    public List<String> findAll(String type) {
        Document document = this.messages().find(new Document("type", type)).first();
        if (document == null) return new ArrayList<>();

        List<String> items = document.getList("items", String.class);
        return items == null ? new ArrayList<>() : new ArrayList<>(items);
    }

    @Override
    public void add(String type, String message) {
        this.messages().updateOne(
                Filters.eq("type", type),
                new Document("$push", new Document("items", message)),
                Queries.UPSERT
        );
    }

    @Override
    public void remove(String type, String message) {
        this.messages().updateOne(
                Filters.eq("type", type),
                new Document("$pull", new Document("items", message))
        );
    }

}
