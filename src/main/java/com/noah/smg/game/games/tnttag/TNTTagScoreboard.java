package com.noah.smg.game.games.tnttag;

import com.noah.smg.game.GameState;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.boards.GameScoreboard;
import com.noah.smg.util.ServerConstants;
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
        this.addLine(ServerConstants.PRIMARY_COLOR + "play.smg.com"); //0
        this.addBlankSpace();
        this.addLine(ChatColor.WHITE + "as you can!");
        this.addLine(ChatColor.WHITE + "Run away from the tagger as fast");
        this.addBlankSpace();
        this.addLine(ChatColor.WHITE + "The TNT is not ignited.");
        this.addLine(ChatColor.WHITE + "A tagger will be chosen in " + ChatColor.WHITE + "10s"); //6
    }

    @Override
    public void update(PlayerData player) {

        if (tntTag.getGameState() == GameState.ENDED) {
            ArrayList<PlayerData> players = tntTag.getAlive();
            if (players.size() <= 0) {
                return;
            }
            PlayerData lastAlive = players.get(0);
            this.setLine(5, "The game has ended.");
            this.setLine(6, ServerConstants.PRIMARY_COLOR + lastAlive.toBukkit().getName() + ChatColor.WHITE + " won.");
            return;
        }

        int tagTime = tntTag.getTagTime();
        PlayerData tagged = tntTag.getTagged();
        if (tagTime > 0) {
            this.setLine(6, ChatColor.WHITE + "A tagger will be chosen in " + ServerConstants.PRIMARY_COLOR + tagTime + "s");
            return;
        }

        this.setLine(5, "The TNT will explode in " + ServerConstants.PRIMARY_COLOR + tntTag.getExplodeTime() + "s");

        if (tagged == null) {
            this.setLine(6, ChatColor.WHITE + "Nobody is it.");
            return;
        }
        this.setLine(6, ServerConstants.PRIMARY_COLOR + tagged.toBukkit().getName() + ChatColor.WHITE + " is it.");
    }
}
