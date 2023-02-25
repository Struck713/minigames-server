package com.noah.mg.listeners;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimeLevel;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.log.LogData;
import com.noah.mg.player.log.LogManager;
import com.noah.mg.util.Lang;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Arrays;
import java.util.Date;

public class PlayerChatListener implements Listener {

    private PlayerManager playerManager;
    private LogManager logManager;

    public PlayerChatListener(PlayerManager playerManager, LogManager logManager) {
        this.playerManager = playerManager;
        this.logManager = logManager;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        event.setCancelled(true);

        Player player = event.getPlayer();
        String message = event.getMessage();
        SlimePlayer sender = this.playerManager.getByPlayer(player);
        SlimeLevel levels = sender.getLevels();

        String level = levels.getLevelColor().toString() + levels.getLevel();
        String format = level + " " + sender.getDisplayName(ChatColor.GRAY) + ChatColor.WHITE + " " + message;
//        BaseComponent format = MessageBuilder.of()
//                .add(level)
//                .add(" ")
//                .add(sender.getDisplayName(ChatColor.GRAY))
//                .add(" " + ChatColor.WHITE + message)
//                .build();
        event.setCancelled(true);

        if (sender.getFlag(SlimePlayer.Flags.MUTED)) {
            player.sendMessage(Lang.get("Mute", "You are current muted. If you believe this is unfair, please appeal at %s.", ServerConstants.SERVER_URL));
            this.playerManager.sendStaffMessage(SlimeRank.MOD, "Chat", "%s (muted) tried to say: %s", sender.getName(), message);
            this.logManager.log(new LogData(player.getUniqueId(), new Date(), message, Arrays.asList(LogData.Flags.MUTED)));
            return;
        }

        this.logManager.log(new LogData(player.getUniqueId(), new Date(), message));

        if (sender.isGame()) {
            Game game = sender.getGame();
            if (!game.getAlive().contains(sender) && game.getState() == Game.State.STARTED) {
//                BaseComponent deadFormat = new TextComponent(ChatColor.DARK_GRAY + "[DEAD] ");
//                deadFormat.addExtra(format);
                for (SlimePlayer data : game.getPlayers()) {
                    if (game.getAlive().contains(data)) continue;
                    data.sendMessage(ChatColor.DARK_GRAY + "[DEAD] " + format);
                }
            } else for (SlimePlayer data : game.getPlayers()) data.sendMessage(format);
            return;
        }

        for (SlimePlayer playerData : this.playerManager.getPlayers()) {
            if (playerData.isGame()) continue;
            playerData.sendMessage(format);
        }
    }


}
