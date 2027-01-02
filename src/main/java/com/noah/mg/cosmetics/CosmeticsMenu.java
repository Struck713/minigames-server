package com.noah.mg.cosmetics;

import java.util.List;
import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import com.noah.mg.ServerConstants;
import com.noah.mg.menu.Menu;
import com.noah.mg.menu.Page;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;

import net.md_5.bungee.api.ChatColor;

public class CosmeticsMenu {

    private static final ItemStack HATS = new ItemBuilder(Material.PLAYER_HEAD)
            .name(ServerConstants.PRIMARY_COLOR + "Hats")
            .lore(ChatColor.GRAY + "Click to view and select a hat.")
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

    private static final ItemStack BACK = new ItemBuilder(Material.OAK_DOOR)
            .name(ChatColor.RED + "Back")
            .lore(ChatColor.GRAY + "Go back to the main menu.")
            .build();

    public static class Main extends Menu {

        public Main(CosmeticManager cosmeticManager, SlimePlayer playerData) {
            super(playerData, "Cosmetics", 27);

            this.addButton(13, HATS, clickType -> new View(cosmeticManager, playerData, Cosmetic.Type.HAT, "Hats"));

            this.open();
        }

    }

    public static class View extends Menu {

        private static final int COSMETICS_PER_PAGE = 27;

        private final CosmeticManager cosmeticManager;
        private final SlimePlayer player;
        private final Cosmetic.Type type;
        private List<String> owned = List.of();
        private boolean onlyShowOwned;

        public View(CosmeticManager cosmeticManager, SlimePlayer player, Cosmetic.Type type, String name) {
            super(player, "Cosmetics > " + name, 36);
            this.cosmeticManager = cosmeticManager;
            this.player = player;
            this.type = type;

            this.open();

            UUID uuid = player.getUUID();
            cosmeticManager.getDatabase().call("load the cosmetics of " + uuid,
                    () -> cosmeticManager.loadAllOfType(uuid, type),
                    names -> {
                        if (this.isDestroyed()) return; // closed while loading
                        this.owned = names;
                        this.showPage(0);
                    },
                    failure -> player.sendMessage(Lang.wrong("Cosmetics", "Your cosmetics could not be loaded.")));
        }

        private void showPage(int number) {
            this.reset();

            Page<Cosmetic> page = Page.of(this.listed(), number, COSMETICS_PER_PAGE);
            this.addPageButtons(page, 30, 32, this::showPage);
            this.addButton(31, BACK, clickType -> new Main(this.cosmeticManager, this.player));
            this.addButton(35, this.onlyShowOwned ? SHOW_ALL : SHOW_OWNED, clickType -> {
                this.onlyShowOwned = !this.onlyShowOwned;
                this.showPage(0);
            });

            for (int slot = 0; slot < page.entries().size(); slot++) this.addCosmetic(slot, page.entries().get(slot));
        }

        private List<Cosmetic> listed() {
            List<Cosmetic> cosmetics = this.cosmeticManager.ofType(this.type);
            if (!this.onlyShowOwned) return cosmetics;
            return cosmetics.stream().filter(this::owns).toList();
        }

        private boolean owns(Cosmetic cosmetic) {
            return this.owned.contains(cosmetic.getName());
        }

        private void addCosmetic(int slot, Cosmetic cosmetic) {
            if (!this.owns(cosmetic)) {
                this.addButton(slot, cosmetic.getItem(false));
                return;
            }
            this.addButton(slot, cosmetic.getItem(true), clickType -> {
                this.cosmeticManager.choose(this.player, cosmetic);
                this.player.sendMessage(Lang.get("Cosmetics", "Set %s as your active %s!", cosmetic.getName(), cosmetic.getType().getKey()));
                this.close();
            });
        }

    }

}
