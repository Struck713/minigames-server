package com.noah.smg.hub.listeners;

import com.noah.smg.util.RandomUtil;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerListPingEvent;

import java.util.Random;

public class ListPingListener implements Listener {

    private String header = ChatColor.YELLOW + ChatColor.BOLD.toString() + "Struck's Minigames\n";
    private String[] motd = {
            "We've got a lot going on. Join now!",
            "It's pretty cold over here!",
            "TNTTag is now " + ChatColor.YELLOW + "live" + ChatColor.GRAY + "!",
            ChatColor.DARK_RED + "Can't connect to server" + ChatColor.GRAY + "...jk"
    };

    @EventHandler
    public void ping(final ServerListPingEvent event) {
        String random = motd[RandomUtil.random(0, motd.length)];
        event.setMotd(header + ChatColor.GRAY + random);
    }




}
