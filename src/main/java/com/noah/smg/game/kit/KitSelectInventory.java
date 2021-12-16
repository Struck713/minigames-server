package com.noah.smg.game.kit;

import com.noah.smg.Hub;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.util.ItemBuilder;
import com.noah.smg.util.Lang;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginManager;

public class KitSelectInventory implements Listener {

    private KitManager kitManager;
    private ConnectedPlayer connectedPlayer;
    private Inventory inventory;

    public KitSelectInventory(Hub hub, KitManager kitManager, ConnectedPlayer connectedPlayer) {
        this.kitManager = kitManager;
        this.connectedPlayer = connectedPlayer;
        this.inventory = Bukkit.createInventory(null, 9, "Kits");
        hub.registerEvents(this);

        int i = 0;
        for (Kit kit : kitManager.getKits()) {
            ItemBuilder itemBuilder = new ItemBuilder(kit.getMaterial())
                    .name(ChatColor.YELLOW + kit.getName())
                    .lore(ChatColor.GRAY + kit.getDescription() + "\n" +
                          "\n" +
                          (!kitManager.hasSelected(connectedPlayer, kit) ? ChatColor.GREEN + "Click to select!" : ChatColor.RED + "You have selected this kit."));
            this.inventory.setItem(i, itemBuilder.build());
            i++;
        }

        this.connectedPlayer.getPlayer().openInventory(this.inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        final Inventory inventory = event.getClickedInventory();
        if (inventory == null) {
            return;
        }
        final ItemStack clicked = event.getCurrentItem();
        if (clicked == null) {
            return;
        }
        if (!clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) {
            return;
        }
        final String itemName = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
        if (inventory.equals(this.inventory)) {
            event.setCancelled(true);

            Kit kit = kitManager.getKitByName(itemName);
            kitManager.select(connectedPlayer, kit);

            Player bukkitPlayer = connectedPlayer.getPlayer();
            bukkitPlayer.sendMessage(Lang.get("Kit", "Selected the kit, " + ChatColor.WHITE + kit.getName() + ChatColor.GRAY + "."));
            bukkitPlayer.closeInventory();
        }
    }

    @EventHandler
    public void onClick(InventoryCloseEvent event) { //destroy on close
        final Inventory inventory = event.getInventory();
        if (!inventory.equals(this.inventory)) return;

        this.inventory = null;
        this.connectedPlayer = null;
        this.kitManager = null;
        HandlerList.unregisterAll(this);
    }

}
