package com.noah.mg.game.games.blockhunt.kits;

import com.noah.mg.game.kit.Kit;
import org.bukkit.Material;

public class JesterKit extends Kit {

    public static final int TAUNT_COOLDOWN_SECONDS = 15;
    public static final double WRONG_HIT_DAMAGE = 1;

    public JesterKit() {
        super("Jester", "Taunt more often, and wrong hits hurt half as much.", Material.NOTE_BLOCK, 15000);
    }

}
