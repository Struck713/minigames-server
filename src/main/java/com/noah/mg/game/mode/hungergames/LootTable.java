package com.noah.mg.game.mode.hungergames;

import com.noah.mg.util.RandomUtil;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/** What a kind of chest can hold, and how it is filled. */
public class LootTable {

    /** @param chance how likely the item is, relative to the others in its table */
    public record LootItem(ItemStack item, int chance) {

        public LootItem(Material material, int amount, int chance) {
            this(new ItemStack(material, amount), chance);
        }

    }

    private static final int FEWEST_ITEMS = 3;
    private static final int MOST_ITEMS = 6;

    private final int totalChance;
    private final LootItem[] items;

    public LootTable(LootItem... items) {
        this.items = items;
        this.totalChance = IntStream.range(0, items.length).map(index -> items[index].chance()).sum();
    }

    /** Only empty slots are filled, so a refill never destroys what is already in the chest. */
    public void fill(Inventory inventory) {
        List<Integer> freeSlots = IntStream.range(0, inventory.getSize())
                .filter(slot -> inventory.getItem(slot) == null)
                .boxed()
                .toList();
        for (int slot : pickSlots(freeSlots, rollItemCount(RandomUtil.RANDOM), RandomUtil.RANDOM)) {
            inventory.setItem(slot, this.random());
        }
    }

    private ItemStack random() {
        int index = 0;
        int weight = RandomUtil.random(0, this.totalChance);
        for (; index < this.items.length; index++) {
            weight -= this.items[index].chance();
            if (weight <= 0) break;
        }
        return this.items[index].item();
    }

    static int rollItemCount(Random random) {
        return FEWEST_ITEMS + random.nextInt(MOST_ITEMS - FEWEST_ITEMS + 1);
    }

    /** Distinct slots out of the free ones, fewer than asked for if the chest is nearly full. */
    static List<Integer> pickSlots(List<Integer> freeSlots, int count, Random random) {
        List<Integer> shuffled = new ArrayList<>(freeSlots);
        Collections.shuffle(shuffled, random);
        return shuffled.subList(0, Math.min(count, shuffled.size()));
    }

}
