package com.noah.smg.player.manager;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.noah.smg.database.Database;
import com.noah.smg.database.builder.QueryBuilder;
import com.noah.smg.database.builder.QueryType;
import com.noah.smg.database.builder.selector.SelectorPair;
import com.noah.smg.database.builder.selector.Selectors;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class UUIDManager {

    private Cache<UUID, String> uuidCache;
    private Database database;

    private final QueryBuilder SELECT_BY_UUID = new QueryBuilder(QueryType.SELECT)
            .dataTypes(Selectors.ALL)
            .table("Players")
            .wheres(
                    new SelectorPair("UUID")
            );

    private final QueryBuilder SELECT_BY_NAME = new QueryBuilder(QueryType.SELECT)
            .dataTypes(Selectors.ALL)
            .table("Players")
            .wheres(
                    new SelectorPair("Name")
            );

    public UUIDManager(Database database) {
        this.database = database;
        this.uuidCache = CacheBuilder
                .newBuilder()
                .initialCapacity(0)
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .build();
    }

    public String getName(UUID uuid) {

        Map<UUID, String> uuidMap = uuidCache.asMap();
        if (uuidMap.containsKey(uuid)) {
            return uuidMap.get(uuid);
        }

        try {
            PreparedStatement preparedStatement = SELECT_BY_UUID.makePreparedStatement(database.getConnection());
            preparedStatement.setString(1, uuid.toString());
            try (ResultSet rs = database.execute(QueryType.SELECT, preparedStatement)) {
                if (!rs.next()) {
                    return null;
                }
                String name = rs.getString("Name");
                uuidCache.put(uuid, name);
                return name;
            }
        } catch (SQLException e) {
            return null;
        }
    }

    public UUID getUUID(String name) {

        Map<UUID, String> uuidMap = uuidCache.asMap();
        if (uuidMap.containsValue(name)) {
            return uuidMap
                    .entrySet()
                    .stream()
                    .filter(e -> e.getValue().equalsIgnoreCase(name))
                    .findFirst()
                    .orElse(null)
                    .getKey();
        }

        try {
            PreparedStatement preparedStatement = SELECT_BY_NAME.makePreparedStatement(database.getConnection());
            preparedStatement.setString(1, name);
            try (ResultSet rs = database.execute(QueryType.SELECT, preparedStatement)) {
                if (!rs.next()) {
                    return null;
                }
                UUID uuid = UUID.fromString(rs.getString("UUID"));
                uuidCache.put(uuid, name);
                return uuid;
            }
        } catch (SQLException e) {
            return null;
        }
    }

}
