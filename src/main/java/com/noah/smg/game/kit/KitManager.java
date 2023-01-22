package com.noah.smg.game.kit;

import com.noah.smg.game.Game;
import com.noah.smg.player.data.PlayerData;
import lombok.Getter;

import java.util.*;

public class KitManager {

    private Game game;
    private HashMap<PlayerData, Kit> selectedKit;
    @Getter private List<Kit> kits;

    public KitManager(Game game, Kit... kits) {
        this.game = game;
        this.kits = new ArrayList<>(Arrays.asList(kits));
        this.selectedKit = new HashMap<>();
    }

//    private void register(Kit kit) {
//        kits.add(kit);
//    }

    public void activate(PlayerData player) {
        Kit kit = this.get(player);
        if (kit == null) {
            return;
        }
        kit.activate(player);
    }

    public void applyAll() {
        for (Map.Entry<PlayerData, Kit> entries : selectedKit.entrySet()) {
            PlayerData player = entries.getKey();
            Kit kit = entries.getValue();
            kit.apply(player);
        }
    }

    public void updateAll() {
        for (Map.Entry<PlayerData, Kit> entries : selectedKit.entrySet()) {
            Kit kit = entries.getValue();
            kit.update();
        }
    }

    public boolean select(PlayerData player, Kit kit) {
        if (this.get(player).equals(kit)) return false;
        this.selectedKit.put(player, kit);
        return true;
    }

    public void clear(PlayerData player) {
        this.selectedKit.remove(player);
    }

    public boolean hasSelected(PlayerData player, Kit kit) {
        Kit selected = this.get(player);
        return selected != null && selected.equals(kit);
    }

    public Kit get(PlayerData player) {
        return this.selectedKit.getOrDefault(player, this.getDefaultKit());
    }

    public Kit getDefaultKit() {
        return this.kits.isEmpty() ? null : this.kits.get(0);
    }

    public Kit getKitByName(String name) {
        return this.getKits().stream()
                .filter(kit -> kit.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

}
