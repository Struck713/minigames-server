package com.noah.smg.player.manager;

import com.noah.smg.database.Database;
import com.noah.smg.database.builder.QueryBuilder;
import com.noah.smg.database.builder.QueryType;
import com.noah.smg.database.builder.selector.Selector;
import com.noah.smg.database.builder.selector.SelectorPair;
import com.noah.smg.database.builder.selector.Selectors;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.Rank;
import com.noah.smg.player.manager.level.LevelManager;
import com.noah.smg.util.Lang;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.UUID;

public class PlayerManager {

    private final QueryBuilder SELECT = new QueryBuilder(QueryType.SELECT)
            .dataTypes(Selectors.ALL)
            .table("Players")
            .wheres(
                    new SelectorPair("UUID")
            );

    private final QueryBuilder INSERT = new QueryBuilder(QueryType.INSERT)
            .table("Players")
            .values(
                    new Selector("?"),
                    new Selector("?"),
                    new Selector("?"),
                    new Selector("?"),
                    new Selector("?"),
                    new Selector("?")
            );

    private final QueryBuilder UPDATE = new QueryBuilder(QueryType.UPDATE)
            .table("Players")
            .set(
                    new SelectorPair("UUID"),
                    new SelectorPair("Name"),
                    new SelectorPair("Rank"),
                    new SelectorPair("Coins"),
                    new SelectorPair("Level"),
                    new SelectorPair("Exp")
            )
            .wheres(
                    new SelectorPair("UUID")
            );


    private Database database;
    private ArrayList<ConnectedPlayer> connectedPlayers;

    public PlayerManager(Database database) {
        this.database = database;
        this.connectedPlayers = new ArrayList<ConnectedPlayer>();
    }

    public ConnectedPlayer getByUUID(final UUID uuid) {
        for (final ConnectedPlayer player : this.connectedPlayers) {
            if (player.getUUID().equals(uuid)) {
                return player;
            }
        }
        return null;
    }

    public ConnectedPlayer getByPlayer(final Player player) {
        return this.getByUUID(player.getUniqueId());
    }

    public ConnectedPlayer getByName(final String name) {
        for (final ConnectedPlayer player : this.connectedPlayers) {
            final Player bukkitPlayer = player.getPlayer();
            if (bukkitPlayer.getName().equalsIgnoreCase(name)) {
                return player;
            }
        }
        return null;
    }

    public ConnectedPlayer load(UUID uuid, String name) throws SQLException {
        final Connection connection = database.getConnection();
        PreparedStatement statement = SELECT.makePreparedStatement(connection);
        statement.setString(1, uuid.toString());

        try (ResultSet rs = database.execute(QueryType.SELECT, statement)) {
            if (!rs.next()) {
                try (PreparedStatement insert = INSERT.makePreparedStatement(connection)) {
                    insert.setString(1, uuid.toString());
                    insert.setString(2, name);
                    insert.setInt(3, Rank.MEMBER.getPower());
                    insert.setInt(4, 0);
                    insert.setInt(5, 0);
                    insert.setInt(6, 0);

                    database.execute(QueryType.INSERT, insert);
                }

                ConnectedPlayer connectedPlayer = new ConnectedPlayer(
                        uuid,
                        Rank.MEMBER,
                        0,
                        new LevelManager(
                                uuid,
                                0,
                                0)
                );
                connectedPlayers.add(connectedPlayer);

                return connectedPlayer;
            }

            int rankPower = rs.getInt("Rank");
            Rank rank = Rank.getByPower(rankPower);

            ConnectedPlayer connectedPlayer = new ConnectedPlayer(
                    uuid,
                    rank,
                    rs.getInt("Coins"),
                    new LevelManager(
                            uuid,
                            rs.getInt("Level"),
                            rs.getInt("Exp"))
            );
            connectedPlayers.add(connectedPlayer);

            return connectedPlayer;
        }
    }

    public void save(final ConnectedPlayer player) {
        UUID uuid = player.getUUID();

        System.out.println(UPDATE.makeString());

        try (PreparedStatement statement = UPDATE.makePreparedStatement(database.getConnection())) {
            statement.setString(1, uuid.toString());
            statement.setString(2, player.getPlayer().getName());
            statement.setInt(3, player.getRank().getPower());
            statement.setInt(4, player.getCoins());

            LevelManager levelManager = player.getLevelManager();
            statement.setInt(5, levelManager.getLevel());
            statement.setInt(6, levelManager.getExp());

            statement.setString(7, uuid.toString());

            database.execute(QueryType.UPDATE, statement);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        connectedPlayers.remove(player);
    }

    public void sendStaffMessage(final Rank lowest, final String module, final String message) {
        final String staffMessage = Lang.get(ChatColor.RED + module, ChatColor.ITALIC + message);
        for (final ConnectedPlayer player : this.connectedPlayers) {
            if (player.getRank().getPower() > lowest.getPower()) {
                player.getPlayer().sendMessage(staffMessage);
            }
        }
    }

    public ArrayList<ConnectedPlayer> getConnectedPlayers() {
        return this.connectedPlayers;
    }
}
