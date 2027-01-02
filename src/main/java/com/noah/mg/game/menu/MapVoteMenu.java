package com.noah.mg.game.menu;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.GameLobby;
import com.noah.mg.game.map.MapInformation;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class MapVoteMenu extends Menu {

    private static final int PREVIOUS_PAGE_SLOT = 30;
    private static final int NEXT_PAGE_SLOT = 32;

    private final GameLobby lobby;
    private final SlimePlayer viewer;
    private final PageLayout layout;
    private int page;

    public MapVoteMenu(GameLobby lobby, SlimePlayer viewer) {
        this(lobby, viewer, new PageLayout(lobby.getMapStore().getMaps().size()));
    }

    private MapVoteMenu(GameLobby lobby, SlimePlayer viewer, PageLayout layout) {
        super(viewer, "Vote", layout.inventorySize());
        this.lobby = lobby;
        this.viewer = viewer;
        this.layout = layout;

        this.setRender(this::drawPage);
        this.render();
        this.open();
    }

    public boolean isViewedBy(SlimePlayer player) { return this.viewer.equals(player); }

    private void drawPage() {
        this.reset();

        List<MapInformation> maps = this.layout.itemsOn(this.lobby.getMapStore().getMaps(), this.page);
        for (int slot = 0; slot < maps.size(); slot++) {
            MapInformation map = maps.get(slot);
            this.addButton(slot, this.itemFor(map), clickType -> this.vote(map));
        }

        if (this.page > 0) this.addButton(PREVIOUS_PAGE_SLOT, pageButton("Last page"), clickType -> this.turnTo(this.page - 1));
        if (this.page < this.layout.pageCount() - 1) this.addButton(NEXT_PAGE_SLOT, pageButton("Next page"), clickType -> this.turnTo(this.page + 1));
    }

    private void turnTo(int page) {
        this.page = page;
        this.render();
    }

    private void vote(MapInformation map) {
        this.close();

        if (!this.lobby.vote(this.viewer, map)) {
            this.viewer.sendMessage(Lang.get("Map", ChatColor.RED + "You have already voted for that map!"));
            return;
        }
        this.viewer.sendMessage(Lang.get("Map", "Voted for the map, %s by %s.", map.getName(), map.listAuthors()));
    }

    private ItemStack itemFor(MapInformation map) {
        return new ItemBuilder(Material.PAPER)
                .name(ServerConstants.PRIMARY_COLOR + map.getName() + ChatColor.GRAY + " (" + Lang.number(this.lobby.getVotes(map), "vote") + ")")
                .lore(ChatColor.GRAY + Lang.separate(map.getDescription(), 30, "\n" + ChatColor.GRAY) + "\n" +
                        "\n" +
                        ChatColor.GRAY + "by " + ChatColor.WHITE + map.listAuthors())
                .build();
    }

    private static ItemStack pageButton(String name) {
        return new ItemBuilder(Material.ARROW).name(ServerConstants.PRIMARY_COLOR + name).build();
    }

    @Override
    public void destroy() {
        super.destroy();
        this.lobby.forgetMapVoteMenu(this);
    }

}
