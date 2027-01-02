package com.noah.mg.game.kit;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.KitRepository;
import com.noah.mg.database.KitRepository.OwnedKits;
import com.noah.mg.player.CoinTransactions;
import com.noah.mg.player.SlimePlayer;
import lombok.AllArgsConstructor;

import java.util.UUID;

/** The kits players own across games. {@link KitManager} holds what they picked for one. */
@AllArgsConstructor
public class OwnedKitManager {

    private KitRepository repository;
    private CoinTransactions transactions;

    /** The price is taken at once, and given back if the purchase does not go through. */
    public void purchase(SlimePlayer player, String gameName, Kit kit, Runnable bought, Runnable refused) {
        UUID uuid = player.getUUID();
        int price = kit.getPrice();
        this.transactions.run("sell the kit " + kit.getName() + " to " + uuid, player, -price,
                balance -> this.repository.purchase(uuid, gameName, kit.getName(), balance, price), bought, refused);
    }

    public DatabaseExecutor getDatabase() { return this.transactions.getDatabase(); }

    public OwnedKits load(SlimePlayer player, String gameName) {
        return this.repository.find(player.getUUID(), gameName);
    }

}
