package com.noah.smg.database;

import com.noah.smg.Hub;
import org.bson.Document;

public interface Serializable {

    default Document serialize() {
        String rawJson = Hub.GSON.toJson(this);
        return Document.parse(rawJson);
    }

}
