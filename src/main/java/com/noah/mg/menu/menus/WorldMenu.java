package com.noah.mg.menu.menus;

import com.noah.mg.ServerConstants;
import com.noah.mg.hub.world.WorldManager;
import com.noah.mg.menu.Menu;
import com.noah.mg.menu.Page;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.io.File;

public class WorldMenu extends Menu {

    private static final int PAGE_SIZE = 27;

    private static final ItemStack PREVIOUS = new ItemBuilder(Material.ARROW)
            .name(ServerConstants.PRIMARY_COLOR + "Last page")
            .build();

    private static final ItemStack NEXT = new ItemBuilder(Material.ARROW)
            .name(ServerConstants.PRIMARY_COLOR + "Next page")
            .build();

    private final WorldManager worldManager;
    private final SlimePlayer viewer;
    private int page;

    public WorldMenu(WorldManager worldManager, SlimePlayer viewer) {
        super(viewer, "Worlds", 36);
        this.worldManager = worldManager;
        this.viewer = viewer;

        this.setRender(this::renderPage);
        this.render();
        this.open();
    }

    private void renderPage() {
        this.reset();

        Page<File> current = Page.of(this.worldManager.getWorldFolders(), this.page, PAGE_SIZE);
        this.page = current.number();

        if (current.hasPrevious()) this.addButton(30, PREVIOUS, clickType -> { this.page--; this.render(); });
        if (current.hasNext()) this.addButton(32, NEXT, clickType -> { this.page++; this.render(); });

        for (int slot = 0; slot < current.entries().size(); slot++) {
            String worldName = current.entries().get(slot).getName();
            World world = Bukkit.getWorld(worldName);
            this.addButton(slot, this.worldManager.getWorldItem(worldName, world),
                    clickType -> this.click(clickType, worldName, world));
        }
    }

    private void click(ClickType clickType, String worldName, World world) {
        if (world == null) {
            if (clickType == ClickType.SHIFT_RIGHT) {
                new ConfirmDeletion(this.worldManager, this.viewer, worldName);
                return;
            }
            if (clickType == ClickType.LEFT) this.worldManager.load(worldName);
        } else {
            if (clickType == ClickType.LEFT) this.worldManager.teleport(this.viewer.toBukkit(), world);
            else if (clickType == ClickType.SHIFT_RIGHT) this.worldManager.unload(world);
        }
        this.render();
    }

    private static class ConfirmDeletion extends Menu {

        private ConfirmDeletion(WorldManager worldManager, SlimePlayer viewer, String worldName) {
            super(viewer, "Delete world?", 9);

            this.addButton(3, new ItemBuilder(Material.TNT)
                    .name(ChatColor.RED + "Delete " + worldName)
                    .lore(ChatColor.GRAY + "This cannot be undone.")
                    .build(),
                    clickType -> {
                        // someone else may have loaded it while this menu was open
                        if (Bukkit.getWorld(worldName) != null) {
                            viewer.sendMessage(Lang.wrong("WorldManager", "Unload %s before deleting it.", worldName));
                        } else {
                            worldManager.delete(worldName);
                        }
                        new WorldMenu(worldManager, viewer);
                    });

            this.addButton(5, new ItemBuilder(Material.OAK_DOOR)
                    .name(ChatColor.GREEN + "Keep it")
                    .build(),
                    clickType -> new WorldMenu(worldManager, viewer));

            this.open();
        }

    }

}
