package com.noah.mg.database.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.noah.mg.database.repository.FriendRepository;
import com.noah.mg.player.friends.FriendData;
import org.bson.Document;

import java.util.UUID;

class MongoFriendRepository implements FriendRepository {

    private final Database database;

    MongoFriendRepository(Database database) {
        this.database = database;
    }

    private MongoCollection<Document> friends() {
        return this.database.get("friends");
    }

    @Override
    public FriendData find(UUID uuid) {
        Document document = this.friends().find(new Document("uuid", uuid.toString())).first();
        if (document == null) return null;
        return MongoCodec.decode(document, FriendData.class);
    }

    @Override
    public void sendRequest(UUID sender, UUID target) {
        MongoCollection<Document> friends = this.friends();
        friends.updateOne(Filters.eq("uuid", sender.toString()), Queries.pushData(sender, target.toString(), "sentRequests"), Queries.UPSERT);
        friends.updateOne(Filters.eq("uuid", target.toString()), Queries.pushData(target, sender.toString(), "requests"), Queries.UPSERT);
    }

    @Override
    public void acceptRequest(UUID accepter, UUID requester) {
        MongoCollection<Document> friends = this.friends();
        friends.updateOne(Filters.eq("uuid", accepter.toString()), Queries.pullData(requester.toString(), "requests"));
        friends.updateOne(Filters.eq("uuid", requester.toString()), Queries.pullData(accepter.toString(), "sentRequests"));
        friends.updateOne(Filters.eq("uuid", accepter.toString()), Queries.pushData(accepter, requester.toString(), "friends"), Queries.UPSERT);
        friends.updateOne(Filters.eq("uuid", requester.toString()), Queries.pushData(requester, accepter.toString(), "friends"), Queries.UPSERT);
    }

    @Override
    public void remove(UUID player, UUID other) {
        MongoCollection<Document> friends = this.friends();
        friends.updateOne(Filters.eq("uuid", player.toString()), Queries.pullData(other.toString(), "friends"));
        friends.updateOne(Filters.eq("uuid", other.toString()), Queries.pullData(player.toString(), "friends"));
    }

}
