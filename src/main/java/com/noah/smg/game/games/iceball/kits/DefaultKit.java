package com.noah.smg.game.games.iceball.kits;

import com.noah.smg.ServerConstants;
import com.noah.smg.game.kit.Kit;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class DefaultKit extends Kit {

    private static final ItemStack BOW = new ItemBuilder(Material.BOW).name(ServerConstants.PRIMARY_COLOR + "Snowball Cannon").build();
    private static final ItemStack ARROW = new ItemBuilder(Material.ARROW).name(ServerConstants.PRIMARY_COLOR + "Snowball").build();

    public DefaultKit() {
        super("Default Kit", "The bow literally shoots snowballs. What more do you want?", Material.BOW);
    }

    @Override
    public void apply(PlayerData player) {
        Player bukkitPlayer = player.toBukkit();
        PlayerInventory playerInventory = bukkitPlayer.getInventory();
        playerInventory.setItem(0, BOW);
    }

    @Override
    public void activate(PlayerData player) {

    }

    @Override
    public void update(PlayerData player) {
        player.toBukkit().getInventory().addItem(ARROW);
    }
}
