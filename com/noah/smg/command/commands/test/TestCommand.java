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
                    MazeGenerator mazeGenerator = new MazeGenerator(plugin, width, height);
                    mazeGenerator.after(new BukkitRunnable() {
                        @Override
                        public void run() {
                            Location location = player.getPlayer().getLocation();
                            World world = location.getWorld();
                            for (MazeCell mazeCell : mazeGenerator.getStack()) {
                                int x = location.getBlockX() + mazeCell.getX();
                                int z = location.getBlockZ() + mazeCell.getY();
                                for (int y = 0; y<3; y++) {
                                    Location cellLocation =
                                            new Location(world, x, location.getBlockY() + y, z);
                                    Block block = cellLocation.getBlock();
                                    block.setType(Material.OAK_PLANKS);
                                    block.getState().update(true);
                                }
                            }
                        }
                    });
                }
            }
            return CommandReturn.EXIT;
        }
        return CommandReturn.EXIT;
    }
}
