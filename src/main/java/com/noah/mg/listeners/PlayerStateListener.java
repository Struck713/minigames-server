package com.noah.mg.listeners;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.cosmetics.CosmeticManager;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameLobby;
import com.noah.mg.game.menu.GameInventory;
import com.noah.mg.game.menu.MapVoteInventory;
import com.noah.mg.hub.parkour.Parkour;
import com.noah.mg.menu.menus.CosmeticsMenu;
import com.noah.mg.menu.menus.FriendMenu;
import com.noah.mg.menu.menus.StatisticsMenu;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.UUIDManager;
import com.noah.mg.player.friends.FriendManager;
import com.noah.mg.player.KitManager;
import com.noah.mg.player.StatisticsManager;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemUtil;
import lombok.AllArgsConstructor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

@AllArgsConstructor
public class PlayerStateListener implements Listener {

    private Hub plugin;
    private PlayerManager playerManager;
    private UUIDManager uuidManager;
    private FriendManager friendManager;
    private StatisticsManager statisticsManager;
    private KitManager playerKitManager;
    private CosmeticManager cosmeticsManager;
    private GameInventory gameInventory;

    @EventHandler
    public void onItemClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        ItemStack hand = event.getItem();
        Player player = event.getPlayer();
        SlimePlayer playerData = this.playerManager.getByPlayer(player);

        if (playerData.isGame()) {
            Game game = playerData.getGame();
            GameLobby lobby = game.getLobby();
            Game.State state = game.getState();
            if (state == Game.State.LOBBY) {
                event.setCancelled(true);

                ItemStack clicked = player.getInventory().getItemInMainHand();
                String name = ItemUtil.getName(clicked);
                if (name == null) return;
                switch (name) {
                    case "Vote":
                        MapVoteInventory inventory = lobby.getMapVoteInventory();
                        inventory.open(player);
                        break;
                    case "Kits":
                        if (!game.hasKitManager()) {
                            player.sendMessage(Lang.get("Kits", "There are no kits for this game."));
                            break;
                        }
                        com.noah.mg.game.kit.KitManager kitManager = game.getKitManager();
                        kitManager.open(playerData, this.playerKitManager);
                        break;
                    case "How To Play": game.showInformation(playerData); break;
                }
            }

            if (state == Game.State.STARTED) {
                if (!game.getAlive().contains(playerData)) {
                    event.setCancelled(true);
                    return;
                }

                Action action = event.getAction();
                PlayerGameListener.ClickType type = PlayerGameListener.ClickType.LEFT;
                if (action == Action.RIGHT_CLICK_BLOCK || action == Action.RIGHT_CLICK_AIR) type = PlayerGameListener.ClickType.RIGHT;

                if (hand != null) {
                    boolean cancelled = game.playerInteractWithItem(playerData, type, hand);
                    event.setCancelled(cancelled);
                }

                if (action == Action.RIGHT_CLICK_BLOCK || action == Action.LEFT_CLICK_BLOCK) {
                    Block block = event.getClickedBlock();
                    if (block == null) return;

                    boolean cancelled = game.playerInteractAtBlock(playerData, type, block);
                    event.setCancelled(cancelled);
                }
                return;
            }
        }

        String name = ItemUtil.getName(hand);
        if (name == null) return;
        switch (name) {
            case "Cosmetics": new CosmeticsMenu.Main(this.cosmeticsManager, playerData); break;
            case "Game Selector": this.gameInventory.openInventory(player); break;
            case "Friends": new FriendMenu(this.plugin, playerData, this.playerManager, this.uuidManager, this.friendManager, this.statisticsManager); break;
            case "My Profile": new StatisticsMenu(this.plugin, playerData, this.statisticsManager, this.playerKitManager); break;
        }

        event.setCancelled(!playerData.isEdit());
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        SlimePlayer playerData = playerManager.getByPlayer(player);
        if (playerData.isGame()) {
            Game game = playerData.getGame();

            if (!game.getAlive().contains(playerData)) {
                event.setCancelled(true);
                return;
            }

            if (game.getState() == Game.State.STARTED && game.canDropItems()) return;
        }
        event.setCancelled(!playerData.isEdit());
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        SlimePlayer playerData = playerManager.getByPlayer(player);
        if (playerData.isGame()) {
            Game game = playerData.getGame();
            if (game.getState() == Game.State.STARTED && game.canSwapHands()) 
                return;
        }

        event.setCancelled(!playerData.isEdit());
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        final Player player = (Player) event.getWhoClicked();
        SlimePlayer playerData = playerManager.getByPlayer(player);
        if (playerData.isGame()) {
            Game game = playerData.getGame();
            if (game.getState() == Game.State.STARTED && game.canManageInventory()) 
                return;
        }

        final Inventory inventory = event.getClickedInventory();
        if (inventory == null) return;
        if (inventory != player.getInventory()) return;

        event.setCancelled(!playerData.isEdit());
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent event) {
        final Player player = (Player) event.getEntity();
        final SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (playerData.isGame()) {
            Game game = playerData.getGame();
            if (game.getState() == Game.State.STARTED && game.doSaturation()) 
                return;
        }

        event.setFoodLevel(20);
        event.setCancelled(true);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof Player)) return;

        Player player = (Player) entity;
        SlimePlayer playerData = this.playerManager.getByPlayer(player);
        if (playerData == null) return;

        double damage = event.getDamage();
        if (playerData.isGame()) {

            Game game = playerData.getGame();
            if (game.getState() != Game.State.STARTED) {
                event.setCancelled(true);
                return;
            }

            if (player.getHealth() - damage <= 0) {
                game.playerDeath(playerData, null);
                game.kill(playerData, "died.");
                event.setCancelled(true);
                return;
            }

            EntityDamageEvent.DamageCause cause = event.getCause();
            if (cause == EntityDamageEvent.DamageCause.CONTACT || cause == EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;

            boolean cancelled = game.playerDamage(playerData, damage);
            event.setCancelled(cancelled);
            return;
        }

        event.setDamage(0.0);
        event.setCancelled(true);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        Location from = event.getFrom();
        Player player = event.getPlayer();
        SlimePlayer playerData = playerManager.getByPlayer(player);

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
                event.setCancelled(game.playerMove(playerData, from, to));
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
        event.setCancelled(!playerData.isEdit());
    }

}
