package com.noah.smg.game.kit;

import com.noah.smg.game.Game;
import com.noah.smg.player.ConnectedPlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KitManager {

    private Game game;
    private HashMap<ConnectedPlayer, Kit> selectedKit;
    private List<Kit> kits;

    public KitManager(Game game) {
        this.game = game;
        this.kits = new ArrayList<>();
    }

    private void register(Kit kit) {
        kits.add(kit);
    }

    public void activate(ConnectedPlayer player) {
        Kit kit = selectedKit.get(player);
        if (kit == null) {
            return;
        }
        kit.activate(player);
    }

    public void applyAll() {
        for (Map.Entry<ConnectedPlayer, Kit> entries : selectedKit.entrySet()) {
            ConnectedPlayer player = entries.getKey();
            Kit kit = entries.getValue();
            kit.apply(player);
        }
    }

    public void updateAll() {
        for (Map.Entry<ConnectedPlayer, Kit> entries : selectedKit.entrySet()) {
            Kit kit = entries.getValue();
            kit.update();
        }
    }


}
