package com.noah.mg.cosmetics;

import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public interface Cosmetic {

    @AllArgsConstructor
    @Getter
    enum Rarity {

        COMMON("Common", ChatColor.WHITE),
        UNCOMMON("Uncommon", ChatColor.LIGHT_PURPLE),
        RARE("Rare", ChatColor.GREEN),
        EPIC("Epic", ChatColor.AQUA),
        LEGENDARY("Legendary", ChatColor.RED);

        private String name;
        private ChatColor color;

        @Override
        public String toString() {
            return this.color + this.name;
        }
    }

    default ItemStack getItem() {
        return new ItemBuilder(this.getMaterial())
                .name(this.getRarity() + " " + ChatColor.GRAY + this.getName())
                .lore(
                        ChatColor.DARK_GRAY + this.getCategory(),
                        " ",
                        ChatColor.GRAY + Lang.separate(this.getDescription(), 30, "\n" + ChatColor.GRAY),
                        " ",
                        ChatColor.RED + "You do not own this item!"
                )
                .build();
    }

    Material getMaterial();
    String getName();
    String getDescription();
    String getCategory();
    Rarity getRarity();
    CosmeticType getType();
    CosmeticAdapter getAdapter();

}
