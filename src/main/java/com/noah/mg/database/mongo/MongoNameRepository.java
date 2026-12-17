package com.noah.mg.database.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.repository.NameRepository;
import org.bson.Document;

import java.util.UUID;

class MongoNameRepository implements NameRepository {

    private final Database database;

    MongoNameRepository(Database database) {
        this.database = database;
    }

    private MongoCollection<Document> names() {
        return this.database.get("names");
    }

    @Override
    public String findName(UUID uuid) {
        Document document = this.names().find(new Document("uuid", uuid.toString())).first();
        if (document == null) return null;
        return document.getString("name");
    }

    @Override
    public UUID findUuid(String name) {
        Document document = this.names().find(new Document("name", name)).first();
        if (document == null) return null;
        return UUID.fromString(document.getString("uuid"));
    }

    @Override
    public void insert(UUID uuid, String name) {
        this.names().insertOne(new Document()
                .append("uuid", uuid.toString())
                .append("name", name)
                .append("previous", java.util.Collections.emptyList()));
    }

    @Override
    public void rename(UUID uuid, String previousName, String newName) {
        Document update = new Document();
        update.put("$push", new Document("previous", previousName));
        update.put("$set", new Document("name", newName));
        this.names().updateOne(Filters.eq("uuid", uuid.toString()), update);
    }

}
