package com.noah.smg.hub.message;

import com.noah.smg.ServerConstants;
import lombok.AllArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerListPingEvent;

@AllArgsConstructor
public class ListPingListener implements Listener {

    private static final String HEADER = ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + ServerConstants.SERVER_NAME + ChatColor.GRAY + " - Minecraft Minigames\n";

    private MessageManager messageManager;

    @EventHandler
    public void onServerListPing(ServerListPingEvent event) {
        String message = this.messageManager.get(MessageManager.MessageType.MOTD);
        event.setMaxPlayers(event.getNumPlayers() + 1);
        event.setMotd(HEADER + ChatColor.GRAY + message);
    }




}
