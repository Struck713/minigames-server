package com.noah.smg.player.manager.chat;

import com.noah.smg.database.Database;
import com.noah.smg.database.builder.QueryBuilder;
import com.noah.smg.database.builder.QueryType;
import com.noah.smg.database.builder.selector.LinkSelectorPair;
import com.noah.smg.database.builder.selector.Selector;
import com.noah.smg.database.builder.selector.SelectorPair;
import com.noah.smg.database.builder.selector.Selectors;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;

public class ChatManager {

    private final QueryBuilder INSERT = new QueryBuilder(QueryType.INSERT)
            .table("Chat")
            .values(
                    new Selector("?"),
                    new Selector("?"),
                    new Selector("?"),
                    new Selector("?")
            );

    private final QueryBuilder SELECT_UUID = new QueryBuilder(QueryType.SELECT)
            .dataTypes(Selectors.ALL)
            .table("Chat")
            .wheres(
                    new SelectorPair("UUID")
            );

    private final QueryBuilder SELECT_DATE = new QueryBuilder(QueryType.SELECT)
            .dataTypes(Selectors.ALL)
            .table("Chat")
            .wheres(
                    new SelectorPair("ExactTime")
            );

    private final QueryBuilder SELECT_MESSAGE = new QueryBuilder(QueryType.SELECT)
            .dataTypes(Selectors.ALL)
            .table("Chat")
            .wheres(
                    new LinkSelectorPair("Message")
            );

    private Database database;

    public ChatManager(Database database) {
        this.database = database;
    }

    public void log(UUID uuid, long timestamp, String message) {

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long date = calendar.getTimeInMillis();

        try (PreparedStatement insert = INSERT.makePreparedStatement(database.getConnection())) {
            insert.setString(1, uuid.toString());
            insert.setLong(2, date);
            insert.setLong(3, timestamp);
            insert.setString(4, message);

            database.execute(QueryType.INSERT, insert);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<ChatData> getByUUID(UUID uuid) throws SQLException {
        List<ChatData> ret = new ArrayList<>();

        PreparedStatement statement = SELECT_UUID.makePreparedStatement(database.getConnection());
        statement.setString(1, uuid.toString());

        try (ResultSet rs = database.execute(QueryType.SELECT, statement)) {
            while (rs.next()) {
                long date = rs.getLong("ExactDate");
                long ts = rs.getLong("ExactTime");
                String message = rs.getString("Message");

                ret.add(new ChatData(uuid, date, ts, message));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ret;
    }


    public List<ChatData> getByMessage(String messages) throws SQLException {
        List<ChatData> ret = new ArrayList<>();

        PreparedStatement statement = SELECT_MESSAGE.makePreparedStatement(database.getConnection());
        statement.setString(1, messages);

        try (ResultSet rs = database.execute(QueryType.SELECT, statement)) {
            while (rs.next()) {
                UUID uuid = UUID.fromString(rs.getString("UUID"));
                long date = rs.getLong("ExactDate");
                long ts = rs.getLong("ExactTime");
                String message = rs.getString("Message");

                ret.add(new ChatData(uuid, date, ts, message));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ret;
    }

    public List<ChatData> getByDate(int day, int month, int year) throws SQLException {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, day);
        calendar.set(Calendar.MONTH, month);
        calendar.set(Calendar.YEAR, year);

        System.out.println(calendar.getTime().toString());

        return getByDate(calendar.getTimeInMillis());
    }

    public List<ChatData> getByDate(long timestamp) throws SQLException {
        List<ChatData> ret = new ArrayList<>();

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long searchDate = calendar.getTimeInMillis();

        PreparedStatement statement = SELECT_DATE.makePreparedStatement(database.getConnection());
        statement.setLong(1, searchDate);

        System.out.println(searchDate);

        try (ResultSet rs = database.execute(QueryType.SELECT, statement)) {
            while (rs.next()) {
                UUID uuid = UUID.fromString(rs.getString("UUID"));
                long date = rs.getLong("ExactDate");
                long ts = rs.getLong("ExactTime");
                System.out.println(date + " -> " + searchDate);
                String message = rs.getString("Message");

                ret.add(new ChatData(uuid, date, ts, message));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ret;
    }

}
