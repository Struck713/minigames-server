package com.noah.smg.game.kit;

import com.noah.smg.Hub;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.item.ItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class KitSelectInventory implements Listener {

    private KitManager kitManager;
    private PlayerData playerData;
    private Inventory inventory;

    public KitSelectInventory(Hub hub, KitManager kitManager, PlayerData connectedPlayer) {
        this.kitManager = kitManager;
        this.playerData = connectedPlayer;
        this.inventory = Bukkit.createInventory(null, 9, "Kits");
        hub.registerEvents(this);

        int i = 0;
        for (Kit kit : kitManager.getKits()) {
            int price = kit.getPrice();
            ItemBuilder itemBuilder = new ItemBuilder(kit.getMaterial())
                    .name(ServerConstants.PRIMARY_COLOR + kit.getName())
                    .lore(ChatColor.GRAY + kit.getDescription(),
                          " ",
                          ChatColor.GRAY + "This kit cost " + ChatColor.WHITE + price + " coins" + ChatColor.GRAY + ".",
                          (!kitManager.hasSelected(connectedPlayer, kit) ? ChatColor.GREEN + "Click to select!" : ChatColor.RED + "Click to purchase."));
            this.inventory.setItem(i, itemBuilder.build());
            i++;
        }

        this.playerData.toBukkit().openInventory(this.inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory inventory = event.getClickedInventory();
        if (inventory == null) return;
        if (inventory.equals(this.inventory)) {
            event.setCancelled(true);

            ItemStack clicked = event.getCurrentItem();
            String itemName = ItemUtil.getName(clicked);
            if (itemName == null) return;

            Player bukkitPlayer = playerData.toBukkit();
            int coins = playerData.getCoins();
            Kit kit = kitManager.getKitByName(itemName);
            if (coins < kit.getPrice()) playerData.sendMessage(Lang.wrong("Kit", "You need %s to purchase this kit!", (kit.getPrice() - coins) + " more coins"));
                else if (kitManager.select(playerData, kit)) bukkitPlayer.sendMessage(Lang.get("Kit", "Selected the kit, " + ChatColor.WHITE + kit.getName() + ChatColor.GRAY + "."));
            else bukkitPlayer.sendMessage(Lang.get("Kit", "You already selected " + ChatColor.WHITE + kit.getName() + ChatColor.GRAY + "!"));
            bukkitPlayer.closeInventory();
        }
    }

    @EventHandler
    public void onClick(InventoryCloseEvent event) { //destroy on close
        final Inventory inventory = event.getInventory();
        if (!inventory.equals(this.inventory)) return;

        this.inventory = null;
        this.playerData = null;
        this.kitManager = null;
        HandlerList.unregisterAll(this);
    }

}
