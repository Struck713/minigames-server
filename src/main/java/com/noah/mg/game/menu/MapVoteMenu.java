package com.noah.mg.game.menu;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.GameLobby;
import com.noah.mg.game.map.MapInformation;
import com.noah.mg.menu.Menu;
import com.noah.mg.menu.Page;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;


public class MapVoteMenu extends Menu {

    private static final int MAPS_PER_PAGE = 27;
    private static final int PREVIOUS_PAGE_SLOT = 30;
    private static final int NEXT_PAGE_SLOT = 32;

    private final GameLobby lobby;
    private final SlimePlayer viewer;
    private int page;

    public MapVoteMenu(GameLobby lobby, SlimePlayer viewer) {
        super(viewer, "Vote", sizeForMaps(lobby.getMapStore().getMaps().size()));
        this.lobby = lobby;
        this.viewer = viewer;

        this.setRender(this::drawPage);
        this.render();
        this.open();
    }

    public boolean isViewedBy(SlimePlayer player) { return this.viewer.equals(player); }

    /** More than one page of maps needs an extra row, for the page buttons. */
    static int sizeForMaps(int mapCount) {
        return mapCount > MAPS_PER_PAGE ? sizeFor(MAPS_PER_PAGE + 1) : sizeFor(mapCount);
    }

    private void drawPage() {
        this.reset();

        Page<MapInformation> current = Page.of(this.lobby.getMapStore().getMaps(), this.page, MAPS_PER_PAGE);
        for (int slot = 0; slot < current.entries().size(); slot++) {
            MapInformation map = current.entries().get(slot);
            this.addButton(slot, this.itemFor(map), clickType -> this.vote(map));
        }

        this.addPageButtons(current, PREVIOUS_PAGE_SLOT, NEXT_PAGE_SLOT, this::turnTo);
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

    @Override
    public void destroy() {
        super.destroy();
        this.lobby.forgetMapVoteMenu(this);
    }

}
