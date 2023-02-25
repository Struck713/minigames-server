package com.noah.mg.cosmetics;

import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bson.Document;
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
    CosmeticAdapter getAdapter();

    default Document serialize() {
        Document document = new Document();
        document.put("name", this.getName());
        document.put("type", this.getType().name());
        return document;
    }

}
