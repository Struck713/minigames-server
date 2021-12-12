package com.noah.smg.command.commands.test;

import com.noah.smg.Hub;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.games.maze.MazeCell;
import com.noah.smg.game.games.maze.MazeGenerator;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.Rank;
import com.noah.smg.util.Lang;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class TestCommand extends Command {
    private Hub plugin;

    public TestCommand(final Hub plugin) {
        super("test", Rank.ADMIN.getPower(), Lang.get("Test", "/test"));
        this.plugin = plugin;
    }

    @Override
    public CommandReturn execute(final ConnectedPlayer player, final String command, final String[] args) {
        if (command.equalsIgnoreCase("test")) {
            if (args.length == 3) {
                if (args[0].equalsIgnoreCase("maze")) {
                    int width = Integer.parseInt(args[1]);
                    int height = Integer.parseInt(args[2]);

                    Player bukkitPlayer = player.getPlayer();
                    bukkitPlayer.sendMessage(Lang.get("Maze Generator", "Generating a " + width + "x" + height + " maze..."));

                    MazeGenerator mazeGenerator = new MazeGenerator(plugin, width, height);
                    mazeGenerator.after(new BukkitRunnable() {

                        int offsetX = 0;
                        int offsetZ = 0;

                        @Override
                        public void run() {
                            bukkitPlayer.sendMessage(Lang.get("Maze Generator", "Placing blocks..."));
                            Location location = player.getPlayer().getLocation();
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

                                    Block block;
                                    if (cell.has(MazeCell.TOP)) {
                                        block = cellLocation.clone()
                                                .add(1, 0, 0)
                                                .getBlock();
                                        setBlock(block, Material.OAK_PLANKS);
                                    }

                                    if (cell.has(MazeCell.RIGHT)) {
                                        block = cellLocation.clone()
                                                .add(0, 0, 1)
                                                .getBlock();
                                        setBlock(block, Material.OAK_PLANKS);
                                    }

                                    if (cell.has(MazeCell.BOTTOM)) {
                                        block = cellLocation.clone()
                                                .add(-1, 0, 0)
                                                .getBlock();
                                        setBlock(block, Material.OAK_PLANKS);
                                    }

                                    if (cell.has(MazeCell.LEFT)) {
                                        block = cellLocation.clone()
                                                .add(0, 0, -1)
                                                .getBlock();
                                        setBlock(block, Material.OAK_PLANKS);
                                    }

                                    this.offsetZ += 2;
                                }
                                this.offsetX += 2;
                                this.offsetZ = 0;
                            }
                            bukkitPlayer.sendMessage(Lang.get("Maze Generator", "Done!"));
                        }

                    });
                }
            }
            return CommandReturn.EXIT;
        }
        return CommandReturn.EXIT;
    }

    public void setOuterEdge(Location center) {
        Block block = center.clone()
                .add(1, 0, 1)
                .getBlock();
        setBlock(block, Material.OAK_PLANKS);

        block = center.clone()
                .add(-1, 0, 1)
                .getBlock();
        setBlock(block, Material.OAK_PLANKS);

        block = center.clone()
                .add(1, 0, -1)
                .getBlock();
        setBlock(block, Material.OAK_PLANKS);

        block = center.clone()
                .add(-1, 0, -1)
                .getBlock();
        setBlock(block, Material.OAK_PLANKS);
    }

    public void setBlock(Block block, Material material) {
        block.setType(material);
        block.getState().update(true);
    }

}
