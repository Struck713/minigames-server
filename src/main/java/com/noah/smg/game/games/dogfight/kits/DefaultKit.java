package com.noah.smg.game.games.dogfight.kits;

import com.noah.smg.ServerConstants;
import com.noah.smg.game.kit.Kit;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class DefaultKit extends Kit {

    protected static final ItemStack SUPER_HOE = new ItemBuilder(Material.WOODEN_HOE)
            .name(ServerConstants.PRIMARY_COLOR + "Super Hoe")
            .build();

    protected static final ItemStack ELYTRA = new ItemBuilder(Material.ELYTRA)
            .name(ServerConstants.PRIMARY_COLOR + "Wings")
            .unbreakable(true)
            .build();

    protected static final ItemStack ROCKETS = new ItemBuilder(Material.FIREWORK_ROCKET)
            .name(ServerConstants.PRIMARY_COLOR + "Fuel")
            .amount(64)
            .build();

    public DefaultKit() {
        super("Default", "This kit gives you wings!", Material.ELYTRA);
    }

    @Override
    public void apply(PlayerData player) {
        Player bukkitPlayer = player.toBukkit();
        PlayerInventory inventory = bukkitPlayer.getInventory();
        inventory.setHeldItemSlot(0);

        inventory.setItem(0, SUPER_HOE);
        ItemStack bombs = BomberKit.BOMB.clone();
        bombs.setAmount(5);
        inventory.setItem(1, bombs);
        inventory.setItem(2, ROCKETS);

        inventory.setChestplate(ELYTRA);
    }

    @Override
    public void activate(PlayerData player) {
    }

    @Override
    public void update(PlayerData player) {
        player.toBukkit().getInventory().addItem(BomberKit.BOMB);
    }
}
