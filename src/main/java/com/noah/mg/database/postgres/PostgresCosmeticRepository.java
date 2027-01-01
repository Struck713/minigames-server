package com.noah.mg.database.postgres;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.database.repository.CosmeticRepository;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

class PostgresCosmeticRepository implements CosmeticRepository {

    private final DataSource dataSource;
    private final PostgresPlayerRepository playersRepository;

    PostgresCosmeticRepository(DataSource dataSource, PostgresPlayerRepository playersRepository) {
        this.dataSource = dataSource;
        this.playersRepository = playersRepository;
    }

    @Override
    public Map<Cosmetic.Type, String> findActive(UUID uuid) {
        return Db.read(this.dataSource, connection -> {
            Map<Cosmetic.Type, String> active = new EnumMap<>(Cosmetic.Type.class);
            try (var statement = connection.prepareStatement(
                    "SELECT type, name FROM player_active_cosmetics WHERE player = ?")) {
                statement.setObject(1, uuid);
                try (var rs = statement.executeQuery()) {
                    while (rs.next()) {
                        active.put(Cosmetic.Type.valueOf(rs.getString("type")), rs.getString("name"));
                    }
                }
            }
            return active;
        });
    }

    @Override
    public void saveActive(UUID uuid, Map<Cosmetic.Type, String> active) {
        Db.write(this.dataSource, connection -> {
            this.playersRepository.ensureExists(connection, uuid);
            try (var delete = connection.prepareStatement("DELETE FROM player_active_cosmetics WHERE player = ?");
                 var insert = connection.prepareStatement(
                         "INSERT INTO player_active_cosmetics (player, type, name) VALUES (?, ?, ?)")) {
                delete.setObject(1, uuid);
                delete.executeUpdate();

                for (Map.Entry<Cosmetic.Type, String> entry : active.entrySet()) {
                    insert.setObject(1, uuid);
                    insert.setString(2, entry.getKey().name());
                    insert.setString(3, entry.getValue());
                    insert.addBatch();
                }
                insert.executeBatch();
            }
            return null;
        });
    }

    @Override
    public List<Cosmetic.Serialized> findOwned(UUID uuid) {
        return Db.read(this.dataSource, connection -> {
            var owned = new ArrayList<Cosmetic.Serialized>();
            try (var statement = connection.prepareStatement(
                    "SELECT name, type FROM player_cosmetics WHERE player = ? ORDER BY seq")) {
                statement.setObject(1, uuid);
                try (var rs = statement.executeQuery()) {
                    while (rs.next()) {
                        owned.add(new Cosmetic.Serialized(rs.getString("name"), Cosmetic.Type.valueOf(rs.getString("type"))));
                    }
                }
            }
            return owned;
        });
    }

    @Override
    public List<String> findOwnedNames(UUID uuid, Cosmetic.Type type) {
        return Db.read(this.dataSource, connection -> {
            var names = new ArrayList<String>();
            try (var statement = connection.prepareStatement(
                    "SELECT name FROM player_cosmetics WHERE player = ? AND type = ? ORDER BY seq")) {
                statement.setObject(1, uuid);
                statement.setString(2, type.name());
                try (var rs = statement.executeQuery()) {
                    while (rs.next()) names.add(rs.getString(1));
                }
            }
            return names;
        });
    }

    @Override
    public boolean owns(UUID uuid, Cosmetic cosmetic) {
        return Db.read(this.dataSource, connection -> {
            try (var statement = connection.prepareStatement(
                    "SELECT 1 FROM player_cosmetics WHERE player = ? AND type = ? AND name = ?")) {
                statement.setObject(1, uuid);
                statement.setString(2, cosmetic.getType().name());
                statement.setString(3, cosmetic.getName());
                try (var rs = statement.executeQuery()) {
                    return rs.next();
                }
            }
        });
    }

    @Override
    public void addOwned(UUID uuid, Cosmetic cosmetic) {
        Db.write(this.dataSource, connection -> {
            this.playersRepository.ensureExists(connection, uuid);
            try (var statement = connection.prepareStatement(
                    "INSERT INTO player_cosmetics (player, type, name) VALUES (?, ?, ?) ON CONFLICT DO NOTHING")) {
                statement.setObject(1, uuid);
                statement.setString(2, cosmetic.getType().name());
                statement.setString(3, cosmetic.getName());
                statement.executeUpdate();
            }
            return null;
        });
    }

}
