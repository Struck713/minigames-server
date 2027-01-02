package com.noah.mg.listeners;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimeLevel;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.player.log.LogData;
import com.noah.mg.player.log.LogManager;
import com.noah.mg.player.punish.Punishment;
import com.noah.mg.util.player.MessageBuilder;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.Arrays;
import java.util.Date;

/** Shows and logs what players type. */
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

        if (sender == null) return;

        if (sender.isMuted()) {
            player.sendMessage(Punishment.mutedNotice());
            this.playerManager.sendStaffMessage(SlimeRank.MOD, "Chat", "%s (muted) tried to say: %s", sender.getName(), message);
            this.logManager.log(new LogData(player.getUniqueId(), new Date(), message, Arrays.asList(LogData.Flags.MUTED)));
            return;
        }

        SlimeLevel levels = sender.getLevels();
        String level = levels.getLevelColor().toString() + levels.getLevel();
        BaseComponent format = MessageBuilder.of(level)
                .hover(
                        ServerConstants.PRIMARY_COLOR + "Level " + levels.getLevel(),
                        ChatColor.WHITE + "Progress: " + ServerConstants.PRIMARY_COLOR +  levels
                )
                .add(" ")
                .add(sender.getDisplayName(ChatColor.GRAY))
                .hover(ChatColor.WHITE + "Rank and NAME")
                .add(" " + ChatColor.WHITE + message)
                .build();

        this.logManager.log(new LogData(player.getUniqueId(), new Date(), message));

        Game game = sender.getGame(); // read once: the main thread can clear it meanwhile
        if (game != null) {
            if (!game.getAlive().contains(sender) && game.getState() == Game.State.STARTED) {
                BaseComponent deadFormat = new TextComponent(ChatColor.DARK_GRAY + ChatColor.BOLD.toString() + "D " + ChatColor.RESET);
                deadFormat.addExtra(format);
                for (SlimePlayer data : game.getPlayers()) {
                    if (game.getAlive().contains(data)) continue;
                    data.sendMessage(deadFormat);
                }
            } else for (SlimePlayer data : game.getPlayers()) data.sendMessage(format);
            return;
        }

        for (SlimePlayer playerData : this.playerManager.getPlayers()) {
            if (playerData.isGame()) continue;
            playerData.sendMessage(format);
        }
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        SlimePlayer player = this.playerManager.getByPlayer(event.getPlayer());
        if (player == null) return; // a log row needs a stored player
        this.logManager.log(new LogData(player.getUUID(), new Date(), event.getMessage()));
    }

}
