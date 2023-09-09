package com.noah.mg.game.games.hg.loot;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import lombok.Getter;

@Getter
public class LootItem {

    private int chance;
    private ItemStack item;

    public LootItem(Material material, int amount, int chance) {
        this.item = new ItemStack(material, amount);
        this.chance = chance;
    }

}