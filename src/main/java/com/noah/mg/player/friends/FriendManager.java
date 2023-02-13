package com.noah.mg.player.friends;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.Database;
import com.noah.mg.database.Queries;
import com.noah.mg.database.Serializable;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.Lang;
import org.bson.Document;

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
        return Serializable.from(
                friendsCollection,
                friendDataDocument,
                new FriendData(uuid, null, null, null)
        );
    }

    public void sendFriendRequest(PlayerData player, PlayerData target) {
        this.sendFriendRequest(player, target.getUUID(), target.getName());
        target.sendMessage(Lang.get("Friends", "%s sent you a friend request.", player.getName()));
    }

    public void sendFriendRequest(PlayerData player, UUID uuid, String name) {
        final MongoCollection<Document> friendsCollection = this.database.get("friends");

        UUID senderUUID = player.getUUID();
        friendsCollection.updateOne(Filters.eq("uuid", senderUUID.toString()), Queries.pushData(senderUUID, uuid.toString(), "sentRequests"), Queries.UPSERT);
        friendsCollection.updateOne(Filters.eq("uuid", uuid.toString()), Queries.pushData(uuid, senderUUID.toString(), "requests"), Queries.UPSERT);
        player.sendMessage(Lang.get("Friends", "Sent a friend request to %s.", name));
    }

    public void acceptFriendRequest(PlayerData player, PlayerData target) {
        this.acceptFriendRequest(player, target.getUUID(), target.getName());
        target.sendMessage(Lang.get("Friends", "%s accepted your friend request.", player.getName()));
    }

    public void acceptFriendRequest(PlayerData player, UUID uuid, String name) {
        final MongoCollection<Document> friendsCollection = this.database.get("friends");

        UUID senderUUID = player.getUUID();
        friendsCollection.updateOne(Filters.eq("uuid", senderUUID.toString()), Queries.pullData(uuid.toString(), "requests"));
        friendsCollection.updateOne(Filters.eq("uuid", uuid.toString()), Queries.pullData(senderUUID.toString(), "sentRequests"));
        friendsCollection.updateOne(Filters.eq("uuid", senderUUID.toString()), Queries.pushData(senderUUID, uuid.toString(), "friends"), Queries.UPSERT);
        friendsCollection.updateOne(Filters.eq("uuid", uuid.toString()), Queries.pushData(uuid, senderUUID.toString(), "friends"), Queries.UPSERT);
        player.sendMessage(Lang.get("Friends", "You accepted the friend request from %s.", name));
    }

    public void removeFriend(PlayerData player, PlayerData target) {
        this.acceptFriendRequest(player, target.getUUID(), target.getName());
    }

    public void removeFriend(PlayerData player, UUID uuid, String name) {
        final MongoCollection<Document> friendsCollection = this.database.get("friends");

        UUID senderUUID = player.getUUID();
        friendsCollection.updateOne(Filters.eq("uuid", senderUUID.toString()), Queries.pullData(uuid.toString(), "friends"));
        friendsCollection.updateOne(Filters.eq("uuid", uuid.toString()), Queries.pullData(senderUUID.toString(), "friends"));
        player.sendMessage(Lang.get("Friends", "You removed %s from your friends list.", name));
    }

}
