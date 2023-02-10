package com.noah.smg.game.games.iceball;

import com.noah.smg.game.Game;
import com.noah.smg.game.GameListener;
import com.noah.smg.game.games.iceball.kits.DefaultKit;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.player.SoundUtil;
import com.noah.smg.util.world.BlockUtil;
import com.noah.smg.util.world.Cuboid;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.List;

public class IceBall extends Game {

    public IceBall() {
        this.setName("Ice Ball");
        this.setShortName("IB");
        this.setInformation(
                ChatColor.WHITE + "Shoot the ground to slowly break it and spleef other players!"
        );

        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(240);
        this.setCanDropItems(false);
        this.setGameScoreboard(new IceBallScoreboard(this));

        this.setKitManager(new KitManager(
                this,
                new DefaultKit()
        ));
    }

    @Override
    public void load() {

    }

    @Override
    public void preUpdate() {
        for (PlayerData data : this.getPlayers()) data.getScoreboardWrapper().reset();
    }

    @Override
    public void start() {
        Map map = this.getSelectedMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = map.getData().getPoints();
        MapPoint a = filePoints.get(0);
        MapPoint b = filePoints.get(1);

        Cuboid region = new Cuboid(a.toLocation(world), b.toLocation(world));
        for (PlayerData player : this.getAlive()) {
            Location location = region.getRandom();
            player.toBukkit().teleport(location);
        }

        this.getKitManager().applyAll();
    }

    private int kitUpdate;

    @Override
    public void update() {

        if (this.getAlive().size() <= 1) {
            setState(State.ENDED);
            return;
        }

        this.kitUpdate++;
        if (this.kitUpdate >= 5) {
            this.kitUpdate = 0;
            getKitManager().updateAll();
        }
    }

    @Override
    public void stop() {
        this.kitUpdate = 0;
    }

    @Override
    public boolean playerLaunchProjectile(PlayerData player, Projectile projectile) {
        if (!(projectile instanceof Arrow)) return false;
        projectile.remove();

        Player bukkitPlayer = player.toBukkit();
        Snowball snowball = bukkitPlayer.launchProjectile(Snowball.class);
        snowball.setVelocity(projectile.getVelocity());
        snowball.setShooter(bukkitPlayer);
        return false;
    }

    @Override
    public boolean playerHitProjectile(PlayerData player, Projectile projectile, Entity target, Block block) {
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
    public boolean playerDamage(PlayerData player) {
        return false;
    }

    @Override
    public boolean playerInteractWithItem(PlayerData playerData, GameListener.ClickType type, ItemStack itemStack) {
        return false;
    }

    @Override
    public boolean playerDamage(PlayerData player, PlayerData attacker) {
        return false;
    }
}
