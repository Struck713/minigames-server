package com.noah.mg.command.commands.admin;

import com.noah.mg.ServerConstants;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.hub.world.WorldManager;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WorldCommand extends Command {
    private WorldManager worldManager;

    public WorldCommand(final WorldManager worldManager) {
        super("world", Ranks.BUILDER.getPower(), Lang.helpMenu("WorldManager",
                "/world help",
                "/world list",
                "/world create <name>"));
        this.worldManager = worldManager;
    }

    @Override
    public CommandReturn execute(PlayerData player, String[] args) {

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("help")) return CommandReturn.HELP;
        }

        if (args.length == 2) {
            final String name = args[1];
            if (args[0].equalsIgnoreCase("create")) {
                this.worldManager.create(args[1], true);
                player.sendMessage(Lang.get("WorldManager", "Created world with name: %s", name));
                return CommandReturn.EXIT;
            }
        }

        Menu worldMenu = new Menu(player, "Worlds", 27);
        List<File> worldFolders = this.worldManager.getWorldFolders();
        worldMenu.setRender(() -> {
            for (int index = 0; index < worldFolders.size(); index++) {
                File folder = worldFolders.get(index);
                String worldName = folder.getName();
                World world = Bukkit.getWorld(worldName);
                worldMenu.addButton(index, this.worldManager.getWorldItem(worldName, world), clickType-> {
                    if (world == null) {
                        if (clickType == ClickType.LEFT) this.worldManager.load(worldName);
                        else if (clickType == ClickType.SHIFT_RIGHT) this.worldManager.delete(worldName);
                    } else {
                        if (clickType == ClickType.LEFT) this.worldManager.teleport(player.toBukkit(), world);
                        else if (clickType == ClickType.MIDDLE) this.worldManager.export(world);
                        else if (clickType == ClickType.SHIFT_RIGHT) this.worldManager.unload(world);
                    }
                    worldMenu.render();
                });
            }
        });
        worldMenu.render();
        worldMenu.open();

        return CommandReturn.EXIT;
    }
}
