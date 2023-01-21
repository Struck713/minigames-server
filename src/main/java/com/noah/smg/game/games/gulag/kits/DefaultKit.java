package com.noah.smg.game.games.gulag.kits;

import com.noah.smg.game.kit.Kit;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class DefaultKit extends Kit {


    public DefaultKit() {
        super("Default", "The kit of champions. The infamous default kit!", Material.IRON_SWORD);
    }

    @Override
    public void apply(PlayerData player) {

    }

    @Override
    public void activate(PlayerData player) {
        Player bukkitPlayer = player.toBukkit();
        PlayerInventory inventory = bukkitPlayer.getInventory();

        inventory.addItem(new ItemBuilder(Material.IRON_SWORD)
                .name(ChatColor.GRAY + "The Destroyer")
                .enchantment(Enchantment.DAMAGE_ALL, 1)
                .build());

        inventory.addItem(new ItemBuilder(Material.BOW)
                .name(ChatColor.GRAY + "Pew Pew")
                .enchantment(Enchantment.ARROW_DAMAGE, 1)
                .build());

        inventory.addItem(new ItemBuilder(Material.ARROW)
                .amount(16)
                .name(ChatColor.GRAY + "Bullets")
                .build());

        inventory.setHelmet(new ItemStack(Material.IRON_HELMET));
        inventory.setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
        inventory.setLeggings(new ItemStack(Material.IRON_LEGGINGS));
        inventory.setBoots(new ItemStack(Material.IRON_BOOTS));

    }

    @Override
    public void update() {

    }
}
