package com.noah.smg.database;

import com.noah.smg.Hub;
import com.noah.smg.database.builder.QueryType;
import com.noah.smg.util.ServerConstants;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.*;

public class Database {

    private JavaPlugin plugin;
    private Connection connection;
    private String url;

    public Database(Hub plugin, String name) {
        this.plugin = plugin;
        this.url = "jdbc:sqlite:" + ServerConstants.PLAYER_DATA_LOCATION + "/" + name + ".db";

        this.connect();
    }

    public void connect() {
        if (connection != null) {
           return;
        }
        try {
            this.connection = DriverManager.getConnection(url);
            System.out.println("Connection to SQLite has been established.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void close() {
        try {
            this.connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ResultSet execute(QueryType type, PreparedStatement statement) {
        try {
            if (type == QueryType.SELECT) {
                return statement.executeQuery();
            }
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
        return null;
    }

    public Connection getConnection() {
        return connection;
    }
}
