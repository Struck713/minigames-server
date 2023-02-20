package com.noah.mg.hub.message;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedServerPing;
import com.noah.mg.Hub;
import com.noah.mg.ServerConstants;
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
