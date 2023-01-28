package com.noah.smg.hub.message;

import com.mongodb.client.MongoCollection;
import com.noah.smg.database.Database;
import com.noah.smg.hub.message.MessageManager;
import com.noah.smg.util.RandomUtil;
import com.noah.smg.util.ServerConstants;
import lombok.AllArgsConstructor;
import org.bson.Document;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerListPingEvent;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
public class ListPingListener implements Listener {

    private static final String HEADER = ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + ServerConstants.SERVER_NAME + ChatColor.GRAY + " - Minecraft Minigames\n";

    private MessageManager messageManager;

    @EventHandler
    public void onServerListPing(final ServerListPingEvent event) {
        String message = this.messageManager.get(MessageManager.MessageType.MOTD);
        event.setMaxPlayers(event.getNumPlayers() + 1);
        event.setMotd(HEADER + ChatColor.GRAY + message);
    }




}
