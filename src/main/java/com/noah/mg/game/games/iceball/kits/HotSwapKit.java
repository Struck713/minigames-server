package com.noah.mg.game.games.iceball.kits;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.kit.Kit;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.SoundUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class HotSwapKit extends Kit {

    private static final ItemStack AXE = new ItemBuilder(Material.BLAZE_ROD).name(ServerConstants.PRIMARY_COLOR + "Hot Swap").build();

    public HotSwapKit() {
        super("Hot Swap", "Swap locations with a random player!", Material.BLAZE_ROD, 15000);
    }

    @Override
    public void apply(SlimePlayer player) {
        player.getInventory().setItem(1, AXE);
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
