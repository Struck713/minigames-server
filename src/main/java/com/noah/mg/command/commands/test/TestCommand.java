package com.noah.mg.command.commands.test;

import com.comphenix.protocol.wrappers.*;
import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.game.objects.Fireworks;
import com.noah.mg.game.objects.RewardChest;
import com.noah.mg.game.objects.Snake;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.CorpseUtil;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.player.TitleUtil;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Content;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class TestCommand extends Command implements Listener {

    private Hub plugin;
//    private Snake snake;
//    private BukkitTask snakeUpdater;

    public TestCommand(final Hub plugin) {
        super("test", Ranks.DEVELOPER.getPower(), Lang.get("Test", "/test <testable object>"));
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

            if (args[0].equalsIgnoreCase("hover")) {
                BaseComponent component = new TextComponent("test");
                component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text("some content")));
                component.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://slimecraft.net"));
                player.toBukkit().spigot().sendMessage(component);
            }

//            if (args[0].equalsIgnoreCase("clearsnake")) {
//                if (this.snake != null) this.snake.remove();
//                this.snake = null;
//                this.snakeUpdater.cancel();
//            }
//
//            if (args[0].equalsIgnoreCase("addsnake")) {
//                if (this.snake == null) {
//                    this.snake = new Snake(player);
//                    this.snakeUpdater = new BukkitRunnable() {
//                        @Override
//                        public void run() {
//                            snake.update();
//                        }
//                    }.runTaskTimer(this.plugin, 0l, 10l);
//                }
//                this.snake.add();
//            }

        }

        if (args.length == 4) {
            if (args[0].equalsIgnoreCase("sound")) {
                List<Sound> sounds = SoundUtil.find(args[1]);
                if (sounds.isEmpty()) {
                    player.sendMessage(Lang.wrong("Sound", "Unknown sound: %s", args[1]));
                    return CommandReturn.EXIT;
                }

                if (sounds.size() > 1) {
                    player.sendMessage(Lang.wrong("Sound", "Multiple sounds have that name: %s", StringUtils.join(sounds.stream().map(Sound::name).collect(Collectors.toList()), ", ")));
                    return CommandReturn.EXIT;
                }

                Sound sound = sounds.get(0);
                float pitch = Float.parseFloat(args[2]);
                float volume = Float.parseFloat(args[3]);
                SoundUtil.send(player, sound, pitch, volume);
                player.sendMessage(Lang.get("Sound", "Playing the sound: %s (%s)", sound.name(), sound.getKey().toString()));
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
