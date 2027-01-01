package com.noah.mg.game.games.blockhunt;

import com.noah.mg.ServerConstants;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;

import java.util.List;

public class DisguiseMenu extends Menu {

    private static final int COLUMNS = 9;
    private static final int MAX_BUTTONS = 54;

    public DisguiseMenu(BlockHunt blockHunt, SlimePlayer player) {
        super(player, "Change Block", sizeFor(blockHunt.getDisguiseMaterials().size()));

        List<Material> materials = blockHunt.getDisguiseMaterials().stream().limit(MAX_BUTTONS).toList();
        for (int slot = 0; slot < materials.size(); slot++) {
            Material material = materials.get(slot);
            this.addButton(slot, new ItemBuilder(material).lore(ServerConstants.PRIMARY_COLOR + "Click" + ChatColor.GRAY + " to become this block.").build(), clickType -> {
                blockHunt.changeDisguise(player, material);
                this.close();
            });
        }
        this.open();
    }

    private static int sizeFor(int buttonCount) {
        int rows = (int) Math.ceil(Math.min(buttonCount, MAX_BUTTONS) / (double) COLUMNS);
        return rows * COLUMNS;
    }

}
