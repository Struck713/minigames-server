package com.noah.mg.player;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.repository.PlayerRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class CoinTransactionsTest {

    private final List<Runnable> mainThread = new ArrayList<>();
    private final DatabaseExecutor database = new DatabaseExecutor(this.mainThread::add, Logger.getAnonymousLogger());
    private final List<Integer> returned = new ArrayList<>();
    private final List<String> outcomes = new ArrayList<>();
    private final SlimePlayer player = new SlimePlayer(UUID.randomUUID());
    private SlimePlayer online = this.player;

    private final CoinTransactions transactions = new CoinTransactions(this.database, new PlayerRepository() {
        @Override public SlimePlayer find(UUID uuid) { return null; }
        @Override public void save(SlimePlayer player) { }
        @Override public void addCoins(UUID uuid, int coins) { returned.add(coins); }
    }, uuid -> this.online);

    @Test
    void coinsAreReservedAtOnceAndStayGoneOnSuccess() {
        this.purchase(true);
        assertEquals(300, this.player.getCoins());

        this.finish();

        assertEquals(300, this.player.getCoins());
        assertEquals(List.of("bought"), this.outcomes);
    }

    @Test
    void aRefusedTransactionReturnsTheCoinsAndKeepsLaterEarnings() {
        this.purchase(false);
        this.player.setCoins(this.player.getCoins() + 50);

        this.finish();

        assertEquals(550, this.player.getCoins());
        assertEquals(List.of("refused"), this.outcomes);
    }

    @Test
    void coinsAreReturnedToTheStoreIfThePlayerHasLeft() {
        this.purchase(false);
        this.online = null;

        this.finish();

        assertEquals(List.of(200), this.returned);
    }

    private void purchase(boolean goesThrough) {
        this.player.setCoins(500);
        this.transactions.run("buy", this.player, -200, balance -> {
            assertEquals(500, balance);
            return goesThrough;
        }, () -> this.outcomes.add("bought"), () -> this.outcomes.add("refused"));
    }

    private void finish() {
        // The first wait is for the transaction, the second for anything its callback queued.
        this.database.submit(() -> null).join();
        this.mainThread.forEach(Runnable::run);
        this.database.shutdown();
    }

}
