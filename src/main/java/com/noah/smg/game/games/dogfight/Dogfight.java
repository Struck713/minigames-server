package com.noah.smg.game.games.dogfight;

import com.noah.smg.game.Game;
import com.noah.smg.game.games.dogfight.kits.DefaultKit;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.RandomUtil;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.player.PlayerUtil;
import com.noah.smg.util.player.TitleUtil;
import com.noah.smg.util.world.Cuboid;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class Dogfight extends Game {

    public enum Team {

        RED(Material.RED_STAINED_GLASS, ChatColor.RED),
        BLUE(Material.BLUE_STAINED_GLASS, ChatColor.BLUE),
        GREEN(Material.GREEN_STAINED_GLASS, ChatColor.GREEN),
        ORANGE(Material.ORANGE_STAINED_GLASS, ChatColor.GOLD),
        MAGENTA(Material.MAGENTA_STAINED_GLASS, ChatColor.DARK_PURPLE),
        PINK(Material.PINK_STAINED_GLASS, ChatColor.LIGHT_PURPLE),
        YELLOW(Material.YELLOW_STAINED_GLASS, ChatColor.YELLOW),
        CYAN(Material.CYAN_STAINED_GLASS, ChatColor.DARK_AQUA);

        private Material material;
        private ChatColor color;

        Team(Material material, ChatColor color) {
            this.material = material;
            this.color = color;
        }

        public Material getMaterial() {
            return this.material;
        }

        public ChatColor getColor() {
            return this.color;
        }

    }

    private static final ItemStack ELYTRA = new ItemBuilder(Material.ELYTRA)
            .name(ServerConstants.PRIMARY_COLOR + "Wings")
            .unbreakable(true)
            .build();

    private static final ItemStack ROCKETS = new ItemBuilder(Material.FIREWORK_ROCKET)
            .name(ServerConstants.PRIMARY_COLOR + "Fuel")
            .amount(64)
            .build();

    private PlayerManager playerManager;

    public Dogfight(PlayerManager playerManager) {
        this.playerManager = playerManager;

        this.setName("Dogfight");
        this.setShortName("DF");
        this.setMinPlayers(2);
        this.setMaxPlayers(8);
        this.setLobbyTime(60);
        this.setGameTime(240);
        this.setGameScoreboard(new DogfightScoreboard(this));

        this.setKitManager(new KitManager(
                this,
                new DefaultKit()
        ));

    }

    @Override
    public void load() {

    }

    private Cuboid region;
    private List<Block> created;
    private java.util.Map<PlayerData, Team> teams;

    @Override
    public void start() {
        Map map = this.getSelectedMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = map.getData().getPoints();

        MapPoint lower = filePoints.get(0);
        MapPoint upper = filePoints.get(1);
        this.region = new Cuboid(lower.toLocation(world), upper.toLocation(world));

        this.teams = new HashMap<>();
        this.created = new ArrayList<>();
        this.beginningWait = 10;

        List<Team> teams = new ArrayList<>(Arrays.asList(Team.values()));
        for (PlayerData player : getAlive()) {
            Player bukkitPlayer = player.toBukkit();
            Team team = RandomUtil.random(teams);
            Location location = this.region.getRandom();

            generatePlatform(team, location);
            this.teams.put(player, team);
            teams.remove(team);

            bukkitPlayer.teleport(location);

            PlayerInventory inventory = bukkitPlayer.getInventory();
            inventory.setHeldItemSlot(0);
            inventory.setItem(0, ROCKETS);
            inventory.setChestplate(ELYTRA);
        }

    }

    private int beginningWait;

    @Override
    public void preUpdate() {
        for (PlayerData data : this.getPlayers()) data.getScoreboardWrapper().reset();
    }

    @Override
    public void update() {

        if (this.getAlive().size() <= 1) {
            setState(State.ENDED);
        }

        if (this.beginningWait > 0) {
            --this.beginningWait;
            if (this.beginningWait <= 0) {
                for (Block block : this.created) setAir(block);
                this.created.clear();
            }
        }

    }

    @Override
    public void stop() {
        this.created = null;
        this.teams = null;
    }

    @Override
    public boolean playerDamage(PlayerData player, PlayerData attacker) {
        return false;
    }

    @Override
    public boolean playerDeath(PlayerData player, PlayerData killer) {
        return false;
    }

    public java.util.Map<PlayerData, Team> getTeams() {
        return this.teams;
    }

    private void generatePlatform(Team team, Location location) {
        Material material = team.getMaterial();
        setBlock(location, material);
        setBlock(location.clone().add(1, 0, 1), material);
        setBlock(location.clone().add(1, 0, -1), material);
        setBlock(location.clone().add(-1, 0, 1), material);
        setBlock(location.clone().add(-1, 0, -1), material);
        setBlock(location.clone().add(1, 0, 0), material);
        setBlock(location.clone().add(-1, 0, 0), material);
        setBlock(location.clone().add(0, 0, 1), material);
        setBlock(location.clone().add(0, 0, -1), material);
    }

    private void setBlock(Location location, Material material) {
        Block block = location.getBlock();
        block.setType(material);
        block.getState().update();
        this.created.add(block);
    }

    private void setAir(Block block) {
        block.setType(Material.AIR);
        block.getState().update();
    }

}
