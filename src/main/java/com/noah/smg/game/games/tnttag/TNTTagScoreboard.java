package com.noah.smg.game.games.tnttag;

import com.noah.smg.game.Game;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardWrapper;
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
    public void init(ScoreboardWrapper wrapper) {
        wrapper.addLine(ServerConstants.PRIMARY_COLOR + "play.smg.com"); //0
        wrapper.addBlankSpace();
        wrapper.addLine(ChatColor.WHITE + "as you can!");
        wrapper.addLine(ChatColor.WHITE + "Run away from the tagger as fast");
        wrapper.addBlankSpace();
        wrapper.addLine(ChatColor.WHITE + "The TNT is not ignited.");
        wrapper.addLine(ChatColor.WHITE + "A tagger will be chosen in " + ChatColor.WHITE + "10s"); //6
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

        if (tntTag.getState() == Game.State.ENDED) {
            ArrayList<PlayerData> players = tntTag.getAlive();
            if (players.size() <= 0) {
                return;
            }
            PlayerData lastAlive = players.get(0);
            wrapper.setLine(5, "The game has ended.");
            wrapper.setLine(6, ServerConstants.PRIMARY_COLOR + lastAlive.toBukkit().getName() + ChatColor.WHITE + " won.");
            return;
        }

        int tagTime = tntTag.getTagTime();
        PlayerData tagged = tntTag.getTagged();
        if (tagTime > 0) {
            wrapper.setLine(6, ChatColor.WHITE + "A tagger will be chosen in " + ServerConstants.PRIMARY_COLOR + tagTime + "s");
            return;
        }

        wrapper.setLine(5, "The TNT will explode in " + ServerConstants.PRIMARY_COLOR + tntTag.getExplodeTime() + "s");

        if (tagged == null) {
            wrapper.setLine(6, ChatColor.WHITE + "Nobody is it.");
            return;
        }
        wrapper.setLine(6, ServerConstants.PRIMARY_COLOR + tagged.toBukkit().getName() + ChatColor.WHITE + " is it.");
    }
}
