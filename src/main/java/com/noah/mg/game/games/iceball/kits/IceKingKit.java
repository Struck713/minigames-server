package com.noah.mg.game.games.iceball.kits;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.kit.Kit;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class IceKingKit extends Kit {

    private static final ItemStack ITEM = new ItemBuilder(Material.ENDER_EYE).name(ServerConstants.PRIMARY_COLOR + "Inverted Snowball").build();

    public IceKingKit() {
        super("The Inverter", "Oh, you thought blocks could only be destroyed?", Material.ENDER_EYE, 15000);
    }

    @Override
    public void apply(SlimePlayer player) {
        player.getInventory().setItem(1, ITEM);
    }

    @Override
    public void activate(SlimePlayer player) {
//        Player bukkitPlayer = player.toBukkit();
//        Location playerLocation = bukkitPlayer.getLocation();
//        bukkitPlayer.getNearbyEntities(10, 2, 10)
//                .stream()
//                .filter(entity -> entity instanceof Player)
//                .filter(target -> bukkitPlayer.getUniqueId().equals(target.getUniqueId()))
//                .map(entity -> (Player)entity);
//
//        // same player or random chance it fails
//        if (RandomUtil.random()) {
//            target.teleport(playerLocation);
//            playerData.teleport(targetLocation);
//            playerData.sendMessage(Lang.get("Hot Swap", "Swapped with %s!", target.getName()));
//        } else playerData.sendMessage(Lang.get("Hot Swap", "Failed to swap with a player."));
    }

}
