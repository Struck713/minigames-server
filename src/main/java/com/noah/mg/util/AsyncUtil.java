package com.noah.mg.util;

import java.util.function.Consumer;
import java.util.function.Supplier;

import org.bukkit.scheduler.BukkitRunnable;

import com.noah.mg.Hub;

public class AsyncUtil {

    public static <T> void runAsync(Hub plugin, Supplier<T> retrieve, Consumer<T> callback) {
        new BukkitRunnable() {

            @Override
            public void run() {
                T data = retrieve.get();
                callback.accept(data);
            }
        }.runTaskAsynchronously(plugin);
    }

    public static <T> void runAsync(Hub plugin, Runnable runnable) {
        new BukkitRunnable() {

            @Override
            public void run() {
                runnable.run();
            }
        }.runTaskAsynchronously(plugin);
    }

}
