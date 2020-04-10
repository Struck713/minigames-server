package com.noah.smg.game.games.tnttag;

import com.noah.smg.game.GameState;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.scoreboard.boards.GameScoreboard;
import org.bukkit.ChatColor;

import java.util.ArrayList;

public class TNTTagScoreboard extends GameScoreboard {

    private TNTTag tntTag;

    public TNTTagScoreboard(TNTTag tntTag) {
        super(tntTag);
        this.tntTag = tntTag;
    }

    @Override
    public void init() {
        this.addLine(ChatColor.YELLOW + "play.smg.com"); //0
        this.addBlankSpace();
        this.addLine(ChatColor.WHITE + "as you can!");
        this.addLine(ChatColor.WHITE + "Run away from the tagger as fast");
        this.addBlankSpace();
        this.addLine(ChatColor.WHITE + "The TNT is not ignited.");
        this.addLine(ChatColor.WHITE + "A tagger will be chosen in " + ChatColor.WHITE + "10s"); //6
    }

    @Override
    public void update(ConnectedPlayer player) {

        if (tntTag.getGameState() == GameState.ENDED) {
            ArrayList<ConnectedPlayer> players = tntTag.getAlive();
            if (players.size() <= 0) {
                return;
            }
            ConnectedPlayer lastAlive = players.get(0);
            this.setLine(5, "The game has ended.");
            this.setLine(6, ChatColor.YELLOW + lastAlive.getPlayer().getName() + ChatColor.WHITE + " won.");
            return;
        }

        int tagTime = tntTag.getTagTime();
        ConnectedPlayer tagged = tntTag.getTagged();
        if (tagTime > 0) {
            this.setLine(6, ChatColor.WHITE + "A tagger will be chosen in " + ChatColor.YELLOW + tagTime + "s");
            return;
        }

        this.setLine(5, "The TNT will explode in " + ChatColor.YELLOW + tntTag.getExplodeTime() + "s");

        if (tagged == null) {
            this.setLine(6, ChatColor.WHITE + "Nobody is it.");
            return;
        }
        this.setLine(6, ChatColor.YELLOW + tagged.getPlayer().getName() + ChatColor.WHITE + " is it.");
    }
}
