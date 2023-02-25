package com.noah.mg.game.games.ma.games;

import com.noah.mg.game.games.ma.MicroGame;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.RandomUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;
import java.util.stream.Collectors;

public class ClayRun extends MicroGame {

    public class ClayUpdateTask extends BukkitRunnable {

        @Override
        public void run() {
            getGame().getAlive().forEach(player -> {
                Player bukkitPlayer = player.toBukkit();
                Block block = bukkitPlayer.getLocation()
                        .subtract(0, 1, 0)
                        .getBlock();

                Material blockType = block.getType();
                if (blockType == Material.AIR) return;

                Material type = switch (blockType) {
                    case RED_CONCRETE -> Material.AIR;
                    case YELLOW_CONCRETE -> Material.RED_CONCRETE;
                    case LIME_CONCRETE -> Material.YELLOW_CONCRETE;
                    default -> Material.LIME_CONCRETE;
                };

                block.setType(type);
                block.getState().update(true);
            });
        }

    }

    private BukkitTask task;

    @Override
    public void init() {
        com.noah.mg.game.map.Map map = this.getGame().getMap();
        World world = map.getWorld();
        List<Location> spawns = map.getPoints("tower").stream()
                .map(point -> point.toLocation(world))
                .collect(Collectors.toList());

        for (SlimePlayer player : this.getGame().getPlayers()) player.teleport(RandomUtil.random(spawns));
    }

    @Override
    public void start() {
        this.task = new ClayUpdateTask().runTaskTimer(this.getGame().getPlugin(), 0L, 4L);
    }

    @Override
    public void update() {

    }

    @Override
    public void end() {
        this.task.cancel();
    }

    @Override
    public int getClock() {
        return 240;
    }

}
