package com.noah.smg.hub.log;

import com.mongodb.client.MongoCollection;
import com.noah.smg.database.Database;
import org.bson.Document;

import java.util.*;

public class LogManager {

    private Database database;

    public LogManager(Database database) {
        this.database = database;
    }

    public void log(UUID uuid, long timestamp, String message) {

        MongoCollection<Document> collection = this.database.get("logs");
        collection.insertOne(new Document()
                .append("uuid", uuid.toString())
                .append("timestamp", new Date())
                .append("message", message));
    }

    public List<LogData> getByUUID(UUID uuid) {
        List<LogData> ret = new ArrayList<>();
//
//        PreparedStatement statement = SELECT_UUID.makePreparedStatement(database.getConnection());
//        statement.setString(1, uuid.toString());
//
//        try (ResultSet rs = database.execute(QueryType.SELECT, statement)) {
//            while (rs.next()) {
//                long date = rs.getLong("ExactDate");
//                long ts = rs.getLong("ExactTime");
//                String message = rs.getString("Message");
//
//                ret.add(new LogData(uuid, date, ts, message));
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
        return ret;
    }


    public List<LogData> getByMessage(String messages) {
        List<LogData> ret = new ArrayList<>();
//
//        PreparedStatement statement = SELECT_MESSAGE.makePreparedStatement(database.getConnection());
//        statement.setString(1, messages);
//
//        try (ResultSet rs = database.execute(QueryType.SELECT, statement)) {
//            while (rs.next()) {
//                UUID uuid = UUID.fromString(rs.getString("UUID"));
//                long date = rs.getLong("ExactDate");
//                long ts = rs.getLong("ExactTime");
//                String message = rs.getString("Message");
//
//                ret.add(new LogData(uuid, date, ts, message));
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
        return ret;
    }

    public List<LogData> getByDate(int day, int month, int year) {
        List<LogData> ret = new ArrayList<>();
        return ret;
    }

    public List<LogData> getByDate(long timestamp) {
        List<LogData> ret = new ArrayList<>();
//
//        Calendar calendar = Calendar.getInstance();
//        calendar.setTimeInMillis(timestamp);
//        calendar.set(Calendar.HOUR_OF_DAY, 0);
//        calendar.set(Calendar.MINUTE, 0);
//        calendar.set(Calendar.SECOND, 0);
//        calendar.set(Calendar.MILLISECOND, 0);
//        long searchDate = calendar.getTimeInMillis();
//
//        PreparedStatement statement = SELECT_DATE.makePreparedStatement(database.getConnection());
//        statement.setLong(1, searchDate);
//
//        System.out.println(searchDate);
//
//        try (ResultSet rs = database.execute(QueryType.SELECT, statement)) {
//            while (rs.next()) {
//                UUID uuid = UUID.fromString(rs.getString("UUID"));
//                long date = rs.getLong("ExactDate");
//                long ts = rs.getLong("ExactTime");
//                System.out.println(date + " -> " + searchDate);
//                String message = rs.getString("Message");
//
//                ret.add(new LogData(uuid, date, ts, message));
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
        return ret;
    }

}
