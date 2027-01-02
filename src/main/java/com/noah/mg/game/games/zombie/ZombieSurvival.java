package com.noah.mg.game.games.zombie;

import com.noah.mg.game.Game;
import com.noah.mg.game.GameSettings;
import com.noah.mg.game.games.zombie.gun.GunManager;
import com.noah.mg.game.games.zombie.gun.GunSingleShot;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.listeners.PlayerGameListener;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.item.ItemId;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.player.TitleUtil;
import com.noah.mg.util.world.EntityUtil;
import lombok.AccessLevel;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class ZombieSurvival extends Game {

    public static final ItemStack SINGLE_AMMO = new ItemBuilder(Material.CLAY_BALL).name("Bullet").id(ItemId.ZOMBIE_SURVIVAL_BULLET).amount(1).build();
    public static final ItemStack SHELLS_AMMO = new ItemBuilder(Material.BRICK).name("Shells").id(ItemId.ZOMBIE_SURVIVAL_SHELLS).amount(1).build();

    public ZombieSurvival() {
        super(GameSettings.builder()
                .minPlayers(1)
                .maxPlayers(8)
                .lobbyDurationSeconds(60)
                .unending(true)
                .build());
    }

    @Override
    public java.util.Map<String, Integer> getRequiredPoints() {
        return java.util.Map.of("spawns", 1, "zombie", 1);
    }

    @Override
    public void load() {
        this.setName("Zombie Survival");
        this.setShortName("ZS");
        this.setInformation(
                "Survive all " + ZombieWaves.FINAL_WAVE + " waves!"
        );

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

        this.wave = 1;
        this.gems = new HashMap<>();

        this.teleportAliveToSpawns();
        for (SlimePlayer player : this.getAlive()) {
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
        // a zombie can also die to the sun, a fall or the void, which no event here reports
        if (this.zombies.removeIf(zombie -> !zombie.isValid())) this.updateBossBar();

        switch (ZombieWaves.progress(this.getAlive().size(), this.wave, this.zombies.size())) {
            case NEXT_WAVE -> this.nextWave();
            case ALL_WAVES_CLEARED -> this.end(new ArrayList<>(this.getAlive()));
            case EVERYONE_DEAD -> this.end(Collections.emptyList());
            case FIGHTING -> {}
        }
    }

    private void end(List<SlimePlayer> survivors) {
        this.setWinners(survivors);
        this.setState(State.ENDED);
    }

    @Override
    public void stop() {
        for (SlimePlayer player : this.getPlayers()) this.bossBar.removePlayer(player.toBukkit());
        this.gunManager.reset();
    }

    @Override
    public void leave(SlimePlayer data) {
        this.bossBar.removePlayer(data.toBukkit());
    }

    @Override
    public boolean playerDamage(SlimePlayer player, SlimePlayer attacker, double damage) {
        return true;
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

    @Override
    public boolean playerHitProjectile(SlimePlayer player, Projectile projectile, Entity target, Block block) {
        if (!(target instanceof Zombie zombie)) return true;
        zombie.damage(15, player.toBukkit());
        return false;
    }

    @Override
    public boolean playerPickupItem(SlimePlayer playerData, Item item) {
        ItemId id = ItemUtil.readId(item.getItemStack());
        if (id == null) return true;

        if (id == ItemId.ZOMBIE_SURVIVAL_BULLET) {
            this.gunManager.giveAmmo(playerData, 5);
            SoundUtil.send(playerData, Sound.ENTITY_CHICKEN_EGG);
            item.remove();
        }

        if (id == ItemId.ZOMBIE_SURVIVAL_SHELLS) {
            this.gunManager.giveAmmo(playerData, 5);
            SoundUtil.send(playerData, Sound.ENTITY_CHICKEN_EGG);
            item.remove();
        }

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
        if (RandomUtil.random(0, 10) <= 3) ItemUtil.drop(zombie.getLocation(), RandomUtil.random(SINGLE_AMMO, SHELLS_AMMO));
        this.updateBossBar();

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
        this.maxZombies = ZombieWaves.zombiesInWave(this.wave);

        Map map = this.getMap();
        World world = map.getWorld();
        List<MapPoint> zombieSpawns = map.getPoints("zombie");
        for (int i = 0; i < this.maxZombies; i++) {
            Zombie zombie = world.spawn(RandomUtil.random(zombieSpawns).toLocation(world), Zombie.class);
            this.zombies.add(zombie);
        }

        for (SlimePlayer player : this.getPlayers()) if (player.isOnline()) TitleUtil.sendTitle(player, ChatColor.GREEN.toString() + ChatColor.BOLD + "Wave " + this.wave, Lang.number(this.zombies.size(), "zombie", "zombies"));
        this.updateBossBar();
    }

    private void updateBossBar() {
        this.bossBar.setTitle(ChatColor.GREEN.toString() + ChatColor.BOLD + "Wave " + this.wave + ChatColor.RESET + ChatColor.GRAY + " - " + ChatColor.WHITE + Lang.number(this.zombies.size(), "zombie", "zombies"));
        this.bossBar.setProgress(ZombieWaves.bossBarProgress(this.zombies.size(), this.maxZombies));
    }

}
