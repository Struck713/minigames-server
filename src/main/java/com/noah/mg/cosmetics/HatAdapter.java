package com.noah.mg.cosmetics;

import com.noah.mg.player.SlimePlayer;

public class HatAdapter implements CosmeticAdapter {

    @Override
    public void spawn(Cosmetic cosmetic, SlimePlayer player) {
        player.getInventory().setHelmet(cosmetic.getItem(true));
    }

    @Override
    public void destroy(Cosmetic cosmetic, SlimePlayer player) {
        player.getInventory().setHelmet(null);
    }
}
