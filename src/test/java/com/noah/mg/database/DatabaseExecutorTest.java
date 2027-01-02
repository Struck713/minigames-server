package com.noah.mg.database;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseExecutorTest {

    private final List<Runnable> mainThread = new ArrayList<>();
    private final Logger logger = Logger.getAnonymousLogger();
    private final DatabaseExecutor database = new DatabaseExecutor(this.mainThread::add, this.logger);

    @Test
    void aReadSeesEveryWriteSubmittedBeforeIt() throws Exception {
        CountDownLatch slow = new CountDownLatch(1);
        List<String> written = new ArrayList<>();
        this.database.write("first", () -> {
            await(slow);
            written.add("first");
        });
        this.database.write("second", () -> written.add("second"));
        var read = this.database.submit(() -> List.copyOf(written));

        slow.countDown();

        assertEquals(List.of("first", "second"), read.get());
    }

    @Test
    void shutdownFinishesTheQueue() {
        List<Integer> written = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            int number = i;
            this.database.write("number " + i, () -> written.add(number));
        }

        this.database.shutdown();

        assertEquals(100, written.size());
    }

    @Test
    void aFailedWriteDoesNotStopTheNextOne() {
        this.logger.setUseParentHandlers(false);
        List<String> written = new ArrayList<>();
        this.database.write("fail", () -> { throw new IllegalStateException(); });
        this.database.write("succeed", () -> written.add("after"));

        this.database.shutdown();

        assertEquals(List.of("after"), written);
    }

    @Test
    void callbacksAreLeftForTheMainThread() {
        this.logger.setUseParentHandlers(false);
        List<String> outcomes = new ArrayList<>();
        this.database.prepare("read", () -> "value").then(outcomes::add, () -> outcomes.add("failed"));
        this.database.prepare("fail", () -> { throw new IllegalStateException(); })
                .then(result -> outcomes.add("succeeded"), () -> outcomes.add("failed"));
        this.database.shutdown();

        assertTrue(outcomes.isEmpty());
        this.mainThread.forEach(Runnable::run);
        assertEquals(List.of("value", "failed"), outcomes);
    }

    @Test
    void pendingWorkTakesItsPlaceInTheQueueOnlyOnceItIsAskedFor() {
        List<String> order = new ArrayList<>();
        Pending<Boolean> pending = this.database.prepare("read", () -> order.add("read"));
        this.database.write("write", () -> order.add("write"));
        pending.then(result -> { }, () -> { });

        this.database.shutdown();

        assertEquals(List.of("write", "read"), order);
    }

    @Test
    void severalReadsCanBeCombinedInOneTask() {
        Pending<String> first = this.database.prepare("read the first", () -> "a");
        Pending<String> second = this.database.prepare("read the second", () -> "b");

        assertEquals("ab", this.database.submit(() -> first.now() + second.now()).join());
    }

    @Test
    void readingInPlaceIsRefusedOffTheDatabaseThread() {
        List<String> reads = new ArrayList<>();
        Pending<Boolean> pending = this.database.prepare("read a name", () -> reads.add("read"));

        IllegalStateException refused = assertThrows(IllegalStateException.class, pending::now);

        assertTrue(refused.getMessage().contains("read a name"));
        assertTrue(reads.isEmpty());
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

}
