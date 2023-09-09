package com.noah.mg.command.commands.test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.cosmetics.CosmeticManager;
import com.noah.mg.game.games.hg.HungerGames;
import com.noah.mg.game.games.hg.HungerGames.ChestType;
import com.noah.mg.game.games.hg.loot.LootItem;
import com.noah.mg.game.games.hg.loot.LootTable;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.SoundUtil;

import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;

public class TestCommand extends Command implements Listener {

    private Hub plugin;
    private CosmeticManager cosmeticManager;
//    private Snake snake;
//    private BukkitTask snakeUpdater;

    public TestCommand(final Hub plugin, CosmeticManager cosmeticManager) {
        super("test", SlimeRank.ADMIN.getPower(), Lang.get("Test", "/test <testable object>"));
        this.plugin = plugin;
        this.cosmeticManager = cosmeticManager;
        this.plugin.registerEvents(this);
    }

    @Override
    public CommandReturn execute(SlimePlayer player, String[] args) {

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

            if (args[0].equalsIgnoreCase("loottables")) {
                player.sendMessage("Showing loot table information:");
                for (ChestType type : HungerGames.ChestType.values()) {
                    player.sendMessage("--------------------");
                    player.sendMessage(ChatColor.BOLD + type.getKey() + ":");
                    LootTable table = type.getTable();
                    for (LootItem item : table.getItems()) {
                        ItemStack itemStack = item.getItem();
                        double chance = (((double)item.getChance() / table.getTotalChance()) * 100D);
                        player.sendMessage(" - " + itemStack.getAmount() + "x " + Lang.NUMBER_FORMAT.format(itemStack.getType().name()) + ": " + chance + "%");
                    }
                }
            }

            // if (args[0].equalsIgnoreCase("random")) {
            //     Cosmetic cosmetic = RandomUtil.random(this.cosmeticManager.ofType(Cosmetic.Type.HAT));
            //     if (this.cosmeticManager.hasCosmetic(player, cosmetic)) {
            //         player.sendMessage(Lang.get("Cosmetic", "Tried to give you the %s hat, but you already have it!", cosmetic.getName()));
            //     } else {
            //         this.cosmeticManager.addCosmetic(player, cosmetic);
            //         player.sendMessage(Lang.get("Cosmetic", "Gave you the %s hat!", cosmetic.getName()));
            //     }
            // }

            if (args[0].equalsIgnoreCase("item")) {
                player.getInventory().addItem(new ItemBuilder(Material.IRON_SWORD)
                        .name("Custom Item")
                        .modify(meta -> meta.setCustomModelData(15))
                        .build());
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
