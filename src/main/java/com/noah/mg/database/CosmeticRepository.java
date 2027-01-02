package com.noah.mg.database;

import com.noah.mg.cosmetics.Cosmetic;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;

public class CosmeticRepository {

    private final DataSource dataSource;

    public CosmeticRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** Active cosmetic name per type. Types with no active cosmetic are absent. */
    public Map<Cosmetic.Type, String> findActive(UUID uuid) {
        Map<Cosmetic.Type, String> active = new EnumMap<>(Cosmetic.Type.class);
        Db.query(this.dataSource, "SELECT type, name FROM player_active_cosmetics WHERE player = ?",
                row -> new Cosmetic.Serialized(row.getString("name"), Cosmetic.Type.valueOf(row.getString("type"))), uuid)
                .forEach(stored -> active.put(stored.getType(), stored.getName()));
        return active;
    }

    public void saveActive(UUID uuid, Map<Cosmetic.Type, String> active) {
        Db.write(this.dataSource, connection -> {
            Db.execute(connection, "DELETE FROM player_active_cosmetics WHERE player = ?", uuid);
            for (Map.Entry<Cosmetic.Type, String> entry : active.entrySet()) {
                Db.execute(connection, "INSERT INTO player_active_cosmetics (player, type, name) VALUES (?, ?, ?)",
                        uuid, entry.getKey().name(), entry.getValue());
            }
            return null;
        });
    }

    public List<Cosmetic.Serialized> findOwned(UUID uuid) {
        return Db.query(this.dataSource, "SELECT name, type FROM player_cosmetics WHERE player = ? ORDER BY seq",
                row -> new Cosmetic.Serialized(row.getString("name"), Cosmetic.Type.valueOf(row.getString("type"))),
                uuid);
    }

    public List<String> findOwnedNames(UUID uuid, Cosmetic.Type type) {
        return Db.query(this.dataSource, "SELECT name FROM player_cosmetics WHERE player = ? AND type = ? ORDER BY seq",
                row -> row.getString("name"),
                uuid, type.name());
    }

    public boolean owns(UUID uuid, Cosmetic cosmetic) {
        return !Db.query(this.dataSource, "SELECT name FROM player_cosmetics WHERE player = ? AND type = ? AND name = ?",
                row -> row.getString("name"),
                uuid, cosmetic.getType().name(), cosmetic.getName()).isEmpty();
    }

    public void addOwned(UUID uuid, Cosmetic cosmetic) {
        Db.execute(this.dataSource, "INSERT INTO player_cosmetics (player, type, name) VALUES (?, ?, ?) ON CONFLICT DO NOTHING",
                uuid, cosmetic.getType().name(), cosmetic.getName());
    }

}
