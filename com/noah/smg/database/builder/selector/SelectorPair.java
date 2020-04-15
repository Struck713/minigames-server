package com.noah.smg.database.builder.selector;

public class SelectorPair {

    private String name;

    public SelectorPair(String name) {
        this.name = name;
    }

    public String format() {
        if (name.equals("1")) {
            return "1";
        }
        return name + "=?";
    }

    public String getName() {
        return name;
    }

}
