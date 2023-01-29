package com.noah.smg.command.commands.test;

import com.noah.smg.Hub;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.games.maze.MazeCell;
import com.noah.smg.game.games.maze.MazeGenerator;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import org.apache.commons.io.IOUtils;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wither;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class TestCommand extends Command {
    private Hub plugin;

    public TestCommand(final Hub plugin) {
        super("test", RankData.ADMIN.getPower(), Lang.get("Test", "/test"));
        this.plugin = plugin;
    }

    @Override
    public CommandReturn execute(final PlayerData player, final String[] args) {

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("map_backup")) {
                try {
                    compressZipfile(ServerConstants.MAP_DIRECTORY.toString(), "map_backup.zip");
                    player.sendMessage(Lang.important("Map Backup", "Successfully backed up maps to " + ChatColor.WHITE + "map_backup.zip" + ChatColor.GRAY + "."));
                } catch (IOException e) {
                    player.sendMessage(Lang.important("Map Backup", "Failed to backup maps."));
                    e.printStackTrace();
                }
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("baby_wither")) {
                Player bukkitPlayer = player.toBukkit();
                Wither wither = bukkitPlayer.getWorld().spawn(bukkitPlayer.getLocation(), Wither.class);
                wither.setAI(false);
                wither.setSilent(true);
                wither.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(1600);
            }
        }

        if (args.length == 3) {
            if (args[0].equalsIgnoreCase("maze")) {
                int width = Integer.parseInt(args[1]);
                int height = Integer.parseInt(args[2]);

                Player bukkitPlayer = player.toBukkit();
                bukkitPlayer.sendMessage(Lang.get("Maze Generator", "Generating a " + width + "x" + height + " maze..."));

                MazeGenerator mazeGenerator = new MazeGenerator(plugin, width, height);
                mazeGenerator.after(new BukkitRunnable() {

                    int offsetX = 0;
                    int offsetZ = 0;

                    @Override
                    public void run() {
                        bukkitPlayer.sendMessage(Lang.get("Maze Generator", "Placing blocks..."));
                        Location location = player.toBukkit().getLocation();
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

    private void compressZipfile(String sourceDir, String outputFile) throws IOException, FileNotFoundException {
        ZipOutputStream zipFile = new ZipOutputStream(new FileOutputStream(outputFile));
        Path srcPath = Paths.get(sourceDir);
        compressDirectoryToZipfile(srcPath.getParent().toString(), srcPath.getFileName().toString(), zipFile);
        IOUtils.closeQuietly(zipFile);
    }

    private void compressDirectoryToZipfile(String rootDir, String sourceDir, ZipOutputStream out) throws IOException, FileNotFoundException {
        String dir = Paths.get(rootDir, sourceDir).toString();
        for (File file : new File(dir).listFiles()) {
            if (file.isDirectory()) {
                compressDirectoryToZipfile(rootDir, Paths.get(sourceDir,file.getName()).toString(), out);
            } else {
                ZipEntry entry = new ZipEntry(Paths.get(sourceDir,file.getName()).toString());
                out.putNextEntry(entry);

                FileInputStream in = new FileInputStream(Paths.get(rootDir, sourceDir, file.getName()).toString());
                IOUtils.copy(in, out);
                IOUtils.closeQuietly(in);
            }
        }
    }

}
