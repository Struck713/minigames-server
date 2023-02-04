package com.noah.smg.hub.inventory;

import com.noah.smg.Hub;
import com.noah.smg.hub.entity.pets.Pet;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.ServerConstants;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.item.ItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class CosmeticsInventory implements Listener {

    private PlayerData playerData;
    private Inventory inventory;

    public CosmeticsInventory(Hub hub, PlayerData playerData) {
        this.playerData = playerData;
        this.inventory = Bukkit.createInventory(null, 9, "Cosmetics");
        hub.registerEvents(this);

        int i = 0;
        for (Pet.Type type : Pet.Type.values()) {
            ItemBuilder itemBuilder = new ItemBuilder(type.getMaterial())
                    .name(ServerConstants.PRIMARY_COLOR + type.getName())
                    .lore(
                        ChatColor.GRAY + type.getDescription(),
                        " ",
                        " ",
                        ChatColor.RED + "You do not own this pet!"
                    );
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

//            Player bukkitPlayer = playerData.toBukkit();
//            Kit kit = kitManager.getKitByName(itemName);
//            if (kitManager.select(playerData, kit)) bukkitPlayer.sendMessage(Lang.get("Kit", "Selected the kit, " + ChatColor.WHITE + kit.getName() + ChatColor.GRAY + "."));
//            else bukkitPlayer.sendMessage(Lang.get("Kit", "You already selected " + ChatColor.WHITE + kit.getName() + ChatColor.GRAY + "!"));
//            bukkitPlayer.closeInventory();
        }
    }

    @EventHandler
    public void onClick(InventoryCloseEvent event) { //destroy on close
        final Inventory inventory = event.getInventory();
        if (!inventory.equals(this.inventory)) return;

        this.inventory = null;
        this.playerData = null;
        HandlerList.unregisterAll(this);
    }

}
