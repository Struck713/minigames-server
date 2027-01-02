package com.noah.mg.game.mode.hungergames;

import com.noah.mg.util.RandomUtil;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;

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
