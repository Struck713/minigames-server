package com.noah.mg.command.commands.test;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.cosmetics.pets.PetBalloon;
import com.noah.mg.game.objects.Fireworks;
import com.noah.mg.game.objects.RewardChest;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;
import net.minecraft.network.protocol.game.PacketPlayOutNamedEntitySpawn;
import net.minecraft.network.protocol.game.PacketPlayOutSpawnEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.WorldServer;
import org.apache.commons.io.IOUtils;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_19_R2.CraftWorld;
import org.bukkit.craftbukkit.v1_19_R2.CraftWorldBorder;
import org.bukkit.craftbukkit.v1_19_R2.entity.CraftPlayer;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;
import java.util.UUID;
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
//            if (args[0].equalsIgnoreCase("balloon")) {
//                PetBalloon balloon = (PetBalloon) Pet.TypeBALLOON.newInstance();
//                balloon.setOwner(player);
//                balloon.spawn();
//                player.setPet(balloon);
//            }
//
//            if (args[0].equalsIgnoreCase("clearpet")) {
//                Pet pet = player.getPet();
//                if (pet == null) return CommandReturn.EXIT;
//                pet.destroy();
//                player.setPet(null);
//            }

            if(args[0].equalsIgnoreCase("spawnchest")) {
                RewardChest rewardChest = new RewardChest(player.toBukkit().getLocation(), new ItemStack(Material.DIAMOND_AXE));
                rewardChest.spawn();
                rewardChest.runTaskTimer(this.plugin, 0l, 1l);
                return CommandReturn.EXIT;
            }

            if (args[0].equalsIgnoreCase("spawnplayer")) {

                final ProtocolManager pm = ProtocolLibrary.getProtocolManager();

                UUID uuid = UUID.randomUUID();
                int id = new Random().nextInt(1000);

                PacketContainer playOutNamedSpawn = pm.createPacket(PacketType.Play.Server.NAMED_ENTITY_SPAWN);
                playOutNamedSpawn.getIntegers().write(0, id);
                playOutNamedSpawn.getUUIDs().write(0, uuid);

                Location location = player.toBukkit().getLocation();
                playOutNamedSpawn.getDoubles()
                        .write(0, location.getX())
                        .write(1, location.getY())
                        .write(2, location.getZ());
                playOutNamedSpawn.getFloat().write(0, location.getPitch());
                playOutNamedSpawn.getFloat().write(1, location.getYaw());

                pm.sendServerPacket(player.toBukkit(), playOutNamedSpawn);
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
