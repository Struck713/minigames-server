package com.noah.smg.game.map;

import com.noah.smg.Hub;
import com.noah.smg.game.GameHandler;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.item.ItemUtil;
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
    private PlayerDataManager playerManager;
    private Inventory mainInventory;

    public MapVoteInventory(Hub hub, GameHandler gameHandler, PlayerDataManager playerManager, MapManager mapManager) {
        this.gameHandler = gameHandler;
        this.playerManager = playerManager;
        this.mapManager = mapManager;
        this.mainInventory = Bukkit.createInventory(null, 9, "Vote");
        hub.registerEvents(this);

        int i = 0;
        for (Map map : mapManager.getMaps()) {
            MapData mapData = map.getData();
            ItemBuilder itemBuilder = new ItemBuilder(Material.PAPER)
                    .name(ServerConstants.PRIMARY_COLOR + mapData.getName())
                    .lore(ChatColor.GRAY + mapData.getDescription() + "\n" +
                          "\n" +
                          ChatColor.GRAY + "by " + ChatColor.WHITE + mapData.authors());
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
        if (inventory == null) return;
        if (inventory.equals(this.mainInventory)) {
            event.setCancelled(true);

            ItemStack clicked = event.getCurrentItem();
            String itemName = ItemUtil.getName(clicked);
            if (itemName == null) return;

            PlayerData connectedPlayer = playerManager.getByPlayer(player);
            Map map = mapManager.getByName(itemName);
            if (map == null) {
                return;
            }

            if (!mapManager.vote(connectedPlayer, map)) {
                player.sendMessage(Lang.get("Map", ChatColor.RED + "You have already voted."));
                return;
            }

            MapData mapData = map.getData();
            player.sendMessage(Lang.get("Map", "Voted for the map, " + ChatColor.WHITE + mapData.getName() + ChatColor.GRAY + "."));
        }
    }

}
