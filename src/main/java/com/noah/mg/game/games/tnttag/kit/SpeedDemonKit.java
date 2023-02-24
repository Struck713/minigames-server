package com.noah.mg.game.games.tnttag.kit;

import com.noah.mg.game.kit.Kit;
import com.noah.mg.player.data.PlayerData;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class SpeedDemonKit extends Kit {

    public SpeedDemonKit() {
        super("Speed Demon", "It's like the Flash but not!", Material.CARROT_ON_A_STICK, 10000);
    }

    @Override
    public void activate(PlayerData player) {
        Player bukkitPlayer = player.toBukkit();
        bukkitPlayer.addPotionEffect(PotionEffectType.SPEED.createEffect(7 * 20, 2));
    }

}
