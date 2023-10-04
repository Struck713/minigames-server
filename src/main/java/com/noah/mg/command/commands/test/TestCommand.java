package com.noah.mg.command.commands.test;

import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticManager;
import com.noah.mg.game.games.hg.HungerGames;
import com.noah.mg.game.games.hg.HungerGames.ChestType;
import com.noah.mg.game.games.hg.loot.LootItem;
import com.noah.mg.game.games.hg.loot.LootTable;
import com.noah.mg.game.games.zombie.gun.Gun;
import com.noah.mg.game.games.zombie.gun.GunData;
import com.noah.mg.game.games.zombie.gun.GunMultishot;
import com.noah.mg.game.games.zombie.gun.GunSingleShot;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import com.noah.mg.util.player.PlayerUtil;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.player.TitleUtil;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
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

    public static final Gun SINGLE_SHOT = new GunSingleShot(5, 10);
    public static final Gun MULTI_SHOT = new GunMultishot(5, 10);

    private List<GunData> activeGuns;
    private BukkitTask reloadTask;

    private Hub plugin;
    private CosmeticManager cosmeticManager;
    private PlayerManager playerManager;
//    private Snake snake;
//    private BukkitTask snakeUpdater;

    public TestCommand(final Hub plugin, PlayerManager playerManager, CosmeticManager cosmeticManager) {
        super("test", SlimeRank.ADMIN.getPower(), Lang.get("Test", "/test <testable object>"));
        this.plugin = plugin;
        this.cosmeticManager = cosmeticManager;
        this.playerManager = playerManager;
        this.plugin.registerEvents(this);

        this.activeGuns = new ArrayList<>();
        this.reloadTask = new BukkitRunnable() {
            @Override
            public void run() {
                for (GunData gunData : activeGuns) {
                    gunData.tick();
                }
                activeGuns.removeIf(item -> Objects.isNull(item.getOwner()));
            }
        }.runTaskTimer(this.plugin, 5, 5);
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

            if (args[0].equalsIgnoreCase("gun")) {
                Pair<String, ItemStack> item = ItemUtil.addUnique(this.plugin, SINGLE_SHOT.getItem());
                player.getInventory().addItem(item.getValue());
                this.activeGuns.add(GunData.of(item.getKey(), item.getValue(), SINGLE_SHOT, player));

                Pair<String, ItemStack> item2 = ItemUtil.addUnique(this.plugin, MULTI_SHOT.getItem());
                player.getInventory().addItem(item2.getValue());
                this.activeGuns.add(GunData.of(item2.getKey(), item2.getValue(), MULTI_SHOT, player));
            }

            if (args[0].equalsIgnoreCase("event")) {
                for (SlimePlayer target : this.playerManager.getPlayers()) {
                    SoundUtil.send(target, Sound.ENTITY_ENDER_DRAGON_GROWL, 1f, 1f);
                    Cosmetic cosmetic = RandomUtil.random(this.cosmeticManager.ofType(Cosmetic.Type.HAT));
                    TitleUtil.sendTitle(target,
                            ChatColor.RED.toString() + ChatColor.BOLD + "Event",
                            ChatColor.GRAY + "You got the " + ChatColor.WHITE + cosmetic.getName() + ChatColor.GRAY + " hat!");

                    if (this.cosmeticManager.hasCosmetic(target, cosmetic)) {
                        target.sendMessage(Lang.get("Cosmetic", "Tried to give you the %s hat, but you already have it!", cosmetic.getName()));
                    } else {
                        this.cosmeticManager.addCosmetic(target, cosmetic);
                        target.sendMessage(Lang.get("Cosmetic", "You got the %s hat!", cosmetic.getName()));
                    }
                }
            }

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

    @EventHandler
    public void onItemClick(PlayerInteractEvent event) {
        ItemStack itemStack = event.getItem();
        if (itemStack == null) return;

        Player player = event.getPlayer();
        String unique = ItemUtil.readUnique(this.plugin, itemStack);
        if (unique == null) return;

        GunData data = this.activeGuns.stream()
                .filter(pair -> pair.getKey().equalsIgnoreCase(unique))
                .findFirst()
                .orElse(null);

        if (data == null) return;
        data.fire();

    }

}
