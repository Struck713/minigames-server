package com.noah.smg.menu;

import com.noah.smg.player.data.PlayerData;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;

public class Button {

    private ItemStack item;

    public Button(ItemStack item) {
        this.item = item;
    }

    public void click() {}

    public ItemStack getItem() {
        return this.item;
    }

}