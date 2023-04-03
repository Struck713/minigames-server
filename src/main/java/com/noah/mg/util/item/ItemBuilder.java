package com.noah.mg.util.item;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.material.MaterialData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.profile.PlayerProfile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ItemBuilder {

    private ItemStack is;

    public ItemBuilder(final Material mat) {
        this.is = new ItemStack(mat);
    }

    public ItemBuilder(final ItemStack is) {
        this.is = is;
    }

    public ItemBuilder amount(final int amount) {
        this.is.setAmount(amount);
        return this;
    }

    public ItemBuilder name(final String name) {
        return this.modify(meta -> meta.setDisplayName(name));
    }

    public ItemBuilder lore(String... lines) {
        return this.modify(meta -> {
            List<String> lore = Arrays.asList(lines);
            meta.setLore(lore.stream()
                    .map(item -> item.split("\n"))
                    .flatMap(Arrays::stream)
                    .collect(Collectors.toList())
            );
        });
    }

    public ItemBuilder unbreakable(boolean unbreakable) {
        return this.modify(meta -> meta.setUnbreakable(unbreakable));
    }

    public ItemBuilder data(final int data) {
        this.is.setData(new MaterialData(this.is.getType(), (byte) data));
        return this;
    }

    public ItemBuilder enchantment(Enchantment enchantment, int level) {
        this.is.addUnsafeEnchantment(enchantment, level);
        return this;
    }

    public ItemBuilder enchantment(Enchantment enchantment) {
        this.is.addUnsafeEnchantment(enchantment, 1);
        return this;
    }

    public ItemBuilder type(Material material) {
        this.is.setType(material);
        return this;
    }

    public ItemBuilder headOptions(Player player) {
        this.headOptions(player.getPlayerProfile());
        return this;
    }

    public ItemBuilder headOptions(PlayerProfile profile) {
        return this.<SkullMeta>modify((meta) -> meta.setOwnerProfile(profile));
    }

    public ItemBuilder flags(ItemFlag... flags) {
        return this.modify((meta) -> meta.addItemFlags(flags));
    }

    public <T extends ItemMeta> ItemBuilder modify(Consumer<T> update) {
        T meta = (T) this.is.getItemMeta();
        update.accept(meta);
        this.is.setItemMeta(meta);
        return this;
    }

    public ItemStack build() {
        return this.is;
    }

}
