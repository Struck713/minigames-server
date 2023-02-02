package com.noah.smg.event;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;

public class Events {

    public static void call(Event event) {
        Bukkit.getPluginManager().callEvent(event);
    }

}
