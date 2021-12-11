package com.noah.smg.util.inventory.button;

import com.noah.smg.util.ItemBuilder;

import java.util.function.Consumer;

public class Button {
    private int slot;
    private ItemBuilder item;
    private Consumer<ButtonClickEvent> callback;

    public Button(final int slot, final ItemBuilder item) {
        this.slot = slot;
        this.item = item;
    }

    public int getSlot() {
        return this.slot;
    }

    public void setSlot(final int id) {
        this.slot = id;
    }

    public ItemBuilder getItem() {
        return this.item;
    }

    public void setItem(final ItemBuilder item) {
        this.item = item;
    }

    public Consumer<ButtonClickEvent> getCallback() {
        return this.callback;
    }

    public void setCallback(final Consumer<ButtonClickEvent> callback) {
        this.callback = callback;
    }
}
