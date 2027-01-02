package com.noah.mg.game.games.hg;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.game.GameSettings;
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
import com.noah.mg.util.world.BlockUtil;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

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

    private static final int SECONDS_BETWEEN_REFILLS = 600;
    private static final int BORDER_SHRINK_SECONDS = 30;

    private int gracePeriod;
    private ArenaBorder arenaBorder;

    public HungerGames() {
        super(GameSettings.builder()
                .minPlayers(2)
                .maxPlayers(16)
                .lobbyDurationSeconds(60)
                .gameDurationSeconds(2100) // 35 min
                .canDropItems(true)
                .canSwapHands(true)
                .canManageInventory(true)
                .doDamage(true)
                .doSaturation(true)
                .build());
    }

    @Override
    public java.util.Map<String, Integer> getRequiredPoints() {
        return java.util.Map.of("spawns", 1, ChestType.CENTER.getKey(), 1, ChestType.BASIC.getKey(), 1);
    }

    @Override
    public void load() {
        this.setName("Hunger Games");
        this.setShortName("HG");
        this.setInformation(
                "Survive, Scavenge, Conquer!",
                "Fight for victory in an ever-shrinking arena, form alliances, and emerge as the ultimate survivor.");

        this.setGameScoreboard(new HungerGamesScoreboard(this));
        this.setKitManager(new KitManager(
                this,
                new DefaultKit()));
    }

    @Override
    public void start() {
        this.teleportAliveToSpawns();

        this.gracePeriod = 30;
        this.placeBorder();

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

        int elapsed = this.getElapsedSeconds();
        if (elapsed % SECONDS_BETWEEN_REFILLS == 0)
            refillChests(ChestType.BASIC);

        if (elapsed % ArenaBorder.SECONDS_BETWEEN_SHRINKS == 0)
            shrinkBorder(elapsed);

    }

    private void placeBorder() {
        Map map = this.getMap();
        List<MapPoint> points = new ArrayList<>(map.getPoints());
        for (ChestType chestType : ChestType.values()) {
            List<MapPoint> chests = map.getPoints(chestType.getKey());
            if (chests != null) points.addAll(chests);
        }

        this.arenaBorder = ArenaBorder.around(points);
        WorldBorder border = map.getWorld().getWorldBorder();
        border.setCenter(this.arenaBorder.centreX(), this.arenaBorder.centreZ());
        border.setSize(this.arenaBorder.sizeAt(0));
    }

    private void shrinkBorder(int elapsed) {
        double size = this.arenaBorder.sizeAt(elapsed);
        if (size >= this.arenaBorder.sizeAt(elapsed - 1)) return;

        this.getMap().getWorld().getWorldBorder().setSize(size, BORDER_SHRINK_SECONDS);
        this.sendGameMessage("The arena is shrinking to " + ChatColor.WHITE + Lang.number((int) size, "block")
                + ChatColor.GRAY + " wide!");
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
            if (block.getType() != Material.CHEST) BlockUtil.setBlock(block, Material.CHEST, false);

            Chest chest = (Chest) block.getState();
            Inventory inventory = chest.getInventory();

            // only empty slots are filled, so a refill never destroys what is already in the chest
            List<Integer> freeSlots = IntStream.range(0, inventory.getSize())
                    .filter(slot -> inventory.getItem(slot) == null)
                    .boxed()
                    .toList();
            int itemCount = ChestLoot.rollItemCount(RandomUtil.RANDOM);
            for (int slot : ChestLoot.pickSlots(freeSlots, itemCount, RandomUtil.RANDOM)) {
                inventory.setItem(slot, chestType.getTable().random());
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
