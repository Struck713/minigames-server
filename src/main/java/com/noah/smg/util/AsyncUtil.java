package com.noah.smg.util;

import com.noah.smg.Hub;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.function.Consumer;
import java.util.function.Function;

public class AsyncUtil {

    public static <O, R> void doAsync(Hub plugin, O object, Function<O, R> function, Consumer<R> callback) {
        new BukkitRunnable() {

            @Override
            public void run() {
                R ret = function.apply(object);
                callback.accept(ret);
            }
        }.runTaskAsynchronously(plugin);
    }

}
