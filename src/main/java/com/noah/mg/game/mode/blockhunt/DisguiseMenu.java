package com.noah.mg.game.mode.blockhunt;

import com.noah.mg.ServerConstants;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;

import java.util.List;

public class DisguiseMenu extends Menu {

    public DisguiseMenu(BlockHunt blockHunt, SlimePlayer player) {
        super(player, "Change Block", sizeFor(blockHunt.getDisguiseMaterials().size()));

        List<Material> materials = blockHunt.getDisguiseMaterials().stream().limit(MAX_SIZE).toList();
        for (int slot = 0; slot < materials.size(); slot++) {
            Material material = materials.get(slot);
            this.addButton(slot, new ItemBuilder(material).lore(ServerConstants.PRIMARY_COLOR + "Click" + ChatColor.GRAY + " to become this block.").build(), clickType -> {
                blockHunt.changeDisguise(player, material);
                this.close();
            });
        }
        this.open();
    }

}
