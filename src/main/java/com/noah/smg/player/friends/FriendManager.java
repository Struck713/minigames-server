package com.noah.smg.player.friends;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.smg.database.Database;
import com.noah.smg.database.Serializable;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import org.bson.Document;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class FriendManager {

    private Database database;

    public FriendManager(Database database) {
        this.database = database;
    }

    public FriendData load(PlayerData player) {
        UUID uuid = player.getUUID();
        final MongoCollection<Document> friendsCollection = this.database.get("friends");
        Document friendDataDocument = friendsCollection.find(new Document("uuid", uuid.toString())).first();
        FriendData friendData = Serializable.from(
                friendsCollection,
                friendDataDocument,
                new FriendData(uuid, null, null, null)
        );

        return friendData;
    }

    public void sendFriendRequest(PlayerData player, PlayerData target) {
        this.sendFriendRequest(player, target.getUUID(), target.getName());
        target.sendMessage(Lang.get("Friends", "%s sent you a friend request.", player.getName()));
    }

    public void sendFriendRequest(PlayerData player, UUID uuid, String name) {
        final MongoCollection<Document> friendsCollection = this.database.get("friends");

        UUID senderUUID = player.getUUID();
        friendsCollection.updateOne(Filters.eq("uuid", senderUUID.toString()), push(senderUUID, uuid, "sentRequests"), Database.UPSERT);
        friendsCollection.updateOne(Filters.eq("uuid", uuid.toString()), push(uuid, senderUUID, "requests"), Database.UPSERT);
        player.sendMessage(Lang.get("Friends", "Sent a friend request to %s.", name));
    }

    public void acceptFriendRequest(PlayerData player, PlayerData target) {
        this.acceptFriendRequest(player, target.getUUID(), target.getName());
        target.sendMessage(Lang.get("Friends", "%s accepted your friend request.", player.getName()));
    }

    public void acceptFriendRequest(PlayerData player, UUID uuid, String name) {
        final MongoCollection<Document> friendsCollection = this.database.get("friends");

        UUID senderUUID = player.getUUID();
        friendsCollection.updateOne(Filters.eq("uuid", senderUUID.toString()), pull(uuid, "requests"));
        friendsCollection.updateOne(Filters.eq("uuid", uuid.toString()), pull(senderUUID, "sentRequests"));
        friendsCollection.updateOne(Filters.eq("uuid", senderUUID.toString()), push(senderUUID, uuid, "friends"), Database.UPSERT);
        friendsCollection.updateOne(Filters.eq("uuid", uuid.toString()), push(uuid, senderUUID, "friends"), Database.UPSERT);
        player.sendMessage(Lang.get("Friends", "You accepted the friend request from %s.", name));
    }

    public void removeFriend(PlayerData player, PlayerData target) {
        this.acceptFriendRequest(player, target.getUUID(), target.getName());
    }

    public void removeFriend(PlayerData player, UUID uuid, String name) {
        final MongoCollection<Document> friendsCollection = this.database.get("friends");

        UUID senderUUID = player.getUUID();
        friendsCollection.updateOne(Filters.eq("uuid", senderUUID.toString()), pull(uuid, "friends"));
        friendsCollection.updateOne(Filters.eq("uuid", uuid.toString()), pull(senderUUID, "friends"));
        player.sendMessage(Lang.get("Friends", "You removed %s from your friends list.", name));
    }

//    public boolean hasSentRequest(PlayerData player, PlayerData target) {
//        return this.hasSentRequest(player, target.getUUID());
//    }
//
//    public boolean hasSentRequest(PlayerData playerData, UUID uuid) {
//        UUID senderUUID = playerData.getUUID();
//        final MongoCollection<Document> friendsCollection = this.database.get("friends");
//        return friendsCollection.find(Filters.and(Filters.eq("uuid", senderUUID.toString()), Filters.eq("sentRequests", uuid.toString()))).first() != null;
//    }
//
//    public boolean hasRequest(PlayerData player, PlayerData target) {
//        return this.hasRequest(player, target.getUUID());
//    }
//
//    public boolean hasRequest(PlayerData playerData, UUID uuid) {
//        UUID senderUUID = playerData.getUUID();
//        final MongoCollection<Document> friendsCollection = this.database.get("friends");
//        return friendsCollection.find(Filters.and(Filters.eq("uuid", senderUUID.toString()), Filters.eq("requests", uuid.toString()))).first() != null;
//    }
//
//    public boolean hasFriend(PlayerData player, PlayerData target) {
//        return this.hasFriend(player, target.getUUID());
//    }
//
//    public boolean hasFriend(PlayerData playerData, UUID uuid) {
//        UUID senderUUID = playerData.getUUID();
//        final MongoCollection<Document> friendsCollection = this.database.get("friends");
//        return friendsCollection.find(Filters.and(Filters.eq("uuid", senderUUID.toString()), Filters.eq("friends", uuid.toString()))).first() != null;
//    }

    private Document push(UUID sender, UUID target, String list) {
        Document update = new Document();
        update.put("$setOnInsert", new Document("uuid", sender.toString()));
        update.put("$push", new Document(list, target.toString()));
        return update;
    }

    private Document pull(UUID uuid, String list) {
        return new Document("$pull", new Document(list, uuid.toString()));
    }

}
