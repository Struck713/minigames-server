package com.noah.smg.database.builder.order;

public class QueryOrder {

    private String column;
    private QueryOrderType type;

    public QueryOrder(String column, QueryOrderType type) {
        this.column = column;
        this.type = type;
    }

    public String getColumn() {
        return column;
    }

    public QueryOrderType getType() {
        return type;
    }
}