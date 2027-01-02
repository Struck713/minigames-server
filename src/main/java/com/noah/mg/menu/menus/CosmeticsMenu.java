package com.noah.mg.menu.menus;

import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import com.noah.mg.ServerConstants;
import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticManager;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;

import net.md_5.bungee.api.ChatColor;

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

    private static final ItemStack SHOW_OWNED = new ItemBuilder(Material.ENDER_PEARL)
            .name(ChatColor.GREEN + "Showing All Cosmetics")
            .lore(ChatColor.GRAY + "Click to show the cosmetics you own.")
            .build();

    private static final ItemStack SHOW_ALL = new ItemBuilder(Material.ENDER_EYE)
            .name(ChatColor.GREEN + "Showing What You Own")
            .lore(ChatColor.GRAY + "Click to show all of the cosmetics.")
            .enchantment(Enchantment.SHARPNESS)
            .flags(ItemFlag.HIDE_ENCHANTS)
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

            this.addButton(11, PETS, clickType -> new View(cosmeticManager, playerData, Cosmetic.Type.PET, "Pets"));
            this.addButton(13, HATS, clickType -> new View(cosmeticManager, playerData, Cosmetic.Type.HAT, "Hats"));
            this.addButton(15, TRAILS, clickType -> new View(cosmeticManager, playerData, Cosmetic.Type.TRAIL, "Trails"));

            this.open();
        }

    }

    public static class View extends Menu {

        public static final int DISPLAY_AMOUNT = 27;

        private CosmeticManager cosmeticManager;
        private SlimePlayer player;
        private Cosmetic.Type type;
        private List<Cosmetic> display;
        private List<String> owned;
        private int page;
        private int maxPage;
        private boolean onlyShowOwned = true;

        public View(CosmeticManager cosmeticManager, SlimePlayer player, Cosmetic.Type type, String name) {
            super(player, "Cosmetics > " + name, 36);
            this.cosmeticManager = cosmeticManager;
            this.player = player;
            this.type = type;

            this.changeView();
            this.renderPage();
            this.open();
        }

        public void renderPage() {
            this.reset();

            if (this.page >= 1) this.addButton(30, LEFT, clickType -> { this.page--; this.renderPage(); });
            this.addButton(31, BACK, clickType -> new Main(cosmeticManager, player));
            if (this.page < this.maxPage) this.addButton(32, RIGHT, clickType -> { this.page++; this.renderPage(); });

            if (this.onlyShowOwned) this.addButton(35, SHOW_ALL, clickType -> { this.changeView(); this.renderPage(); });
            else this.addButton(35, SHOW_OWNED, clickType -> { this.changeView(); this.renderPage(); });

            int startIndex = this.page * DISPLAY_AMOUNT;
            int endIndex = startIndex + DISPLAY_AMOUNT;
            for (int i = 0; i < DISPLAY_AMOUNT; i++) {
                int index = startIndex + i;
                if (index >= endIndex || index >= this.display.size()) break;

                Cosmetic displayed = this.display.get(index);
                boolean owned = this.owned.contains(displayed.getName());
                if (owned) this.addButton(i, displayed.getItem(true), type -> {
                    cosmeticManager.choose(player, displayed);
                    player.sendMessage(Lang.get("Cosmetics", "Set %s as your active %s!", displayed.getName(), displayed.getType().getKey()));
                    this.close();
                });
                else this.addButton(i, displayed.getItem(false));
            }
        }

        public void changeView() {
            if (this.display != null) this.display.clear();
            if (this.owned != null) this.owned.clear();

            this.onlyShowOwned = !this.onlyShowOwned;
            this.owned = this.cosmeticManager.loadAllOfType(player, type);

            if (this.onlyShowOwned) this.display = this.cosmeticManager.ofType(type).stream()
                    .filter(cosmetic -> this.owned.contains(cosmetic.getName()))
                    .collect(Collectors.toList());
            else this.display = this.cosmeticManager.ofType(type);

            this.page = 0;
            this.maxPage = ((int)Math.ceil(this.display.size() / (double)DISPLAY_AMOUNT)) - 1;
        }


        @Override
        public void destroy() {
            super.destroy();
            this.display.clear();
            this.owned.clear();
            this.player = null;
            this.cosmeticManager = null;
        }

    }

}
