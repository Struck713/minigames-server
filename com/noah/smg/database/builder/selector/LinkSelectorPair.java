package com.noah.smg.database.builder.selector;

public class LinkSelectorPair extends SelectorPair {

    private String name;

    public LinkSelectorPair(String name) {
        super(name);
        this.name = name;
    }

    @Override
    public String format() {
        if (name.equals("1")) {
            return "1";
        }
        return name + " LIKE ?";
    }

    @Override
    public String getName() {
        return name;
    }
}