package com.noah.mg.game.games.hg.loot;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import com.noah.mg.util.RandomUtil;

import lombok.Getter;

@Getter
public class LootTable {

    private int totalChance;
    private LootItem[] items;
    
    public LootTable(LootItem... items) {
        this.items = items;
        for (LootItem item : items) totalChance += item.getChance();
    } 

    public ItemStack random() {
        int index = 0;
        int weight = RandomUtil.random(0, totalChance);
        for (; index < items.length; index++) {
            weight -= items[index].getChance();
            if (weight <= 0) break;
        }
        return items[index].getItem();
    }


}
