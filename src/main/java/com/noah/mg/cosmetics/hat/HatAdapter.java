package com.noah.mg.cosmetics.hat;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticAdapter;
import com.noah.mg.player.SlimePlayer;

public class HatAdapter implements CosmeticAdapter {

    @Override
    public void spawn(Cosmetic cosmetic, SlimePlayer player) {
        player.getInventory().setHelmet(cosmetic.getItem(true));
    }

    @Override
    public void update(Cosmetic cosmetic, SlimePlayer player) {

    }

    @Override
    public void destroy(Cosmetic cosmetic, SlimePlayer player) {

    }
}
