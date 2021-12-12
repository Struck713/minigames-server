package com.noah.smg.game.games.maze;

import com.noah.smg.Hub;
import com.noah.smg.game.Game;
import com.noah.smg.player.manager.PlayerManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.scheduler.BukkitRunnable;

public class MazeRunner extends Game {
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

    public static void displayMaze(Location location1, Hub plugin) {
//        final MazeGenerator generator = new MazeGenerator(plugin, 10, 10);
//        generator.after(new BukkitRunnable() {
//            public void run() {
//                int yOffset = 0;
//                int xOffset = 0;
//                for (int y = 0; y < generator.getHeight(); ++y) {
//                    for (int x = 0; x < generator.getWidth(); ++x) {
//                        MazeCell cell = generator.getCell(x, y);
//                        Location location2 = location1.clone().add((double) (x + xOffset * 2), 0.0, (double) (y + yOffset * 2));
//                        if (cell.getLeftWall() == 1) {
//                            Location left = location2.clone().subtract(1.0, 0.0, 0.0);
//                            MazeRunner.changeBlock(left, Material.OAK_PLANKS);
//                        }
//                        if (cell.getRightWall() == 1) {
//                            Location right = location2.clone().add(1.0, 0.0, 0.0);
//                            MazeRunner.changeBlock(right, Material.OAK_PLANKS);
//                        }
//                        if (cell.getBottomWall() == 1) {
//                            Location down = location2.clone().subtract(0.0, 0.0, 1.0);
//                            MazeRunner.changeBlock(down, Material.OAK_PLANKS);
//                        }
//                        if (cell.getTopWall() == 1) {
//                            Location up = location2.clone().add(0.0, 0.0, 1.0);
//                            MazeRunner.changeBlock(up, Material.OAK_PLANKS);
//                        }
//                        Location corner = location2.clone().subtract(1.0, 0.0, 1.0);
//                        MazeRunner.changeBlock(corner, Material.OAK_PLANKS);
//                        corner = location2.clone().add(1.0, 0.0, 1.0);
//                        MazeRunner.changeBlock(corner, Material.OAK_PLANKS);
//                        corner = location2.clone().subtract(1.0, 0.0, -1.0);
//                        MazeRunner.changeBlock(corner, Material.OAK_PLANKS);
//                        corner = location2.clone().add(1.0, 0.0, -1.0);
//                        MazeRunner.changeBlock(corner, Material.OAK_PLANKS);
//                        ++xOffset;
//                    }
//                    ++yOffset;
//                    xOffset = 0;
//                }
//            }
//        });
    }

    public static void changeBlock(Location location, Material newType) {
        for (int i = 0; i < 3; ++i) {
            final Block block = location.clone().add(0.0, i, 0.0).getBlock();
            block.setType(newType, true);
        }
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
