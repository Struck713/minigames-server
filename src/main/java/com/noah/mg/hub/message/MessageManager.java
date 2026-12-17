package com.noah.mg.hub.message;

import com.noah.mg.database.repository.MessageRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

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

    private MessageRepository repository;
    private java.util.Map<MessageType, List<String>> messages;
    private Random random;

    public MessageManager(MessageRepository repository) {
        this.repository = repository;
        this.messages = new HashMap<>();
        this.random = new Random();

        if (!this.messages.isEmpty()) this.messages.clear();

        MessageType.forEach(type -> {
            List<String> items = this.repository.findAll(type.getName());
            if (items == null) return;
            this.messages.put(type, new ArrayList<>(items));
        });
    }

    public void add(MessageType type, String message) {
        List<String> items = this.messages.getOrDefault(type, new ArrayList<>());
        items.add(message);
        this.messages.put(type, items);
        this.repository.add(type.getName(), message);
    }

    public void remove(MessageType type, String message) {
        List<String> items = this.messages.get(type);
        if (items == null || items.isEmpty()) return;
        if (!items.remove(message)) return;
        this.messages.put(type, items);

        this.repository.remove(type.getName(), message);
    }

    public String get(MessageType type) {
        List<String> items = this.getAll(type);
        if (items.isEmpty()) return "";
        return items.get(this.random.nextInt(items.size()));
    }

    public List<String> getAll(MessageType type) {
        return this.messages.getOrDefault(type, new ArrayList<>());
    }

}
