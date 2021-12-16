package com.noah.smg.game.kit;

import com.noah.smg.game.Game;
import com.noah.smg.player.ConnectedPlayer;
import lombok.Getter;

import java.util.*;

public class KitManager {

    private Game game;
    private HashMap<ConnectedPlayer, Kit> selectedKit;
    @Getter private List<Kit> kits;

    public KitManager(Game game, Kit... kits) {
        this.game = game;
        this.kits = new ArrayList<>(Arrays.asList(kits));
        this.selectedKit = new HashMap<>();
    }

//    private void register(Kit kit) {
//        kits.add(kit);
//    }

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

    public void select(ConnectedPlayer player, Kit kit) {
        this.selectedKit.put(player, kit);
    }

    public void clear(ConnectedPlayer player) {
        this.selectedKit.remove(player);
    }

    public boolean hasSelected(ConnectedPlayer player, Kit kit) {
        Kit selected = this.selectedKit.get(player);
        return selected != null && selected.equals(kit);
    }

    public Kit getKitByName(String name) {
        return this.getKits().stream()
                .filter(kit -> kit.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

}
