package com.noah.mg.game.games.ma.games;

import com.noah.mg.game.Game;
import com.noah.mg.game.games.ma.MicroGame;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.TitleUtil;
import com.noah.mg.util.world.Cuboid;
import com.noah.mg.util.world.EntityUtil;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnimalHunt extends MicroGame {

    public static final ItemStack STICK = new ItemBuilder(Material.STICK).name(ChatColor.WHITE + "A literal stick").build();
    public static final int DEFAULT_UPDATE_TIMER = 2;

    private List<LivingEntity> spawned;
    private Map<PlayerData, Integer> points;
    private List<Location> spawns;

    @Override
    public void init() {
        this.points = new HashMap<>();
        this.spawned = new ArrayList<>();

        com.noah.mg.game.map.Map map = this.getGame().getMap();
        World world = map.getWorld();
        this.spawns = map.getPoints("farm").stream()
                .map(point -> point.toLocation(world))
                .collect(Collectors.toList());

        for (PlayerData player : this.getGame().getPlayers()) {
            player.teleport(RandomUtil.random(this.spawns));
            player.getInventory().setItem(0, STICK);
        }

        this.updateTimer = DEFAULT_UPDATE_TIMER;
    }

    @Override
    public void start() {
    }

    private int updateTimer;

    @Override
    public void update() {

        Game game = this.getGame();
        game.getPlayers().forEach(playerData -> TitleUtil.sendActionBar(playerData, ChatColor.GOLD.toString() + this.getPoints(playerData) + " points"));

        this.updateTimer--;
        if (this.updateTimer <= 0) {
            this.spawn();
            this.updateTimer = DEFAULT_UPDATE_TIMER;
        }
    }

    @Override
    public void end() {
        this.updateTimer = 0;
        this.spawned.forEach(EntityUtil::kill);
        this.spawned = null;
        this.points.clear();
        this.points = null;
        this.spawns.clear();
        this.spawns = null;
    }

    public boolean entityDeath(PlayerData player, LivingEntity entity) {
        EntityType type = entity.getType();

        if (entity.isCustomNameVisible()) return false;

        if (type == EntityType.COW) {
            this.addPoints(player, 5);
            return false;
        } else if (type == EntityType.SHEEP) {
            this.addPoints(player, 3);
            return false;
        } else if (type == EntityType.CHICKEN) {
            this.addPoints(player, 1);
            EntityUtil.kill(entity);
            return false;
        }
        return true;
    }

    public boolean entityDamage(PlayerData player, LivingEntity entity) {
        if (entity.isCustomNameVisible()) {
            this.setPoints(player, this.getPoints(player) / 2);
            EntityUtil.kill(entity);
            return true;
        }
        return false;
    }

    private void spawn() {
        Location location = RandomUtil.random(this.spawns);
        int rand = RandomUtil.random(0, 100);
        if (rand >= 50) this.spawn(location, Chicken.class, 1);
        else if (rand <= 15) this.spawn(location, Cow.class, 5);
        else this.spawn(location, Sheep.class, 3);
    }

    private <T extends LivingEntity> void spawn(Location location, Class<T> entity, int health) {
        T newEntity = location.getWorld().spawn(location, entity);
        newEntity.setHealth(health);
        this.spawned.add(newEntity);

        if (RandomUtil.random(0, 100) <= 5) {
            newEntity.setCustomName(ChatColor.RED.toString() + ChatColor.BOLD + "-50%");
            newEntity.setCustomNameVisible(true);
        }

    }

    private void addPoints(PlayerData player, int points) {
        setPoints(player, this.getPoints(player) + points);
    }

    private void setPoints(PlayerData player, int points) {
        this.points.put(player, points);
    }

    private int getPoints(PlayerData player) {
        return this.points.getOrDefault(player, 0);
    }

}
