package com.noah.mg.game.menu;

import com.noah.mg.menu.Menu;
import com.noah.mg.player.SlimePlayer;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

/** A menu that renders again every second for as long as it is open. */
abstract class RefreshingMenu extends Menu {

    private BukkitTask refreshTask;

    RefreshingMenu(SlimePlayer viewer, String title, int size) {
        super(viewer, title, size);
    }

    protected void openAndRefresh(Plugin plugin, Runnable render) {
        this.setRender(render);
        this.render();
        this.refreshTask = new BukkitRunnable() {
            @Override
            public void run() {
                RefreshingMenu.this.render();
            }
        }.runTaskTimer(plugin, 20L, 20L);
        this.open();
    }

    @Override
    public void destroy() {
        this.refreshTask.cancel();
        super.destroy();
    }

}
