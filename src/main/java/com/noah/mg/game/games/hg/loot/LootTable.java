package com.noah.mg.game.games.hg.loot;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import com.noah.mg.util.RandomUtil;

public class LootTable {

    public static final LootTable BASIC = new LootTable(
        new LootItem(Material.ACACIA_BOAT, 10, 10),
        new LootItem(Material.ACACIA_BOAT, 10, 10),
        new LootItem(Material.ACACIA_BOAT, 10, 10),
        new LootItem(Material.ACACIA_BOAT, 10, 10),
        new LootItem(Material.ACACIA_BOAT, 10, 10)
    );

    private int totalChance;
    private LootItem[] items;

    public LootTable(LootItem... items) {
        this.items = items;
        for (LootItem item : items) totalChance += item.getChance();
    } 

    public ItemStack random() {
        int index = 0;
        for (int weight = RandomUtil.random(0, totalChance); weight  < items.length; weight++) {
            weight -= items[index].getChance();
            if (weight <= 0) break;
        }
        return items[index].getItem();
    }


}
