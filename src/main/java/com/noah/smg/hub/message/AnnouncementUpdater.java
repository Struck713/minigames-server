package com.noah.smg.hub.message;

import com.noah.smg.util.player.PlayerUtil;
import lombok.AllArgsConstructor;
import org.bukkit.scheduler.BukkitRunnable;

@AllArgsConstructor
public class AnnouncementUpdater extends BukkitRunnable {

    private MessageManager messageManager;

    @Override
    public void run() {
        String message = messageManager.get(MessageManager.MessageType.ANNOUNCEMENTS);
        PlayerUtil.broadcast(message);
    }
}
