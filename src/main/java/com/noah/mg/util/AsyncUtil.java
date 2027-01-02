package com.noah.mg.util;

import com.noah.mg.Hub;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class AsyncUtil {

    /** Runs {@code retrieve} off the main thread, then {@code callback} on it. */
    public static <T> void runAsync(Hub plugin, Supplier<T> retrieve, Consumer<T> callback) {
        new BukkitRunnable() {

            @Override
            public void run() {
                T data = retrieve.get();
                Bukkit.getScheduler().runTask(plugin, () -> callback.accept(data));
            }
        }.runTaskAsynchronously(plugin);
    }

    public static void runAsync(Hub plugin, Runnable runnable) {
        new BukkitRunnable() {

            @Override
            public void run() {
                runnable.run();
            }
        }.runTaskAsynchronously(plugin);
    }

}
