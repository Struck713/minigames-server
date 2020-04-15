package com.noah.smg.database.builder;


import com.google.common.base.Joiner;
import com.noah.smg.database.builder.order.QueryOrder;
import com.noah.smg.database.builder.selector.Selector;
import com.noah.smg.database.builder.selector.SelectorPair;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;

/**
 *
 * QueryBuilder
 * @author Struck713 (and a little bit from mike)
 *
 */
public class QueryBuilder {

    private QueryType type;
    private QueryOrder order;
    private String table;
    private int limit;
    private ArrayList<SelectorPair> whereSelectors;
    private ArrayList<SelectorPair> setSelectors;
    private ArrayList<Selector> valueSelectors;
    private ArrayList<Selector> dataTypeSelectors;

    public QueryBuilder(QueryType type) {
        this.type = type;
        this.limit = -1;
        this.whereSelectors = new ArrayList<>();
        this.valueSelectors = new ArrayList<>();
        this.dataTypeSelectors = new ArrayList<>();
        this.setSelectors = new ArrayList<>();
    }

    public QueryBuilder table(String table) {
        this.table = table;
        return this;
    }

    public QueryBuilder limit(int limit) {
        this.limit = limit;
        return this;
    }

    public QueryBuilder order(QueryOrder order) {
        this.order = order;
        return this;
    }

    public QueryBuilder wheres(SelectorPair... selectors) {
        this.whereSelectors.addAll(Arrays.asList(selectors));
        return this;
    }

    public QueryBuilder set(SelectorPair... selectors) {
        this.setSelectors.addAll(Arrays.asList(selectors));
        return this;
    }

    public QueryBuilder values(Selector... selectors) {
        this.valueSelectors.addAll(Arrays.asList(selectors));
        return this;
    }

    public QueryBuilder dataTypes(Selector... selectors) {
        this.dataTypeSelectors.addAll(Arrays.asList(selectors));
        return this;
    }

    public PreparedStatement makePreparedStatement(Connection connection) throws SQLException {
        String string = makeString();
        return connection.prepareStatement(string);
    }

    public String makeString() {
        StringBuilder sb = new StringBuilder();
        int i;
        switch (type) {
            case SELECT:
                sb.append("SELECT " + Joiner.on(", ").join(dataTypeSelectors
                        .stream()
                        .map(Selector::format)
                        .toArray()) + " FROM " + table);
                if (!whereSelectors.isEmpty()) {
                    sb.append(" WHERE " + Joiner.on(", ").join(whereSelectors
                            .stream()
                            .map(SelectorPair::format)
                            .toArray()));
                }

                if (order != null) {
                    sb.append(" ORDER BY " + order.getColumn() + " " + order.getType().name());
                }

                if (limit != -1) {
                    sb.append(" LIMIT " + limit);
                }
                sb.append(";");
                break;
            case DELETE:
                sb.append("DELETE FROM " + table + " WHERE " + Joiner.on(", ").join(whereSelectors
                        .stream()
                        .map(SelectorPair::format)
                        .toArray()) + ";");
                break;
            case INSERT:
                sb.append("INSERT INTO " + table + " VALUES (" + Joiner.on(", ").join(valueSelectors
                        .stream()
                        .map(Selector::format)
                        .toArray()) + ");");
                break;
            case UPDATE:
                sb.append("UPDATE " + table + " SET ");
                sb.append(Joiner.on(", ").join(setSelectors
                        .stream()
                        .map(SelectorPair::format)
                        .toArray()));

                if (!whereSelectors.isEmpty()) {
                    sb.append(" WHERE " + Joiner.on(", ").join(whereSelectors
                            .stream()
                            .map(SelectorPair::format)
                            .toArray()));
                    break;
                }
                sb.append(";");
                break;
        }
        return sb.toString();
    }


}