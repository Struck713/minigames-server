package com.noah.mg.game.games.hg;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.game.games.hg.loot.LootItem;
import com.noah.mg.game.games.hg.loot.LootTable;
import com.noah.mg.game.games.tnttag.kit.DefaultKit;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.listeners.PlayerGameListener.ClickType;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.TimeUtil;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.world.BlockUtil;

import lombok.Getter;

public class HungerGames extends Game {

    @Getter
    public enum ChestType {

        BASIC("basic", new LootTable(
            // Weapongs 🔥
            new LootItem(Material.BOW, 1, 25),
            new LootItem(Material.CROSSBOW, 1, 25),
            new LootItem(Material.IRON_SHOVEL, 1, 25),
            new LootItem(Material.IRON_HOE, 1, 25),
            new LootItem(Material.ARROW, 6, 30),
            new LootItem(Material.ARROW, 4, 40),

            // Food
            new LootItem(Material.BREAD, 4, 50),
            new LootItem(Material.BREAD, 8, 30),
            new LootItem(Material.APPLE, 2, 30),
            new LootItem(Material.CARROT, 6, 40),
            new LootItem(Material.CARROT, 12, 25),
            new LootItem(Material.POTATO, 12, 25),
            new LootItem(Material.POTATO, 6, 40),

            // Armor
            new LootItem(Material.LEATHER_HELMET, 1, 50),

            new LootItem(Material.CHAINMAIL_CHESTPLATE, 1, 25),
            new LootItem(Material.CHAINMAIL_LEGGINGS, 1, 25),
            new LootItem(Material.CHAINMAIL_BOOTS, 1, 25),
            new LootItem(Material.CHAINMAIL_HELMET, 1, 25),

            new LootItem(Material.IRON_CHESTPLATE, 1, 4),
            new LootItem(Material.IRON_LEGGINGS, 1, 4),
            new LootItem(Material.IRON_BOOTS, 1, 4),
            new LootItem(Material.IRON_HELMET, 1, 4),
            // Util,
            new LootItem(Material.ENDER_PEARL, 1, 24)
        )),

        CENTER("center", new LootTable(
            // Weapongs 🔥
            new LootItem(Material.BOW, 1, 25),
            new LootItem(Material.CROSSBOW, 1, 25),
            new LootItem(Material.IRON_SHOVEL, 1, 25),
            new LootItem(Material.IRON_HOE, 1, 15),
            new LootItem(Material.DIAMOND_SWORD, 1, 15),
            new LootItem(Material.IRON_SWORD, 1, 25),
            new LootItem(Material.ARROW, 6, 40),
            new LootItem(Material.ARROW, 4, 50),
            new LootItem(Material.ARROW, 8, 30),
            new LootItem(Material.ARROW, 12, 20),
            new LootItem(Material.TRIDENT, 1, 4),
            new LootItem(Material.TOTEM_OF_UNDYING, 1, 1),

            // Food
            new LootItem(Material.BREAD, 4, 50),
            new LootItem(Material.BREAD, 8, 30),
            new LootItem(Material.APPLE, 2, 30),
            new LootItem(Material.CARROT, 6, 40),
            new LootItem(Material.CARROT, 12, 25),
            new LootItem(Material.POTATO, 12, 25),
            new LootItem(Material.POTATO, 6, 40),

            // Armor

            new LootItem(Material.CHAINMAIL_CHESTPLATE, 1, 20),
            new LootItem(Material.CHAINMAIL_LEGGINGS, 1, 20),
            new LootItem(Material.CHAINMAIL_BOOTS, 1, 20),
            new LootItem(Material.CHAINMAIL_HELMET, 1, 20),

            new LootItem(Material.IRON_CHESTPLATE, 1, 15),
            new LootItem(Material.IRON_LEGGINGS, 1, 15),
            new LootItem(Material.IRON_BOOTS, 1, 15),
            new LootItem(Material.IRON_HELMET, 1, 15),

            new LootItem(Material.DIAMOND_CHESTPLATE, 1, 6),
            new LootItem(Material.DIAMOND_LEGGINGS, 1, 6),
            new LootItem(Material.DIAMOND_BOOTS, 1, 6),
            new LootItem(Material.DIAMOND_HELMET, 1, 6),

            // Util
            new LootItem(Material.ENDER_PEARL, 5, 6),
            new LootItem(Material.ENDER_PEARL, 3, 15),
            new LootItem(Material.ENDER_PEARL, 1, 24)
        )),

