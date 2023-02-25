package com.noah.mg.menu.menus;

import com.noah.mg.ServerConstants;
import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticManager;
import com.noah.mg.cosmetics.CosmeticType;
import com.noah.mg.cosmetics.hat.Hat;
import com.noah.mg.cosmetics.pets.Pet;
import com.noah.mg.cosmetics.trail.Trail;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.SlimePlayer;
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

        public Main(CosmeticManager cosmeticManager, SlimePlayer playerData) {
            super(playerData, "Cosmetics", 27);

            this.addButton(11, PETS, clickType -> new View(cosmeticManager, playerData, CosmeticType.PET, "Pets"));
            this.addButton(13, HATS, clickType -> new View(cosmeticManager, playerData, CosmeticType.HAT, "Hats"));
            this.addButton(15, TRAILS, clickType -> new View(cosmeticManager, playerData, CosmeticType.TRAIL, "Trails"));

            this.open();
        }

    }

    public static class View extends Menu {

        public static final int DISPLAY_AMOUNT = 27;

        private CosmeticManager cosmeticManager;
        private SlimePlayer playerData;
        private List<Cosmetic> display;
        private int page;
        private int maxPage;

        public View(CosmeticManager cosmeticManager, SlimePlayer playerData, CosmeticType type, String name) {
            super(playerData, "Cosmetics > " + name, 36);
            this.cosmeticManager = cosmeticManager;
            this.playerData = playerData;

            this.display = this.cosmeticManager.ofType(type);
            this.page = 0;
            this.maxPage = ((int)Math.ceil(this.display.size() / (double)DISPLAY_AMOUNT)) - 1;

            this.renderPage();
            this.open();
        }

        public void renderPage() {
            this.reset();

            if (this.page >= 1) this.addButton(30, LEFT, clickType -> { this.page--; this.renderPage(); });
            this.addButton(31, BACK, clickType -> new Main(cosmeticManager, playerData));
            if (this.page < this.maxPage) this.addButton(32, RIGHT, clickType -> { this.page++; this.renderPage(); });

            int startIndex = this.page * DISPLAY_AMOUNT;
            int endIndex = startIndex + DISPLAY_AMOUNT;
            for (int i = 0; i < DISPLAY_AMOUNT; i++) {
                int index = startIndex + i;
                if (index >= endIndex || index >= this.display.size()) break;
                this.addButton(i, this.display.get(index).getItem());
            }
        }

        @Override
        public void destroy() {
            super.destroy();
            this.display.clear();
            this.playerData = null;
            this.cosmeticManager = null;
        }

    }

}
