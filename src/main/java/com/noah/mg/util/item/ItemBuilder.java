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
import java.util.stream.Collectors;

public class ItemBuilder {
    private static final HashMap<String, PotionEffect> effects;
    private static boolean listener;

    static {
        ItemBuilder.listener = false;
        effects = new HashMap<String, PotionEffect>();
    }

    private final ItemStack is;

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
        final ItemMeta meta = this.is.getItemMeta();
        meta.setDisplayName(name);
        this.is.setItemMeta(meta);
        return this;
    }

    public ItemBuilder lore(String... lines) {
        ItemMeta meta = this.is.getItemMeta();
        List<String> lore = Arrays.asList(lines);
        meta.setLore(lore.stream()
                .map(item -> item.split("\n"))
                .flatMap(Arrays::stream)
                .collect(Collectors.toList())
        );
        this.is.setItemMeta(meta);
        return this;
    }

    public ItemBuilder durability(final int durability) {
        this.is.setDurability((short) durability);
        return this;
    }

    public ItemBuilder unbreakable(boolean unbreakable) {
        ItemMeta meta = this.is.getItemMeta();
        meta.setUnbreakable(unbreakable);
        this.is.setItemMeta(meta);
        return this;
    }

    public ItemBuilder data(final int data) {
        this.is.setData(new MaterialData(this.is.getType(), (byte) data));
        return this;
    }

    public ItemBuilder glow() {
        return this.enchantment(Enchantment.DAMAGE_ALL).flags(ItemFlag.HIDE_ENCHANTS);
    }

    public ItemBuilder enchantment(final Enchantment enchantment, final int level) {
        this.is.addUnsafeEnchantment(enchantment, level);
        return this;
    }

    public ItemBuilder enchantment(final Enchantment enchantment) {
        this.is.addUnsafeEnchantment(enchantment, 1);
        return this;
    }

    public ItemBuilder type(final Material material) {
        this.is.setType(material);
        return this;
    }

    public ItemBuilder clearLore() {
        final ItemMeta meta = this.is.getItemMeta();
        meta.setLore((List) new ArrayList());
        this.is.setItemMeta(meta);
        return this;
    }

    public ItemBuilder clearEnchantments() {
        for (final Enchantment e : this.is.getEnchantments().keySet()) {
            this.is.removeEnchantment(e);
        }
        return this;
    }

    public ItemBuilder color(final Color color) {
        if (this.is.getType() == Material.LEATHER_BOOTS || this.is.getType() == Material.LEATHER_CHESTPLATE || this.is.getType() == Material.LEATHER_HELMET || this.is.getType() == Material.LEATHER_LEGGINGS) {
            final LeatherArmorMeta meta = (LeatherArmorMeta) this.is.getItemMeta();
            meta.setColor(color);
            this.is.setItemMeta((ItemMeta) meta);
            return this;
        }
        throw new IllegalArgumentException("color() only applicable for leather armor!");
    }

    public ItemBuilder headOptions(Player player) {
        this.headOptions(player.getPlayerProfile());
        return this;
    }

    public ItemBuilder headOptions(PlayerProfile profile) {
        SkullMeta im = (SkullMeta)this.is.getItemMeta();
        im.setOwnerProfile(profile);
        this.is.setItemMeta(im);
        return this;
    }

    public ItemBuilder headValue(String skullTexture) {

        if (is.getType() != Material.PLAYER_HEAD) {
            is.setType(Material.PLAYER_HEAD);
        }

//        if (!skullTexture.contains("http://textures.minecraft.net/texture/")) {
//            skullTexture = "http://textures.minecraft.net/texture/" + skullTexture;
//        }

        ItemMeta im = this.is.getItemMeta();
//        GameProfile profile = new GameProfile(UUID.randomUUID(), null);
//        byte[] encodedData = Base64.getEncoder().encode(String.format("{textures:{SKIN:{url:\"%s\"}}}", skullTexture).getBytes());
//        profile.getProperties().put("textures", new Property("textures", new String(encodedData)));
//        Field profileField = null;
//        try {
//            profileField = im.getClass().getDeclaredField("profile");
//            profileField.setAccessible(true);
//            profileField.set(im, profile);
//        } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e1) {
//            e1.printStackTrace();
//        }
        this.is.setItemMeta(im);
        return this;
    }

    public ItemBuilder flags(ItemFlag... flags) {
        ItemMeta itemMeta = this.is.getItemMeta();
        itemMeta.addItemFlags(flags);
        this.is.setItemMeta(itemMeta);
        return this;
    }


    public ItemStack build() {
        return this.is;
    }
}
