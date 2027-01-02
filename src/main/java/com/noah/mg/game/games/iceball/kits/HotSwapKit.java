package com.noah.mg.game.games.iceball.kits;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.game.kit.Kit;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.item.ItemId;
import com.noah.mg.util.item.ItemBuilder;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class HotSwapKit extends Kit {

    private static final ItemStack AXE = new ItemBuilder(Material.BLAZE_ROD).name(ServerConstants.PRIMARY_COLOR + "Hot Swap").id(ItemId.ICE_BALL_HOT_SWAP).build();

    private final Game game;

    public HotSwapKit(Game game) {
        super("Hot Swap", "Swap locations with a random player!", Material.BLAZE_ROD, 15000);
        this.game = game;
    }

    @Override
    public void apply(SlimePlayer player) {
        player.getInventory().setItem(1, AXE);
    }

    @Override
    public void activate(SlimePlayer player) {
        SlimePlayer target = RandomUtil.random(this.game.getAlive(), other -> !player.equals(other));
        Location targetLocation = target.toBukkit().getLocation();
        Location playerLocation = player.toBukkit().getLocation();

        // same player or random chance it fails
        if (RandomUtil.random()) {
            target.teleport(playerLocation);
            player.teleport(targetLocation);
            player.sendMessage(Lang.get("Hot Swap", "Swapped with %s!", target.getName()));
        } else player.sendMessage(Lang.get("Hot Swap", "Failed to swap with a player."));
    }

}
