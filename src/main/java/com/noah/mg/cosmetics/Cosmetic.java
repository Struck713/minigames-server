package com.noah.mg.cosmetics;

import com.noah.mg.player.SlimePlayer;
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

    /** Only hats exist. TRAIL and PET are kept because stored rows may name them. */
    enum Type {

        HAT("hat"), TRAIL("trail"), PET("pet");

        private String key;

        Type(String key) {
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    @Getter
    @AllArgsConstructor
    class Serialized {

        private String name;
        private Type type;

    }

    default ItemStack getItem(boolean owned) {
        return new ItemBuilder(this.getMaterial())
                .name(this.getRarity() + " " + ChatColor.GRAY + this.getName())
                .lore(
                        ChatColor.DARK_GRAY + this.getCategory(),
                        " ",
                        ChatColor.GRAY + Lang.separate(this.getDescription(), 30, "\n" + ChatColor.GRAY),
                        " ",
                        owned ? ChatColor.GREEN + "Click to select." : ChatColor.RED + "You do not own this item!"
                )
                .build();
    }

    Material getMaterial();
    String getName();
    String getDescription();
    String getCategory();
    Rarity getRarity();
    Type getType();

    void putOn(SlimePlayer player);
    void takeOff(SlimePlayer player);
}
