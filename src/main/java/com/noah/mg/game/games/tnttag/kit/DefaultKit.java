package com.noah.mg.game.games.tnttag.kit;

import com.noah.mg.game.kit.Kit;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.RandomUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Random;

public class DefaultKit extends Kit {

    private static final List<PotionEffectType> EFFECTS = List.of(PotionEffectType.JUMP, PotionEffectType.SPEED, PotionEffectType.SLOW, PotionEffectType.CONFUSION);

    public DefaultKit() {
        super("Default", "Maybe... we don't want this one.", Material.GRASS_BLOCK, 0);
    }

    @Override
    public void activate(SlimePlayer player) {
        Player bukkitPlayer = player.toBukkit();
        bukkitPlayer.addPotionEffect(RandomUtil.random(EFFECTS).createEffect(5 * 20, 3));
    }

}
