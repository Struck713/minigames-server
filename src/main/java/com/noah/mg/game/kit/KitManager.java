package com.noah.mg.game.kit;

import com.noah.mg.player.SlimePlayer;
import lombok.Getter;
import org.bukkit.Material;

import java.util.*;

public class KitManager {

    public static final Kit DEFAULT_KIT = new Kit("Default", "The kit of champions. The infamous default kit!", Material.GRASS_BLOCK, 0) {};

    private HashMap<SlimePlayer, Kit> selectedKit;
    @Getter private List<Kit> kits;

    public KitManager(Kit... kits) {
        this.kits = new ArrayList<>(Arrays.asList(kits));
        this.selectedKit = new HashMap<>();
    }

    public void activate(SlimePlayer player) {
        Kit kit = this.get(player);
        if (kit == null) {
            return;
        }
        kit.activate(player);
    }

    public void applyAll() {
        for (Map.Entry<SlimePlayer, Kit> entries : selectedKit.entrySet()) {
            SlimePlayer data = entries.getKey();
            Kit kit = entries.getValue();
            kit.apply(data);
        }
    }

    public boolean select(SlimePlayer player, Kit kit) {
        if (hasSelected(player, kit)) return false;
        this.selectedKit.put(player, kit);
        return true;
    }

    public void clear(SlimePlayer player) {
        this.selectedKit.remove(player);
    }

    public boolean hasSelected(SlimePlayer player, Kit kit) {
        Kit selected = this.get(player);
        return selected != null && selected.equals(kit);
    }

    public Kit get(SlimePlayer player) {
        return this.selectedKit.get(player);
    }

    public Kit getDefaultKit() {
        return this.kits.isEmpty() ? null : this.kits.get(0);
    }

}
