package com.noah.smg.hub.log;

import com.mongodb.client.MongoCollection;
import com.noah.smg.Hub;
import com.noah.smg.database.Database;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LogManager {

    private Database database;

    public LogManager(Database database) {
        this.database = database;
    }

    public void log(LogData logData) {
        MongoCollection<Document> collection = this.database.get("logs");
        collection.insertOne(logData.serialize());
    }

    public List<LogData> getByUUID(UUID uuid) {
        List<LogData> ret = new ArrayList<>();
        MongoCollection<Document> collection = this.database.get("logs");
        collection.find(new Document("uuid", uuid.toString()))
                .map(x -> Hub.GSON.fromJson(x.toJson(), LogData.class))
                .into(ret);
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
