package com.noah.smg.game.map;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.manager.PlayerManager;
import com.noah.smg.util.ItemBuilder;
import com.noah.smg.util.Lang;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class MapVoteInventory implements Listener {

    private MapManager mapManager;
    private GameHandler gameHandler;
    private PlayerManager playerManager;
    private Inventory mainInventory;

    public MapVoteInventory(Hub hub, GameHandler gameHandler, PlayerManager playerManager, MapManager mapManager) {
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
        this.mapManager = mapManager;
        this.mainInventory = Bukkit.createInventory(null, 9, "Vote");
        hub.registerEvents(this);

        int i = 0;
        for (Map map : mapManager.getMaps()) {
            ItemBuilder itemBuilder = new ItemBuilder(Material.PAPER)
                    .name(ChatColor.YELLOW + map.getName())
                    .lore(ChatColor.GRAY + map.getDescription() + "\n" +
                          "\n" +
                          ChatColor.GRAY + "by " + ChatColor.WHITE + map.authors());
            mainInventory.setItem(i, itemBuilder.build());
            i++;
        }

    }

    public void openInventory(final Player player) {
        player.openInventory(this.mainInventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        final Player player = (Player) event.getWhoClicked();
        final Inventory inventory = event.getClickedInventory();
        if (inventory == null) {
            return;
        }
        final String name = inventory.getName();
        if (name == null) {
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
        if (inventory.equals(this.mainInventory)) {
            event.setCancelled(true);
            ConnectedPlayer connectedPlayer = playerManager.getByPlayer(player);
            Map map = mapManager.getByName(itemName);
            if (map == null) {
                return;
            }
            if (!mapManager.vote(connectedPlayer, map)) {
                player.sendMessage(Lang.get("Map", ChatColor.RED + "You have already voted."));
                return;
            }
            player.sendMessage(Lang.get("Map", "Voted for the map, " + ChatColor.WHITE + map.getName() + ChatColor.GRAY + "."));
        }
    }

}
