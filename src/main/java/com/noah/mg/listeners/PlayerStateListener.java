package com.noah.mg.listeners;

import com.noah.mg.ServerConstants;
import com.noah.mg.cosmetics.CosmeticManager;
import com.noah.mg.cosmetics.CosmeticsMenu;
import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameLobby;
import com.noah.mg.game.PlayerTransport;
import com.noah.mg.game.kit.KitMenu;
import com.noah.mg.game.kit.OwnedKitManager;
import com.noah.mg.game.menu.GameInventory;
import com.noah.mg.hub.parkour.Parkour;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.friends.FriendManager;
import com.noah.mg.player.friends.FriendMenu;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.player.statistics.StatisticsMenu;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemId;
import com.noah.mg.util.item.ItemUtil;
import lombok.AllArgsConstructor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

@AllArgsConstructor
public class PlayerStateListener implements Listener {

    private PlayerManager playerManager;
    private PlayerTransport playerTransport;
    private UUIDManager uuidManager;
    private FriendManager friendManager;
    private StatisticsManager statisticsManager;
    private OwnedKitManager ownedKitManager;
    private CosmeticManager cosmeticsManager;
    private GameInventory gameInventory;
    private DatabaseExecutor database;

    @EventHandler
    public void onItemClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        ItemStack hand = event.getItem();
        Player player = event.getPlayer();
        SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (playerData == null) {
            event.setCancelled(true);
            return;
        }

        if (playerData.isGame()) {
            Game game = playerData.getGame();
            GameLobby lobby = game.getLobby();
            Game.State state = game.getState();
            if (state == Game.State.LOBBY) {
                event.setCancelled(true);

                ItemStack clicked = player.getInventory().getItemInMainHand();
                ItemId id = ItemUtil.readId(clicked);
                if (id == null) return;
                switch (id) {
                    case LOBBY_VOTE:
                        lobby.openMapVoteMenu(playerData);
                        break;
                    case LOBBY_KITS:
                        if (!game.hasKitManager()) {
                            player.sendMessage(Lang.get("Kits", "There are no kits for this game."));
                            break;
                        }
                        KitMenu.open(playerData, game, this.ownedKitManager);
                        break;
                    case LOBBY_HOW_TO_PLAY: game.showInformation(playerData); break;
                }
            }

            if (state == Game.State.STARTED) {
                if (!game.getAlive().contains(playerData)) {
                    event.setCancelled(true);
                    return;
                }

                Action action = event.getAction();
                Game.ClickType type = Game.ClickType.LEFT;
                if (action == Action.RIGHT_CLICK_BLOCK || action == Action.RIGHT_CLICK_AIR) type = Game.ClickType.RIGHT;

                boolean cancelled = false;
                if (hand != null) cancelled = game.playerInteractWithItem(playerData, type, hand);

                if (action == Action.RIGHT_CLICK_BLOCK || action == Action.LEFT_CLICK_BLOCK) {
                    Block block = event.getClickedBlock();
                    // |= so the block is asked even when the item already wants the click cancelled
                    if (block != null) cancelled |= game.playerInteractAtBlock(playerData, type, block);
                }

                // never setCancelled(false): that would undo another listener's cancel
                if (cancelled) event.setCancelled(true);
                return;
            }
        }

        // any named item is held back here, which keeps a game's items unused while its players are frozen
        if (ItemUtil.getName(hand) == null) return;
        ItemId id = ItemUtil.readId(hand);
        if (id != null) {
            switch (id) {
                case HUB_COSMETICS: new CosmeticsMenu.Main(this.cosmeticsManager, playerData); break;
                case HUB_GAME_SELECTOR: this.gameInventory.openInventory(player); break;
                case HUB_FRIENDS: new FriendMenu(playerData, this.playerManager, this.playerTransport, this.uuidManager, this.friendManager, this.statisticsManager, this.database); break;
                case HUB_PROFILE: new StatisticsMenu(playerData, this.statisticsManager, this.ownedKitManager, this.database); break;
            }
        }

