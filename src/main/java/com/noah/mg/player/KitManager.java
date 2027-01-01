package com.noah.mg.player;

import com.noah.mg.database.repository.KitRepository;
import com.noah.mg.database.repository.KitRepository.OwnedKits;
import com.noah.mg.game.kit.Kit;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

@AllArgsConstructor
public class KitManager {

    private KitRepository repository;

    public void add(SlimePlayer player, String gameName, Kit kit) {
        this.repository.addOwned(player.getUUID(), gameName, kit.getName());
    }

    public Pair<String, List<String>> load(SlimePlayer player, String gameName) {
        OwnedKits owned = this.repository.find(player.getUUID(), gameName);
        return Pair.of(owned.defaultKit(), owned.owned());
    }

}
