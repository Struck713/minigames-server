package com.noah.mg.game.games.tnttag.kit;

import com.noah.mg.game.kit.Kit;
import com.noah.mg.player.data.PlayerData;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

public class JumperKit extends Kit {

    public JumperKit() {
        super("Jumper", "Leap to new heights!", Material.RABBIT_FOOT, 15000);
    }

    @Override
    public void activate(PlayerData player) {
        Player bukkitPlayer = player.toBukkit();
        bukkitPlayer.addPotionEffect(PotionEffectType.JUMP.createEffect(5 * 20, 3));
    }

}
