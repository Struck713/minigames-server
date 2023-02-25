package com.noah.mg.cosmetics;

import com.noah.mg.player.SlimePlayer;

public interface CosmeticAdapter {

    void spawn(Cosmetic cosmetic, SlimePlayer player);
    void update(Cosmetic cosmetic, SlimePlayer player);
    void destroy(Cosmetic cosmetic, SlimePlayer player);

}
