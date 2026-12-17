package com.noah.mg.database.mongo;

import com.noah.mg.Hub;
import org.bson.Document;

/** Maps domain objects to and from the BSON documents stored in MongoDB. */
final class MongoCodec {

    private MongoCodec() { }

    static <T> T decode(Document document, Class<T> type) {
        return Hub.GSON.fromJson(document.toJson(), type);
    }

    static Document encode(Object value) {
        return Document.parse(Hub.GSON.toJson(value));
    }

}
