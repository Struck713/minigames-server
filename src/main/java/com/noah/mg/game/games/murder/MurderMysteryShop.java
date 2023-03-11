package com.noah.mg.game.games.murder;

import com.noah.mg.menu.Menu;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;

public class MurderMysteryShop extends Menu {

    public MurderMysteryShop(MurderMystery game, SlimePlayer player) {
        super(player, "Crafting", 9);

        int parts = game.getParts(player);
        this.addButton(0, new ItemBuilder(Material.DIAMOND_HOE)
                .name(ChatColor.GRAY + "Gun")
                .lore(
                    ChatColor.GRAY + "This item can be crafted with " + ChatColor.WHITE + "10 parts" + ChatColor.GRAY + ".",
                    " ",
                    (parts >= 10) ? ChatColor.GREEN + "Click to craft!" : ChatColor.RED + "You don't have enough parts to craft."
                ).build());

        this.addButton(1, new ItemBuilder(Material.POTION)
                .name(ChatColor.GRAY + "Revive Kit")
                .lore(
                        ChatColor.GRAY + "This item can be crafted with " + ChatColor.WHITE + "15 parts" + ChatColor.GRAY + ".",
                        " ",
                        (parts >= 15) ? ChatColor.GREEN + "Click to craft!" : ChatColor.RED + "You don't have enough parts to craft."
                ).build());

        this.open();
    }

}
