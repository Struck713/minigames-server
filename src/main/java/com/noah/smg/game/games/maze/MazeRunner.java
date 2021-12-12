package com.noah.smg.game.games.maze;

import com.noah.smg.Hub;
import com.noah.smg.game.Game;
import com.noah.smg.player.manager.PlayerManager;
import com.noah.smg.util.Lang;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.scheduler.BukkitRunnable;

public class MazeRunner extends Game {

    private static final Material MAZE_MATERIAL = Material.OAK_PLANKS;

    private PlayerManager playerManager;

    public MazeRunner(final PlayerManager playerManager) {
        this.playerManager = playerManager;
        this.setName("Maze Runner");
        this.setShortName("MZR");
        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(360);
    }

    public void generateMaze(Location location, Hub plugin) {
        MazeGenerator mazeGenerator = new MazeGenerator(plugin, 30, 30);
        mazeGenerator.after(new BukkitRunnable() {

            int offsetX = 0;
            int offsetZ = 0;

            @Override
            public void run() {
                World world = location.getWorld();
                for (int x = 0; x < mazeGenerator.getWidth(); x++) {
                    for (int z = 0; z < mazeGenerator.getHeight(); z++) {
                        MazeCell cell = mazeGenerator.getCell(x, z);
                        Location cellLocation = new Location(
                                world,
                                x + this.offsetX,
                                location.getY(),
                                z + this.offsetZ);
                        setOuterEdge(cellLocation);

//                                    ArmorStand stand = cellLocation.getWorld().spawn(cellLocation.clone().add(0, 1, 0), ArmorStand.class);
//                                    stand.setGravity(false);
//                                    stand.setVisible(false);
//                                    stand.setCustomNameVisible(true);
//                                    stand.setCustomName("x: " + x + ", y: " + z);

                        Location current;
                        if (cell.has(MazeCell.TOP)) {
                            current = cellLocation.clone().add(1, 0, 0);
                            build(current, MAZE_MATERIAL);
                        }

                        if (cell.has(MazeCell.RIGHT)) {
                            current = cellLocation.clone().add(0, 0, 1);
                            build(current, MAZE_MATERIAL);
                        }

                        if (cell.has(MazeCell.BOTTOM)) {
                            current = cellLocation.clone().add(-1, 0, 0);
                            build(current, MAZE_MATERIAL);
                        }

                        if (cell.has(MazeCell.LEFT)) {
                            current = cellLocation.clone().add(0, 0, -1);
                            build(current, MAZE_MATERIAL);
                        }

                        this.offsetZ += 2;
                    }
                    this.offsetX += 2;
                    this.offsetZ = 0;
                }
            }

        });

    }

    public void build(Location location, Material newType) {
        for (int i = 0; i < 3; ++i) {
            Block block = location.add(0.0, i, 0.0).getBlock();
            block.setType(newType, true);
        }
    }

    public void setOuterEdge(Location center) {
        Location current = center.clone().add(1, 0, 1);
        build(current, MAZE_MATERIAL);

        current = center.clone().add(-1, 0, 1);
        build(current, MAZE_MATERIAL);

        current = center.clone().add(1, 0, -1);
        build(current, MAZE_MATERIAL);

        current = center.clone().add(-1, 0, -1);
        build(current, MAZE_MATERIAL);
    }

    @Override
    public void load() {
    }

    @Override
    public void start() {
    }

    @Override
    public void update() {
    }

    @Override
    public void stop() {
    }
}
