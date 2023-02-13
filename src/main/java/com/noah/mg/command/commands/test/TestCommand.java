package com.noah.mg.command.commands.test;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.game.objects.Fireworks;
import com.noah.mg.game.objects.RewardChest;
import com.noah.mg.hub.entity.pets.Pet;
import com.noah.mg.hub.entity.pets.PetBalloon;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import org.apache.commons.io.IOUtils;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class TestCommand extends Command implements Listener {

    private Hub plugin;

    public TestCommand(final Hub plugin) {
        super("test", Ranks.ADMIN.getPower(), Lang.get("Test", "/test <testable object>"));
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
            if (args[0].equalsIgnoreCase("fireworks")) {
                new Fireworks().runTaskTimer(this.plugin, 0l, 20l);
            }
            if (args[0].equalsIgnoreCase("balloon")) {
                PetBalloon balloon = (PetBalloon) Pet.Type.BALLOON.newInstance();
                balloon.setOwner(player);
                balloon.spawn();
                player.setPet(balloon);
            }

            if (args[0].equalsIgnoreCase("clearpet")) {
                Pet pet = player.getPet();
                if (pet == null) return CommandReturn.EXIT;
                pet.destroy();
                player.setPet(null);
            }

            if(args[0].equalsIgnoreCase("spawnchest")) {
                RewardChest rewardChest = new RewardChest(player.toBukkit().getLocation(), new ItemStack(Material.DIAMOND_AXE));
                rewardChest.spawn();
                rewardChest.runTaskTimer(this.plugin, 0l, 1l);
                return CommandReturn.EXIT;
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

//    @EventHandler
//    public void onItemClick(PlayerInteractEvent event) {
//        ItemStack itemStack = event.getItem();
//        if (itemStack == null) return;
//
//        Player player = event.getPlayer();
//        Location location = player.getLocation();
//        World world = location.getWorld();
//        PlayerInventory inventory = player.getInventory();
//        String name = ItemUtil.getName(itemStack);
//        if (name == null) return;
//    }

}
