package com.noah.smg.game.games.dogfight;

import com.noah.smg.game.Game;
import com.noah.smg.game.GameListener;
import com.noah.smg.game.games.dogfight.kits.BomberKit;
import com.noah.smg.game.games.dogfight.kits.DefaultKit;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.RandomUtil;
import com.noah.smg.ServerConstants;
import com.noah.smg.util.item.ItemUtil;
import com.noah.smg.util.player.SoundUtil;
import com.noah.smg.util.world.Cuboid;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class Dogfight extends Game {

    public enum Team {

        RED(Material.RED_STAINED_GLASS, ChatColor.RED, Color.RED),
        BLUE(Material.BLUE_STAINED_GLASS, ChatColor.BLUE, Color.BLUE),
        GREEN(Material.GREEN_STAINED_GLASS, ChatColor.GREEN, Color.GREEN),
        ORANGE(Material.ORANGE_STAINED_GLASS, ChatColor.GOLD, Color.ORANGE),
        MAGENTA(Material.MAGENTA_STAINED_GLASS, ChatColor.DARK_PURPLE, Color.FUCHSIA),
        PINK(Material.PINK_STAINED_GLASS, ChatColor.LIGHT_PURPLE, Color.PURPLE),
        YELLOW(Material.YELLOW_STAINED_GLASS, ChatColor.YELLOW, Color.YELLOW),
        CYAN(Material.CYAN_STAINED_GLASS, ChatColor.DARK_AQUA, Color.AQUA);

        private Material material;
        private ChatColor color;
        private Particle.DustOptions dustOptions;

        Team(Material material, ChatColor color, Color dustColor) {
            this.material = material;
            this.color = color;
            this.dustOptions = new Particle.DustOptions(dustColor, 1);
        }

        public Material getMaterial() {
            return this.material;
        }

        public ChatColor getColor() {
            return this.color;
        }

        public Particle.DustOptions getDustOptions() {
            return dustOptions;
        }
    }

    private PlayerManager playerManager;

    public Dogfight(PlayerManager playerManager) {
        this.playerManager = playerManager;

        this.setName("Dogfight");
        this.setShortName("DF");
        this.setInformation(
                ServerConstants.PRIMARY_COLOR + "Super Hoe: ",
                " - " + ChatColor.GRAY + "Right-click" + ChatColor.RESET + " to shoot a beam of energy at your enemies.",
                " - " + ChatColor.GRAY + "Left-click" + ChatColor.RESET + " to super boost your Elytra!",
                " ",
                ServerConstants.PRIMARY_COLOR + "Bomb: ",
                " - " + ChatColor.GRAY + "Right-click" + ChatColor.RESET + " throw the bomb.",
                " - " + ChatColor.GRAY + "Left-click" + ChatColor.RESET + " to drop it at your position.",
                " ",
                ChatColor.WHITE + "Don't touch the ground. If you touch the ground, you will slowly lose hunger and health!"
        );

        this.setMinPlayers(2);
        this.setMaxPlayers(8);
        this.setLobbyTime(60);
        this.setGameTime(240);
        this.setGameScoreboard(new DogfightScoreboard(this));

        this.setKitManager(new KitManager(
                this,
                new DefaultKit(),
                new BomberKit()
        ));

    }

    @Override
    public void load() {

    }

    private Cuboid region;
    private List<Block> created;
    private java.util.Map<PlayerData, Team> teams;
    private List<LivingEntity> glowing;
    private BukkitTask flightCheckTask;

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
        this.glowing = new ArrayList<>();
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
        }

        this.getKitManager().applyAll();
    }

    private int beginningWait;

    @Override
    public void preUpdate() {
        for (PlayerData data : this.getPlayers()) data.getScoreboardWrapper().reset();
        this.flightCheckTask = new DogfightFlightCheck(this).runTaskTimer(this.getPlugin(), 100l, 10l);
    }

    private int kitUpdate = 0;

    @Override
    public void update() {

        for (LivingEntity glow : this.glowing) glow.setGlowing(false);
        this.glowing.clear();

        if (this.getAlive().size() <= 1) {
            setState(State.ENDED);
            return;
        }

        if (this.beginningWait > 0) {
            --this.beginningWait;
            if (this.beginningWait <= 0) {
                for (Block block : this.created) setAir(block);
                this.created.clear();
            }
        }

        this.kitUpdate++;
        if (this.kitUpdate % 3 == 0) getKitManager().updateAll();

    }

    @Override
    public void stop() {
        this.created = null;
        this.teams = null;
        this.flightCheckTask.cancel();
        this.flightCheckTask = null;

        for (LivingEntity glow : this.glowing) glow.setGlowing(false);
        this.glowing.clear();
        this.glowing = null;
    }

    @Override
    public boolean playerDamage(PlayerData player, PlayerData attacker) {
        return false;
    }

    @Override
    public boolean playerDamage(PlayerData player) {
        return false;
    }

    @Override
    public boolean playerDeath(PlayerData player, PlayerData killer) {
        return false;
    }

    @Override
    public boolean playerInteractWithItem(PlayerData playerData, GameListener.ClickType type, ItemStack itemStack) {
        String name = ItemUtil.getName(itemStack);
        if (name == null) return false;

        if (name.equalsIgnoreCase("Bomb")) {
            Player bukkitPlayer = playerData.toBukkit();
            PlayerInventory inventory = bukkitPlayer.getInventory();
            itemStack.setAmount(itemStack.getAmount() - 1);
            if (itemStack.getAmount() <= 0) inventory.remove(itemStack);

            SoundUtil.send(bukkitPlayer, Sound.ENTITY_GHAST_SHOOT, 2f, 1f);
            TNTPrimed primed = bukkitPlayer.getWorld().spawn(bukkitPlayer.getEyeLocation(), TNTPrimed.class);
            primed.setSource(bukkitPlayer);
            primed.setFuseTicks(25);

            if (type == GameListener.ClickType.LEFT) primed.setVelocity(bukkitPlayer.getLocation().getDirection().clone().multiply(1.5));
            return true;
        }

        if (name.equalsIgnoreCase("Super Hoe")) {
            if (type == GameListener.ClickType.LEFT) shoot(playerData, 30, 5);
            return true;
        }

        return false;
    }

    public java.util.Map<PlayerData, Team> getTeams() {
        return this.teams;
    }

    private void shoot(PlayerData playerData, int blocks, double damage) {
        Team team = this.teams.get(playerData);
        Player player = playerData.toBukkit();
        World world = player.getWorld();

        Location start = player.getEyeLocation();
        Vector direction = start.getDirection();
        Vector scaledDir = direction.clone().normalize().multiply(blocks);
        double x = scaledDir.getX() + start.getX();
        double y = scaledDir.getY() + start.getY();
        double z = scaledDir.getZ() + start.getZ();
        Location end = new Location(world, x, y, z);

        double space = 0.25;
        double distance = start.distance(end);
        Vector p1 = start.toVector();
        Vector p2 = end.toVector();
        Vector vector = p2.clone().subtract(p1).normalize().multiply(space);
        double length = 0;

        Particle.DustOptions dustOptions = team.getDustOptions();
        for (; length < distance; p1.add(vector)) {
            world.spawnParticle(Particle.REDSTONE, p1.getX(), p1.getY(), p1.getZ(), 1, 0, 0, 0, 0, dustOptions);
            length += space;
        }

        SoundUtil.send(player, Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 2f, 0.5f);
        RayTraceResult result = world.rayTraceEntities(start, direction, blocks, entity -> !entity.equals(player));
        if (result == null) return;

        Entity entity = result.getHitEntity();
        if (!(entity instanceof LivingEntity)) return;

        LivingEntity living = (LivingEntity) entity;
        living.damage(damage, player);
        SoundUtil.send(player, Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1);

        living.setGlowing(true);
        this.glowing.add(living);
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
