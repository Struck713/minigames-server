package com.noah.mg.database.mongo;

import com.mongodb.client.model.UpdateOptions;
import org.bson.Document;

import java.util.UUID;

public class Queries {

    public static final UpdateOptions UPSERT = new UpdateOptions().upsert(true);

    public static Document pushData(UUID sender, Object data, String list) {
        Document update = new Document();
        update.put("$setOnInsert", new Document("uuid", sender.toString()));
        update.put("$push", new Document(list, data));
        return update;
    }

    public static Document pullData(Object data, String list) {
        return new Document("$pull", new Document(list, data.toString()));
    }

    public static Document elementMatch(String key, Object value) {
        return new Document(key, new Document("$elemMatch", new Document("$eq", value)));
    }

    public static Document set(Document document) {
        return new Document("$set", document);
    }

    public static Document unset(String key) {
        return new Document("$unset", new Document(key, ""));
    }

}
