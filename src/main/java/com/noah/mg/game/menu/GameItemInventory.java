package com.noah.mg.game.menu;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.game.GameItems;
import com.noah.mg.game.GameLobby;
import com.noah.mg.game.GameManager;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class GameItemInventory implements Listener {

    private static final ItemStack BACK = new ItemBuilder(Material.OAK_DOOR)
            .name(ServerConstants.PRIMARY_COLOR + "Go Back")
            .build();

    private GameInventory gameInventory;
    private GameItems gameItem;
    private Inventory inventory;

    private GameManager gameManager;
    private PlayerManager playerManager;

    public GameItemInventory(Hub hub,
                             GameInventory gameInventory,
                             GameItems gameItem,
                             GameManager gameManager,
                             PlayerManager playerManager) {
        this.gameManager = gameManager;
        this.playerManager = playerManager;

        this.gameItem = gameItem;
        String name = this.gameItem.getName();
        this.inventory = Bukkit.createInventory(null, 9, "Game Selector > " + (name.length() > 14 ? name.substring(0, 13) + "..." : name));
        this.gameInventory = gameInventory;

        hub.registerEvents(this);
    }

    public void openInventory(Player player) {
        player.openInventory(this.inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Player bukkitPlayer = (Player) event.getWhoClicked();
        InventoryView view = event.getView();
        if (view == null) return;
        Inventory inventory = view.getTopInventory();
        if (inventory == null) return;

        if (inventory.equals(this.inventory)) {
            event.setCancelled(true);

            ItemStack clicked = event.getCurrentItem();
            String itemName = ItemUtil.getName(clicked);
            if (itemName == null) return;

            if (itemName.equalsIgnoreCase("Go Back")) {
                gameInventory.openInventory(bukkitPlayer);
                return;
            }

            int clickedSlot = event.getSlot();
            if (clickedSlot < 0) return;

            List<GameLobby> lobbies = this.gameManager.findAll(this.gameItem);
            if (lobbies.size() <= clickedSlot) return;

            PlayerData player = this.playerManager.getByPlayer(bukkitPlayer);
            this.playerManager.transport(player, lobbies.get(clickedSlot));
        }
    }

    public GameItems getGameItem() {
        return this.gameItem;
    }

    public void update() {
        this.inventory.setItem(8, GameItemInventory.BACK);
        List<GameLobby> gameLobbies = this.gameManager.findAll(this.gameItem);
        for (int j = 0; j < gameLobbies.size(); ++j) this.inventory.setItem(j, this.gameItem.getLobbyItem(this.gameManager, j));
    }
}
