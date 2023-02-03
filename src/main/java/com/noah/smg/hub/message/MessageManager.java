package com.noah.smg.hub.message;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.smg.database.Database;
import com.noah.smg.game.map.Map;
import com.noah.smg.util.Lang;
import org.bson.Document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class MessageManager {

    public enum MessageType {

        MOTD("motd"),
        CHANGELOG("changelog"),
        ANNOUNCEMENTS("announcements");

        private String name;

        MessageType(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        public static void forEach(Consumer<MessageType> consumer) {
            for (MessageType type : values()) consumer.accept(type);
        }

    }

    private Database database;
    private java.util.Map<MessageType, List<String>> messages;
    private Random random;

    public MessageManager(Database database) {
        this.database = database;
        this.messages = new HashMap<>();
        this.random = new Random();

        if (!this.messages.isEmpty()) this.messages.clear();

        MongoCollection<Document> messageCollection = this.database.get("messages");
        MessageType.forEach(type -> {
            Document typeDocument = messageCollection.find(new Document("type", type.getName())).first();
            List<String> items = typeDocument.getList("items", String.class);
            if (items == null) return;
            this.messages.put(type, new ArrayList<>(items));
        });
    }

    public void add(MessageType type, String message) {
        List<String> items = this.messages.getOrDefault(type, new ArrayList<>());
        items.add(message);
        this.messages.put(type, items);
        this.updateDatabase(type, message);
    }

    public void remove(MessageType type, String message) {
        List<String> items = this.messages.get(type);
        if (items == null || items.isEmpty()) return;
        if (!items.remove(message)) return;
        this.messages.put(type, items);

        this.updateDatabase(type, message);
    }

    public String get(MessageType type) {
        List<String> items = this.getAll(type);
        if (items.isEmpty()) return "";
        return items.get(this.random.nextInt(items.size()));
    }

    public List<String> getAll(MessageType type) {
        return this.messages.get(type);
    }

    private void updateDatabase(MessageType type, String message) {
        MongoCollection<Document> messageCollection = this.database.get("messages");
        Document update = new Document();
        update.put("$push", new Document("items", message));
        messageCollection.updateOne(Filters.eq("type", type.getName()), update);
    }

}
