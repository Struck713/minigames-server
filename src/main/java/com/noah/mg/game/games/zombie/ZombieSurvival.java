package com.noah.mg.game.games.zombie;

import com.noah.mg.game.Game;
import com.noah.mg.game.games.zombie.gun.GunManager;
import com.noah.mg.game.games.zombie.gun.GunSingleShot;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.listeners.PlayerGameListener;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.player.TitleUtil;
import com.noah.mg.util.world.EntityUtil;
import lombok.AccessLevel;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ZombieSurvival extends Game {


    @Override
    public void load() {
        this.setName("Zombie Survival");
        this.setShortName("ZS");
        this.setInformation(
                "Survive all 50 waves!"
        );

        this.setMinPlayers(1);
        this.setMaxPlayers(8);
        this.setLobbyTime(60);
        this.setUnending(true);
        this.setGameScoreboard(new ZombieSurvivalScoreboard(this, this.getPlayerManager()));

        this.bossBar = Bukkit.createBossBar("Loading..", BarColor.GREEN, BarStyle.SOLID);
        this.gunManager = new GunManager(this.getPlugin());
    }

    @Getter(AccessLevel.PACKAGE) private int wave;
    private BossBar bossBar;
    private GunManager gunManager;

    private java.util.Map<SlimePlayer, Integer> gems;
    private List<Zombie> zombies;
    private int maxZombies;

    @Override
    public void start() {

        this.setTimeMode(true);

        Map map = this.getMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = new ArrayList<>(map.getPoints());

        this.wave = 1;
        this.gems = new HashMap<>();

        for (SlimePlayer player : this.getAlive()) {
            MapPoint point = RandomUtil.random(filePoints);
            player.teleport(point.toLocation(world));
            filePoints.remove(point);

            this.gems.put(player, 0);
            this.bossBar.addPlayer(player.toBukkit());
            this.gunManager.give(player, GunSingleShot.INSTANCE);
        }

        this.zombies = new ArrayList<>();
        this.wave = 0;

        this.bossBar.setTitle("Waiting for game to start...");
        this.bossBar.setProgress(1);
        this.bossBar.setVisible(true);

        this.gunManager.initialize();
    }

    @Override
    public void preUpdate() {
        this.nextWave();
    }

    @Override
    public void update() {
    }

    @Override
    public void stop() {
        for (SlimePlayer player : this.getPlayers()) this.bossBar.removePlayer(player.toBukkit());
        this.gunManager.reset();
    }

    @Override
    public boolean playerDamage(SlimePlayer player, SlimePlayer attacker, double damage) {
        return true;
    }

    @Override
    public boolean entityDamage(SlimePlayer player, LivingEntity entity, double damage) {
        if (!(entity instanceof Zombie)) return true;
        giveGems(player, (int)damage / 2);
        return false;
    }

    @Override
    public boolean entityDeath(SlimePlayer player, LivingEntity entity) {
        if (!(entity instanceof Zombie zombie)) return true;
        giveGems(player, 10);

        this.zombies.remove(zombie);
        if (this.zombies.isEmpty()) this.nextWave();
        this.updateBossBar();

        return false;
    }

    @Override
    public boolean playerDamage(SlimePlayer player, double damage) {
        return false;
    }

    @Override
    public boolean playerInteractWithItem(SlimePlayer playerData, PlayerGameListener.ClickType type, ItemStack itemStack) {
        if (this.gunManager.handle(playerData, type, itemStack)) return true;
        return false;
    }

    public int giveGems(SlimePlayer player, int amount) {
        player.sendMessage(ChatColor.GOLD + "+" + amount);
        return this.gems.put(player, getGems(player) + amount);
    }

    public int getGems(SlimePlayer player) {
        return this.gems.getOrDefault(player, 0);
    }

    private void nextWave() {

        for (Zombie zombie : this.zombies) EntityUtil.kill(zombie);
        this.zombies.clear();
        this.wave++;
        this.maxZombies = 10;

        Map map = this.getMap();
        World world = map.getWorld();
        List<MapPoint> zombieSpawns = map.getPoints("zombie");
        for (int i = 0; i < this.maxZombies; i++) {
            Zombie zombie = world.spawn(RandomUtil.random(zombieSpawns).toLocation(world), Zombie.class);
            this.zombies.add(zombie);
        }

        for (SlimePlayer player : this.getPlayers()) TitleUtil.sendTitle(player, ChatColor.GREEN.toString() + ChatColor.BOLD + "Wave " + this.wave, Lang.number(this.zombies.size(), "zombie", "zombies"));
        this.updateBossBar();
    }

    private void updateBossBar() {
        this.bossBar.setTitle(ChatColor.GREEN.toString() + ChatColor.BOLD + "Wave " + this.wave + ChatColor.RESET + ChatColor.GRAY + " - " + ChatColor.WHITE + Lang.number(this.zombies.size(), "zombie", "zombies"));
        this.bossBar.setProgress(this.zombies.size() / (double)this.maxZombies);
    }

}
