package com.noah.mg.database.postgres;

import com.noah.mg.database.repository.FriendRepository;
import com.noah.mg.player.friends.FriendData;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

class PostgresFriendRepository implements FriendRepository {

    private final DataSource dataSource;
    private final PostgresPlayerRepository playersRepository;

    PostgresFriendRepository(DataSource dataSource, PostgresPlayerRepository playersRepository) {
        this.dataSource = dataSource;
        this.playersRepository = playersRepository;
    }

    @Override
    public FriendData find(UUID uuid) {
        return Db.read(this.dataSource, connection -> {
            // A player with no stored row has no friend data at all, matching the Mongo behaviour.
            if (!this.playersRepository.exists(connection, uuid)) return null;

            List<UUID> friends;
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT CASE WHEN player_a = ? THEN player_b ELSE player_a END
                    FROM friendships WHERE player_a = ? OR player_b = ?
                    """)) {
                statement.setObject(1, uuid);
                statement.setObject(2, uuid);
                statement.setObject(3, uuid);
                friends = readUuids(statement);
            }

            List<UUID> requests;
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT sender FROM friend_requests WHERE target = ?")) {
                statement.setObject(1, uuid);
                requests = readUuids(statement);
            }

            List<UUID> sentRequests;
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT target FROM friend_requests WHERE sender = ?")) {
                statement.setObject(1, uuid);
                sentRequests = readUuids(statement);
            }

            return new FriendData(uuid, friends, requests, sentRequests);
        });
    }

    @Override
    public void sendRequest(UUID sender, UUID target) {
        Db.write(this.dataSource, connection -> {
            this.playersRepository.ensureExists(connection, sender);
            this.playersRepository.ensureExists(connection, target);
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
            this.playersRepository.ensureExists(connection, accepter);
            this.playersRepository.ensureExists(connection, requester);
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

    /** Runs the query and returns the UUIDs in its first column. */
    private static List<UUID> readUuids(PreparedStatement statement) throws SQLException {
        List<UUID> uuids = new ArrayList<>();
        try (ResultSet rs = statement.executeQuery()) {
            while (rs.next()) uuids.add(rs.getObject(1, UUID.class));
        }
        return uuids;
    }

}
