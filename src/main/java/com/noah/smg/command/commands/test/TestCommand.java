package com.noah.smg.command.commands.test;

import com.noah.smg.Hub;
import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.game.GameLobby;
import com.noah.smg.game.objects.Fireworks;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.item.ItemUtil;
import com.noah.smg.util.particle.ParticleEffect;
import com.noah.smg.util.player.SoundUtil;
import org.apache.commons.io.IOUtils;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.function.Predicate;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class TestCommand extends Command implements Listener {

    private Hub plugin;

    public TestCommand(final Hub plugin) {
        super("test", RankData.ADMIN.getPower(), Lang.get("Test", "/test"));
        this.plugin = plugin;
        this.plugin.registerEvents(this);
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
            if (args[0].equalsIgnoreCase("quake")) {
                player.toBukkit().getInventory().addItem(new ItemBuilder(Material.WOODEN_HOE).name("Quake").build());
            }
            if (args[0].equalsIgnoreCase("fireworks")) {
                new Fireworks().runTaskTimer(this.plugin, 0l, 20l);
            }
        }

        return CommandReturn.EXIT;
    }

    private void compressZipfile(String sourceDir, String outputFile) throws IOException {
        ZipOutputStream zipFile = new ZipOutputStream(new FileOutputStream(outputFile));
        Path srcPath = Paths.get(sourceDir);
        compressDirectoryToZipfile(srcPath.getParent().toString(), srcPath.getFileName().toString(), zipFile);
        IOUtils.closeQuietly(zipFile);
    }

    private void compressDirectoryToZipfile(String rootDir, String sourceDir, ZipOutputStream out) throws IOException {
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

    @EventHandler
    public void onItemClick(PlayerInteractEvent event) {
        ItemStack itemStack = event.getItem();
        if (itemStack == null) return;

        Player player = event.getPlayer();
        String name = ItemUtil.getName(itemStack);
        if (name.equalsIgnoreCase("Quake")) {
        }
    }

}
