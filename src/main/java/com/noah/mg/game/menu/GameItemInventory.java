package com.noah.mg.game.menu;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.game.GameItems;
import com.noah.mg.game.GameLobby;
import com.noah.mg.game.GameManager;
import com.noah.mg.game.PlayerTransport;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class GameItemInventory extends RefreshingMenu {

    private static final int SIZE = 9;

    private static final ItemStack BACK = new ItemBuilder(Material.OAK_DOOR)
            .name(ServerConstants.PRIMARY_COLOR + "Go Back")
            .build();

    GameItemInventory(Hub plugin,
                      GameInventory gameInventory,
                      SlimePlayer viewer,
                      GameItems gameItem,
                      GameManager gameManager,
                      PlayerTransport playerTransport) {
        super(viewer, title(gameItem), SIZE);

        this.openAndRefresh(plugin, () -> {
            this.addButton(8, BACK, clickType -> gameInventory.openInventory(viewer.toBukkit()));

            List<GameLobby> lobbies = gameManager.findAll(gameItem);
            for (int slot = 0; slot < Math.min(lobbies.size(), SIZE); ++slot) {
                GameLobby lobby = lobbies.get(slot);
                this.addButton(slot, gameItem.getLobbyItem(gameManager, slot),
                        clickType -> playerTransport.sendToLobby(viewer, lobby));
            }
        });
    }

    private static String title(GameItems gameItem) {
        String name = gameItem.getName();
        return "Game Selector > " + (name.length() > 14 ? name.substring(0, 13) + "..." : name);
    }

}
