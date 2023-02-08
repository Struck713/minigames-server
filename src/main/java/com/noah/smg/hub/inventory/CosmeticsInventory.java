package com.noah.smg.hub.inventory;

import com.noah.smg.Hub;
import com.noah.smg.ServerConstants;
import com.noah.smg.hub.entity.pets.Pet;
import com.noah.smg.menu.Menu;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.item.ItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

public class CosmeticsInventory extends Menu {

    private static final ItemStack PETS = new ItemBuilder(Material.LEAD)
            .name(ServerConstants.PRIMARY_COLOR + "Pets")
            .lore(ChatColor.GRAY + "Click to view and select pets.")
            .build();

    private static final ItemStack TRAILS = new ItemBuilder(Material.MELON_SEEDS)
            .name(ServerConstants.PRIMARY_COLOR + "Trails")
            .lore(ChatColor.GRAY + "Click to view and select a trails.")
            .build();

    private static final ItemStack HATS = new ItemBuilder(Material.PLAYER_HEAD)
            .name(ServerConstants.PRIMARY_COLOR + "Hats")
            .lore(ChatColor.GRAY + "Click to view and select a trails.")
            .build();

    public CosmeticsInventory(PlayerData playerData) {
        super(playerData, "Cosmetics", 27);

//        int i = 0;
//        for (Pet.Type type : Pet.Type.values()) {
//            ItemBuilder itemBuilder = new ItemBuilder(type.getMaterial())
//                    .name(ServerConstants.PRIMARY_COLOR + type.getName())
//                    .lore(
//                        ChatColor.GRAY + type.getDescription(),
//                        " ",
//                        " ",
//                        ChatColor.RED + "You do not own this pet!"
//                    );
//            this.addButton(i, itemBuilder.build(), Menu.EMPTY);
//            i++;
//        }

        this.addButton(11, PETS, Menu.EMPTY);
        this.addButton(13, HATS, Menu.EMPTY);
        this.addButton(15, TRAILS, Menu.EMPTY);

        this.open();
    }

}