        LEGEND("legend", new LootTable(
            new LootItem(Material.GOLDEN_APPLE, 1, 2),
            new LootItem(Material.TOTEM_OF_UNDYING, 1, 2)
        ));            
        
        private String key;
        private LootTable table;

        ChestType(String key, LootTable table) {
            this.key = key;
            this.table = table;
        }

    }

    private int gracePeriod;

    @Override
    public void load() {
        this.setName("Hunger Games");
        this.setShortName("HG");
        this.setInformation(
                "Survive, Scavenge, Conquer!",
                "Fight for victory in an ever-shrinking arena, form alliances, and emerge as the ultimate survivor.");

        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(2100); // 35 min

        this.canDropItems(true);
        this.canSwapHands(true);
        this.canManageInventory(true);
        this.doDamage(true);
        this.doSaturation(true);

        this.setGameScoreboard(new HungerGamesScoreboard(this));
        this.setKitManager(new KitManager(
                this,
                new DefaultKit()));
    }

    @Override
    public void start() {
        Map map = this.getMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = new ArrayList(map.getPoints());

        for (SlimePlayer player : this.getAlive()) {
            MapPoint point = RandomUtil.random(filePoints);
            player.toBukkit().teleport(point.toLocation(world));
            filePoints.remove(point);
        }

        this.gracePeriod = 30;

        // setup some defaults
        refillChests(ChestType.CENTER);
        refillChests(ChestType.BASIC);
    }

    @Override
    public void preUpdate() {
        this.sendGameMessage("The grace period will end in " + ChatColor.WHITE + Lang.number(gracePeriod, "second")
                + ChatColor.GRAY + ".");
    }

    @Override
    public void update() {
        /*
         * update:
         * - shrink world border every 5 minutes
         * - refill chests every 10 minutes
         * 
         */

        if (getAlive().size() <= 1) {
            setState(State.ENDED);
            setWinners(this.getAlive());
            return;
        }

        if (isGracePeriod()) {
            gracePeriod--;
            this.sendGameActionBar(ChatColor.WHITE + "The grace period will end in " + ServerConstants.PRIMARY_COLOR
                    + Lang.number(this.gracePeriod, "second") + ChatColor.WHITE + ".");
        }

        if (this.getGameTime() % 600 == 0)
            refillChests(ChestType.BASIC);

    }

    @Override
    public void stop() {
    }

    public void refillChests(ChestType chestType) {
        Map map = this.getMap();
        World world = map.getWorld();

        List<MapPoint> chests = map.getPoints(chestType.getKey());
        for (MapPoint chestPoint : chests) {
            Location location = chestPoint.toLocation(world);

            Block block = location.getBlock();
            BlockUtil.setBlock(block, Material.CHEST, false);

            Chest chest = (Chest) block.getState();
            Inventory inventory = chest.getInventory();
            for (int i = 0; i < RandomUtil.random(3, 7); i++) {
                inventory.setItem(
                        RandomUtil.random(0, 26),
                        chestType.getTable().random());
            }
        }
    }

    

    @Override
    public boolean playerDamage(SlimePlayer player, SlimePlayer attacker, double damage) {
        return isGracePeriod();
    }

    @Override
    public boolean playerInteractWithItem(SlimePlayer playerData, ClickType type, ItemStack itemStack) {
        return false;
    }

    @Override
    public boolean playerInteractAtBlock(SlimePlayer playerData, Block block) {
        return false;
    }

    @Override
    public boolean playerLaunchProjectile(SlimePlayer player, Projectile projectile) {
        return false;
    }

    @Override
    public boolean playerHitProjectile(SlimePlayer player, Projectile projectile, Entity target, Block block) {
        return isGracePeriod();
    }

    public boolean isGracePeriod() {
        return gracePeriod > 0;
    }

}