        if (!playerData.isEdit()) event.setCancelled(true);
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        SlimePlayer playerData = playerManager.getByPlayer(player);
        if (playerData == null) {
            event.setCancelled(true);
            return;
        }
        if (playerData.isGame()) {
            Game game = playerData.getGame();

            if (!game.getAlive().contains(playerData)) {
                event.setCancelled(true);
                return;
            }

            if (game.getState() == Game.State.STARTED && game.canDropItems()) return;
        }
        if (!playerData.isEdit()) event.setCancelled(true);
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        SlimePlayer playerData = playerManager.getByPlayer(player);
        if (playerData == null) {
            event.setCancelled(true);
            return;
        }
        if (playerData.isGame()) {
            Game game = playerData.getGame();
            if (game.getState() == Game.State.STARTED && game.canSwapHands()) 
                return;
        }

        if (!playerData.isEdit()) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        final Player player = (Player) event.getWhoClicked();
        SlimePlayer playerData = playerManager.getByPlayer(player);
        if (playerData == null) {
            event.setCancelled(true);
            return;
        }
        if (playerData.isGame()) {
            Game game = playerData.getGame();
            if (game.getState() == Game.State.STARTED && game.canManageInventory()) 
                return;
        }

        final Inventory inventory = event.getClickedInventory();
        if (inventory == null) return;
        if (inventory != player.getInventory()) return;

        if (!playerData.isEdit()) event.setCancelled(true);
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent event) {
        final Player player = (Player) event.getEntity();
        final SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (playerData == null) {
            event.setCancelled(true);
            return;
        }
        if (playerData.isGame()) {
            Game game = playerData.getGame();
            if (game.getState() == Game.State.STARTED && game.doSaturation()) 
                return;
        }

        event.setFoodLevel(20);
        event.setCancelled(true);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        Location from = event.getFrom();
        Player player = event.getPlayer();
        SlimePlayer playerData = playerManager.getByPlayer(player);
        if (playerData == null) return;

        // game
        if (playerData.isGame()) {
            Game game = playerData.getGame();
            Game.State state = game.getState();
            if (state == Game.State.LOBBY) {
                if (to.getY() <= 15) player.teleport(ServerConstants.getGameLobbyLocation());
            } else if (state == Game.State.PRE_STARTED) {
                if (to.getWorld() != from.getWorld()) return;
                if (to.getX() != from.getX() || to.getZ() != from.getZ()) event.setCancelled(true);
            } else if (state == Game.State.STARTED) {
                if (to.getY() <= Game.VOID_HEIGHT) {
                    if (game.getAlive().contains(playerData)) game.kill(playerData, "fell into the void.");
                    else player.teleport(this.spectatorReturnLocation(game));
                    return;
                }
                if (game.playerMove(playerData, from, to)) event.setCancelled(true);
            }
            return;
        }

        // hub
        int y = (int) to.getY();
        if (y < 10) {
            player.teleport(ServerConstants.getSpawnLocation());
            return;
        }

        Parkour parkour = playerData.getParkour();
        if (parkour == null) return;
        parkour.doCheckpoint(playerData);

        if (!(y < parkour.getLowBound())) return;
        player.teleport(parkour.getCheckpoint(playerData));
    }

    /** Where to put a spectator who has dropped out of the map, so they do not fall for ever. */
    private Location spectatorReturnLocation(Game game) {
        if (!game.getAlive().isEmpty()) return game.getAlive().get(0).toBukkit().getLocation();
        return game.getMap().getPoints().get(0).toLocation(game.getMap().getWorld());
    }

    @EventHandler
    public void onLead(PlayerLeashEntityEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onArmorStand(PlayerArmorStandManipulateEvent event) {
        Player player = event.getPlayer();
        SlimePlayer playerData = playerManager.getByPlayer(player);
        if (playerData == null || !playerData.isEdit()) event.setCancelled(true);
    }

}
