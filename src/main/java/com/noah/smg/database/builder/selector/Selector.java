package com.noah.smg.database.builder.selector;

public class Selector {

    private Object object;

    public Selector(Object object) {
        this.object = object;
    }

    public String format() {
        return object.toString();
    }

    public Object getObject() {
        return object;
    }
}