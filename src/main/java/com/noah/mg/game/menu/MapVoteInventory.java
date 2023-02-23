package com.noah.mg.game.menu;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.game.GameLobby;
import com.noah.mg.game.map.MapInformation;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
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

    private GameLobby lobby;
    private PlayerManager playerManager;
    private Inventory mainInventory;

    public MapVoteInventory(Hub hub, PlayerManager playerManager, GameLobby lobby) {
        this.playerManager = playerManager;
        this.lobby = lobby;
        this.mainInventory = Bukkit.createInventory(null, 9, "Vote");
        hub.registerEvents(this);

        this.update();
    }

    public void update() {
        int i = 0;
        for (MapInformation map : this.lobby.getMapStore().getMaps()) {
            ItemBuilder itemBuilder = new ItemBuilder(Material.PAPER)
                    .name(ServerConstants.PRIMARY_COLOR + map.getName() + ChatColor.GRAY + " (" + Lang.number(this.lobby.getVotes(map), "vote") + ")")
                    .lore(ChatColor.GRAY + Lang.separate(map.getDescription(), 30, "\n" + ChatColor.GRAY) + "\n" +
                            "\n" +
                            ChatColor.GRAY + "by " + ChatColor.WHITE + map.listAuthors());
            this.mainInventory.setItem(i, itemBuilder.build());
            i++;
        }
    }

    public void open(Player player) {
        player.openInventory(this.mainInventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        final Player bukkitPlayer = (Player) event.getWhoClicked();
        final Inventory inventory = event.getClickedInventory();
        if (inventory == null) return;
        if (inventory.equals(this.mainInventory)) {
            event.setCancelled(true);

            ItemStack clicked = event.getCurrentItem();
            String itemName = ItemUtil.getName(clicked);
            if (itemName == null) return;

            PlayerData player = playerManager.getByPlayer(bukkitPlayer);
            MapInformation map = this.lobby.getMapStore().getByName(itemName.substring(0, itemName.indexOf('(') - 1)); // goofy
            if (map == null) {
                return;
            }

            bukkitPlayer.closeInventory();

            if (!this.lobby.vote(player, map)) {
                bukkitPlayer.sendMessage(Lang.get("Map", ChatColor.RED + "You have already voted for that map!"));
                return;
            }

            bukkitPlayer.sendMessage(Lang.get("Map", "Voted for the map, %s by %s.", map.getName(), map.listAuthors()));
        }
    }

}
