package com.noah.mg.database.postgres;

import com.noah.mg.database.repository.FriendRepository;
import com.noah.mg.player.friends.FriendData;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

class PostgresFriendRepository implements FriendRepository {

    private final DataSource dataSource;

    PostgresFriendRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public FriendData find(UUID uuid) {
        return Db.read(this.dataSource, connection -> {
            // A player with no stored row has no friend data at all, matching the Mongo behaviour.
            if (!PlayerRows.exists(connection, uuid)) return null;

            List<UUID> friends = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT CASE WHEN player_a = ? THEN player_b ELSE player_a END
                    FROM friendships WHERE player_a = ? OR player_b = ?
                    """)) {
                statement.setObject(1, uuid);
                statement.setObject(2, uuid);
                statement.setObject(3, uuid);
                readUuids(statement, friends);
            }

            List<UUID> requests = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT sender FROM friend_requests WHERE target = ?")) {
                statement.setObject(1, uuid);
                readUuids(statement, requests);
            }

            List<UUID> sentRequests = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT target FROM friend_requests WHERE sender = ?")) {
                statement.setObject(1, uuid);
                readUuids(statement, sentRequests);
            }

            return new FriendData(uuid, friends, requests, sentRequests);
        });
    }

    @Override
    public void sendRequest(UUID sender, UUID target) {
        Db.write(this.dataSource, connection -> {
            PlayerRows.ensureExists(connection, sender);
            PlayerRows.ensureExists(connection, target);
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO friend_requests (sender, target) VALUES (?, ?) ON CONFLICT DO NOTHING")) {
                statement.setObject(1, sender);
                statement.setObject(2, target);
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void acceptRequest(UUID accepter, UUID requester) {
        Db.write(this.dataSource, connection -> {
            PlayerRows.ensureExists(connection, accepter);
            PlayerRows.ensureExists(connection, requester);
            try (PreparedStatement delete = connection.prepareStatement(
                    "DELETE FROM friend_requests WHERE sender = ? AND target = ?");
                 PreparedStatement insert = connection.prepareStatement("""
                    INSERT INTO friendships (player_a, player_b)
                    VALUES (LEAST(?::uuid, ?::uuid), GREATEST(?::uuid, ?::uuid))
                    ON CONFLICT DO NOTHING
                    """)) {
                delete.setObject(1, requester);
                delete.setObject(2, accepter);
                delete.executeUpdate();

                insert.setObject(1, accepter);
                insert.setObject(2, requester);
                insert.setObject(3, accepter);
                insert.setObject(4, requester);
                insert.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void remove(UUID player, UUID other) {
        Db.write(this.dataSource, connection -> {
            try (PreparedStatement statement = connection.prepareStatement("""
                    DELETE FROM friendships
                    WHERE player_a = LEAST(?::uuid, ?::uuid) AND player_b = GREATEST(?::uuid, ?::uuid)
                    """)) {
                statement.setObject(1, player);
                statement.setObject(2, other);
                statement.setObject(3, player);
                statement.setObject(4, other);
                statement.executeUpdate();
            }
            return null;
        });
    }

    private static void readUuids(PreparedStatement statement, List<UUID> into) throws SQLException {
        try (ResultSet rs = statement.executeQuery()) {
            while (rs.next()) into.add(rs.getObject(1, UUID.class));
        }
    }

}
