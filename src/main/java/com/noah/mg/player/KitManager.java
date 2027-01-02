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

    /** @return {@code false} if nothing was bought; the player then keeps their coins. */
    public boolean purchase(SlimePlayer player, String gameName, Kit kit) {
        if (!this.repository.purchase(player.getUUID(), gameName, kit.getName(), player.getCoins(), kit.getPrice())) return false;
        player.setCoins(player.getCoins() - kit.getPrice());
        return true;
    }

    public Pair<String, List<String>> load(SlimePlayer player, String gameName) {
        OwnedKits owned = this.repository.find(player.getUUID(), gameName);
        return Pair.of(owned.defaultKit(), owned.owned());
    }

}
