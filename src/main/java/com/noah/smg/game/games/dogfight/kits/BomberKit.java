package com.noah.smg.game.games.dogfight.kits;

import com.noah.smg.game.kit.Kit;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class BomberKit extends Kit {

    protected static final ItemStack BOMB = new ItemBuilder(Material.TNT)
            .name(ChatColor.RED + "Bomb")
            .build();

    public BomberKit() {
        super("Bomber", "No guns. Just bombs. Lots of bombs.", Material.TNT, 7500);
    }

    @Override
    public void apply(PlayerData player) {
        Player bukkitPlayer = player.toBukkit();
        PlayerInventory inventory = bukkitPlayer.getInventory();
        inventory.setHeldItemSlot(0);

        ItemStack bombs = BomberKit.BOMB.clone();
        bombs.setAmount(10);
        inventory.setItem(0, bombs);
        inventory.setItem(1, DefaultKit.ROCKETS);

        inventory.setChestplate(DefaultKit.ELYTRA);
    }

    @Override
    public void activate(PlayerData player) {
    }

    @Override
    public void update(PlayerData player) {
        player.toBukkit().getInventory().addItem(BOMB);
    }
}
