package com.noah.mg.player;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.repository.PlayerRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;
import java.util.function.Function;
import java.util.function.IntPredicate;

/**
 * Database transactions that change a player's coins.
 * <p>
 * The balance in memory changes before the transaction is queued, so that any save queued after it
 * carries the change, and coins being spent cannot be spent again. A transaction that does not go
 * through is undone.
 */
@AllArgsConstructor
public class CoinTransactions {

    @Getter private final DatabaseExecutor database;
    private final PlayerRepository repository;
    private final Function<UUID, SlimePlayer> online;

    /**
     * @param change      coins gained, or spent if negative.
     * @param transaction given the balance from before the change; returns whether it went through.
     */
    public void run(String description, SlimePlayer player, int change, IntPredicate transaction,
                    Runnable success, Runnable refused) {
        int balance = player.getCoins();
        player.setCoins(balance + change);

        UUID uuid = player.getUUID();
        Runnable undo = () -> {
            this.undo(uuid, change);
            refused.run();
        };
        this.database.call(description, () -> transaction.test(balance), done -> {
            if (done) success.run();
            else undo.run();
        }, failure -> undo.run());
    }

    private void undo(UUID uuid, int change) {
        SlimePlayer current = this.online.apply(uuid);
        if (current != null) current.setCoins(current.getCoins() - change);
        // They left, and the save made as they did so included the change.
        else this.database.write("return coins to " + uuid, () -> this.repository.addCoins(uuid, -change));
    }

}
