package com.noah.mg.game.kit;

import com.noah.mg.game.Game;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.statistics.StatisticsManager;

public class KitSelectInventory extends Menu {

    public KitSelectInventory(Game game, KitManager kitManager, StatisticsManager statisticsManager, PlayerData playerData) {
        super(playerData, "Kits", 9);



        this.open();
    }

}
