package com.noah.mg.menu.menus;

import com.noah.mg.ServerConstants;
import com.noah.mg.hub.entity.pets.Pet;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class CosmeticsMenu {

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

    private static final ItemStack LEFT = new ItemBuilder(Material.ARROW)
            .name(ServerConstants.PRIMARY_COLOR + "Last page")
            .lore(ChatColor.GRAY + "Go back to the main menu.")
            .build();

    private static final ItemStack BACK = new ItemBuilder(Material.OAK_DOOR)
            .name(ChatColor.RED + "Back")
            .lore(ChatColor.GRAY + "Go back to the main menu.")
            .build();

    private static final ItemStack RIGHT = new ItemBuilder(Material.ARROW)
            .name(ServerConstants.PRIMARY_COLOR + "Next page")
            .lore(ChatColor.GRAY + "Go back to the main menu.")
            .build();

    public static class Main extends Menu {

        public Main(PlayerData playerData) {
            super(playerData, "Cosmetics", 27);

            this.addButton(11, PETS, clickType -> new View(playerData, "Pets"));
            this.addButton(13, HATS, clickType -> new View(playerData, "Hats"));
            this.addButton(15, TRAILS, clickType -> new View(playerData, "Trails"));

            this.open();
        }

    }

    public static class View extends Menu {

        public View(PlayerData playerData, String name) {
            super(playerData, "Cosmetics > " + name, 36);

            this.addButton(30, LEFT);
            this.addButton(31, BACK, clickType -> new Main(playerData));
            this.addButton(32, RIGHT);

            this.open();
        }

    }

}
