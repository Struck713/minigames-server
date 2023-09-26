package com.noah.mg.game.games.iceball;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.game.cooldown.CooldownManager;
import com.noah.mg.game.games.iceball.kits.HotSwapKit;
import com.noah.mg.game.games.iceball.kits.LeaperKit;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.listeners.PlayerGameListener;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import com.noah.mg.util.world.BlockUtil;
import com.noah.mg.util.world.Cuboid;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.List;

public class IceBall extends Game {

    private static final ItemStack BOW = new ItemBuilder(Material.BOW).name(ServerConstants.PRIMARY_COLOR + "Snowball Cannon").build();
    private static final ItemStack ARROW = new ItemBuilder(Material.ARROW).name(ServerConstants.PRIMARY_COLOR + "Snowball").build();

    private CooldownManager cooldownManager;

    @Override
    public void load() {
        this.setName("Ice Ball");
        this.setShortName("IB");
        this.setInformation(
                ChatColor.WHITE + "Shoot the ground to slowly break it and spleef other players!"
        );

        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(240);
        this.canDropItems(false);
        this.setGameScoreboard(new IceBallScoreboard(this));

        this.setKitManager(new KitManager(
                this,
                KitManager.DEFAULT_KIT,
                new LeaperKit(),
                new HotSwapKit()
        ));

        this.cooldownManager = new CooldownManager(this, 20, ChatColor.DARK_AQUA, ChatColor.WHITE);
    }

    @Override
    public void preUpdate() {
        for (SlimePlayer data : this.getPlayers()) data.getScoreboardWrapper().reset();
    }

    @Override
    public void start() {
        Map map = this.getMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = map.getPoints();
        MapPoint a = filePoints.get(0);
        MapPoint b = filePoints.get(1);

        Cuboid region = new Cuboid(a.toLocation(world), b.toLocation(world));
        for (SlimePlayer player : this.getAlive()) {
            Location location = region.getRandom();
            player.teleport(location);
            player.getInventory().setItem(0, BOW);
        }

        this.getKitManager().applyAll();
    }

    private int arrows;

    @Override
    public void update() {

        this.cooldownManager.update();

        if (this.getAlive().size() <= 1) {
            setState(State.ENDED);
            setWinners(this.getAlive());
            return;
        }

        this.arrows++;
        if (this.arrows >= 5) {
            this.arrows = 0;

            // one more arrow every 60 seconds
            ARROW.setAmount((int) Math.ceil(this.getLobby().getTime() / 60D));
            this.getAlive().forEach(player -> player.getInventory().addItem(ARROW));
        }
    }

    @Override
    public void stop() {
        this.arrows = 0;
        this.cooldownManager.reset();
    }

    @Override
    public boolean playerLaunchProjectile(SlimePlayer player, Projectile projectile) {
        if (!(projectile instanceof Arrow)) return false;
        
        projectile.remove();
        
        PlayerInventory inventory = player.getInventory();
        int arrowSlot = inventory.first(Material.ARROW);
        ItemStack arrows = inventory.getItem(arrowSlot);
        arrows.setAmount(arrows.getAmount() - 1);
        inventory.setItem(arrowSlot, arrows);

        Player bukkitPlayer = player.toBukkit();
        Snowball snowball = bukkitPlayer.launchProjectile(Snowball.class);
        snowball.setVelocity(projectile.getVelocity());
        snowball.setShooter(bukkitPlayer);
        return false;
    }

    @Override
    public boolean playerHitProjectile(SlimePlayer player, Projectile projectile, Entity target, Block block) {
        if (block == null) {
            if (!(target instanceof LivingEntity)) return false;
            LivingEntity entity = (LivingEntity) target;
            entity.damage(1);
            return false;
        }

        List<Block> blocks = BlockUtil.generateSphere(block, 3, false);
        for (Block targetBlock : blocks) {
            Material material = targetBlock.getType();
            if (material == Material.SNOW_BLOCK) BlockUtil.setBlock(targetBlock, Material.PACKED_ICE, true);
            else if (material == Material.PACKED_ICE) BlockUtil.setBlock(targetBlock, Material.ICE, true);
            else if (material == Material.ICE) BlockUtil.setBlock(targetBlock, Material.AIR, true);
        }

        blocks.clear();
        return false;
    }

    @Override
    public boolean playerDamage(SlimePlayer player, double damage) {
        return damage > 1;
    }

    @Override
    public boolean playerDamage(SlimePlayer player, SlimePlayer attacker, double damage) {
        return true;
    }

    @Override
    public boolean playerInteractWithItem(SlimePlayer playerData, PlayerGameListener.ClickType type, ItemStack itemStack) {
        String name = ItemUtil.getName(itemStack);
        if (name == null) return false;

        if (name.equalsIgnoreCase("Leaping Axe")) {
            if (this.cooldownManager.is(playerData)) return false;
            this.cooldownManager.add(playerData, "Leap", 10);
            this.getKitManager().activate(playerData); // thats easy
        }

        if (name.equalsIgnoreCase("Hot Swap")) {
            if (this.cooldownManager.is(playerData)) return false;
            this.cooldownManager.add(playerData, "Hot Swap", 35);

            SlimePlayer target = RandomUtil.random(this.getAlive(), other -> !playerData.equals(other));
            Location targetLocation = target.toBukkit().getLocation();
            Location playerLocation = playerData.toBukkit().getLocation();

            // same player or random chance it fails
            if (RandomUtil.random()) {
                target.teleport(playerLocation);
                playerData.teleport(targetLocation);
                playerData.sendMessage(Lang.get("Hot Swap", "Swapped with %s!", target.getName()));
            } else playerData.sendMessage(Lang.get("Hot Swap", "Failed to swap with a player."));

            // can't do this sadly
            // this.getKitManager().activate(playerData);
        }

        return false;
    }

    @Override
    public boolean playerInteractAtBlock(SlimePlayer playerData, Block block) {
        return false;
    }

}
