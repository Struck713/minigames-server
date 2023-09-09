package com.noah.mg.game.games.tnttag;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.scoreboard.ScoreboardWrapper;
import com.noah.mg.scoreboard.boards.GameScoreboard;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TNTTagScoreboard extends GameScoreboard {

    private TNTTag tntTag;

    public TNTTagScoreboard(TNTTag tntTag) {
        super(tntTag);
        this.tntTag = tntTag;
    }

    @Override
    public List<String> init() {
        return Arrays.asList(
                ChatColor.WHITE + "A tagger will be chosen in " + ServerConstants.PRIMARY_COLOR + "10s",
                ChatColor.WHITE + "The TNT is not ignited.",
                ScoreboardWrapper.BLANK,
                ChatColor.WHITE + "Run away from the tagger as fast",
                ChatColor.WHITE + "as you can!",
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, SlimePlayer player) {

        if (tntTag.getState() == Game.State.ENDED) {
            ArrayList<SlimePlayer> players = tntTag.getAlive();
            if (players.size() <= 0) {
                return;
            }
            SlimePlayer lastAlive = players.get(0);
            wrapper.setLine(6, "The game has ended.");
            wrapper.setLine(7, ServerConstants.PRIMARY_COLOR + lastAlive.toBukkit().getName() + ChatColor.WHITE + " won.");
            return;
        }

        int tagTime = tntTag.getTagTime();
        SlimePlayer tagged = tntTag.getTagged();
        if (tagTime > 0) {
            wrapper.setLine(7, ChatColor.WHITE + "A tagger will be chosen in " + ServerConstants.PRIMARY_COLOR + tagTime + "s");
            wrapper.setBlank(6);
            return;
        }

        wrapper.setLine(6, "The TNT will explode in " + ServerConstants.PRIMARY_COLOR + tntTag.getExplodeTime() + "s");

        if (tagged == null) {
            wrapper.setLine(7, ChatColor.WHITE + "Nobody is it.");
            return;
        }
        wrapper.setLine(7, ServerConstants.PRIMARY_COLOR + tagged.toBukkit().getName() + ChatColor.WHITE + " is it.");
    }
}
