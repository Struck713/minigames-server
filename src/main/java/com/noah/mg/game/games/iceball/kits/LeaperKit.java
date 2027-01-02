package com.noah.mg.game.games.iceball.kits;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.kit.Kit;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.item.ItemId;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.SoundUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class LeaperKit extends Kit {

    private static final ItemStack AXE = new ItemBuilder(Material.IRON_AXE).name(ServerConstants.PRIMARY_COLOR + "Leaping Axe").id(ItemId.ICE_BALL_LEAPING_AXE).build();

    public LeaperKit() {
        super("Leaper", "Float like a butterfly, sting like a bee.", Material.IRON_AXE, 10000);
    }

    @Override
    public void apply(SlimePlayer player) {
        player.getInventory().setItem(1, AXE);
    }

    @Override
    public void activate(SlimePlayer player) {
        Player bukkitPlayer = player.getPlayer();
        Location location = bukkitPlayer.getLocation();
        bukkitPlayer.setVelocity(location.getDirection().multiply(2)); // launch
        SoundUtil.send(player, Sound.ENTITY_ENDER_DRAGON_FLAP, 1.5f, 1);
    }

}
