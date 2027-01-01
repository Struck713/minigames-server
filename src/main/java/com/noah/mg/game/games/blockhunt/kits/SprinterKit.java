package com.noah.mg.game.games.blockhunt.kits;

import com.noah.mg.game.kit.Kit;
import com.noah.mg.player.SlimePlayer;
import org.bukkit.Material;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class SprinterKit extends Kit {

    public static final int SPEED_SECONDS = 10;
    private static final int SPEED_TWO = 1;

    public SprinterKit() {
        super("Sprinter", "Start with a burst of speed, hiding or seeking.", Material.SUGAR, 10000);
    }

    @Override
    public void apply(SlimePlayer player) {
        // no particles, as they would give a hider away
        player.toBukkit().addPotionEffect(new PotionEffect(PotionEffectType.SPEED, SPEED_SECONDS * 20, SPEED_TWO, false, false));
    }

}
