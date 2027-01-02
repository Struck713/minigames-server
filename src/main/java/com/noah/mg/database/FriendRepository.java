package com.noah.mg.database;

import com.noah.mg.player.friends.FriendData;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;

public class FriendRepository {

    private final DataSource dataSource;

    public FriendRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** @return the friend data, with empty lists if none is stored. Never {@code null}. */
    public FriendData find(UUID uuid) {
        List<UUID> friends = Db.query(this.dataSource, """
                SELECT CASE WHEN player_a = ? THEN player_b ELSE player_a END
                FROM friendships WHERE player_a = ? OR player_b = ?
                """, FriendRepository::readUuid, uuid, uuid, uuid);
        List<UUID> requests = Db.query(this.dataSource,
                "SELECT sender FROM friend_requests WHERE target = ?", FriendRepository::readUuid, uuid);
        List<UUID> sentRequests = Db.query(this.dataSource,
                "SELECT target FROM friend_requests WHERE sender = ?", FriendRepository::readUuid, uuid);
        return new FriendData(uuid, friends, requests, sentRequests);
    }

    public void sendRequest(UUID sender, UUID target) {
        Db.execute(this.dataSource, "INSERT INTO friend_requests (sender, target) VALUES (?, ?) ON CONFLICT DO NOTHING",
                sender, target);
    }

    public void acceptRequest(UUID accepter, UUID requester) {
        Db.write(this.dataSource, connection -> {
            Db.execute(connection, "DELETE FROM friend_requests WHERE sender = ? AND target = ?", requester, accepter);
            Db.execute(connection, """
                    INSERT INTO friendships (player_a, player_b)
                    VALUES (LEAST(?::uuid, ?::uuid), GREATEST(?::uuid, ?::uuid))
                    ON CONFLICT DO NOTHING
                    """, accepter, requester, accepter, requester);
            return null;
        });
    }

    /** Deletes the pending request {@code requester} sent to {@code denier}, if there is one. */
    public void denyRequest(UUID denier, UUID requester) {
        Db.execute(this.dataSource, "DELETE FROM friend_requests WHERE sender = ? AND target = ?", requester, denier);
    }

    public void remove(UUID player, UUID other) {
        Db.execute(this.dataSource, """
                DELETE FROM friendships
                WHERE player_a = LEAST(?::uuid, ?::uuid) AND player_b = GREATEST(?::uuid, ?::uuid)
                """, player, other, player, other);
    }

    private static UUID readUuid(ResultSet row) throws SQLException {
        return row.getObject(1, UUID.class);
    }

}
