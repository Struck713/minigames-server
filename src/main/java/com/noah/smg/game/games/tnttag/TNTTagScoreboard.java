package com.noah.smg.game.games.tnttag;

import com.noah.smg.game.Game;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.scoreboard.ScoreboardWrapper;
import com.noah.smg.scoreboard.boards.GameScoreboard;
import com.noah.smg.util.ServerConstants;
import org.bukkit.ChatColor;
import org.bukkit.Server;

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
                ChatColor.WHITE + "A tagger will be chosen in " + ChatColor.WHITE + "10s",
                ChatColor.WHITE + "The TNT is not ignited.",
                ScoreboardWrapper.BLANK,
                ChatColor.WHITE + "Run away from the tagger as fast",
                ChatColor.WHITE + "as you can!",
                ScoreboardWrapper.BLANK,
                ServerConstants.PRIMARY_COLOR + ServerConstants.SERVER_URL
        );
    }

    @Override
    public void update(ScoreboardWrapper wrapper, PlayerData player) {

        if (tntTag.getState() == Game.State.ENDED) {
            ArrayList<PlayerData> players = tntTag.getAlive();
            if (players.size() <= 0) {
                return;
            }
            PlayerData lastAlive = players.get(0);
            wrapper.setLine(6, "The game has ended.");
            wrapper.setLine(7, ServerConstants.PRIMARY_COLOR + lastAlive.toBukkit().getName() + ChatColor.WHITE + " won.");
            return;
        }

        int tagTime = tntTag.getTagTime();
        PlayerData tagged = tntTag.getTagged();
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
