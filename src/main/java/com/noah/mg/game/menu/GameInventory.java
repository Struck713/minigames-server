package com.noah.mg.game.menu;

import com.noah.mg.Hub;
import com.noah.mg.game.GameItems;
import com.noah.mg.game.GameManager;
import com.noah.mg.game.PlayerTransport;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import org.bukkit.entity.Player;

/** Opens the game selector and the lobby list of each game. */
public class GameInventory {

    private final Hub plugin;
    private final GameManager gameManager;
    private final PlayerManager playerManager;
    private final PlayerTransport playerTransport;

    public GameInventory(Hub plugin, GameManager gameManager, PlayerManager playerManager, PlayerTransport playerTransport) {
        this.plugin = plugin;
        this.gameManager = gameManager;
        this.playerManager = playerManager;
        this.playerTransport = playerTransport;
    }

    public void openInventory(Player player) {
        new Selector(this.playerManager.getByPlayer(player));
    }

    public void openLobbyInventory(Player player, GameItems gameItem) {
        new GameItemInventory(this.plugin, this, this.playerManager.getByPlayer(player), gameItem, this.gameManager, this.playerTransport);
    }

    private class Selector extends RefreshingMenu {

        private Selector(SlimePlayer viewer) {
            super(viewer, "Game Selector", 36);
            this.openAndRefresh(plugin, () -> {
                this.addGame(viewer, 11, GameItems.TNTTAG);
                this.addGame(viewer, 13, GameItems.HUNGER_GAMES);
                this.addGame(viewer, 15, GameItems.ZOMBIE_SURVIVAL);
                this.addGame(viewer, 20, GameItems.ICE_BALL);
                this.addGame(viewer, 22, GameItems.MURDER_MYSTERY);
                this.addGame(viewer, 24, GameItems.BLOCK_HUNT);
            });
        }

        private void addGame(SlimePlayer viewer, int slot, GameItems gameItem) {
            this.addButton(slot, gameItem.getItem(gameManager),
                    clickType -> openLobbyInventory(viewer.toBukkit(), gameItem));
        }

    }

}
