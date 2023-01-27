package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;

public class UptimeCommand extends Command {

    private long initialized;

    public UptimeCommand() {
        super("uptime", RankData.ADMIN.getPower(), Lang.get("Uptime", "/uptime"));
        this.initialized = System.currentTimeMillis();
    }

    @Override
    public CommandReturn execute(PlayerData data, String[] args) {
        long uptime = System.currentTimeMillis() - this.initialized;
        int seconds = (int) (uptime / 1000) % 60 ;
        int minutes = (int) ((uptime / (1000*60)) % 60);
        int hours   = (int) ((uptime / (1000*60*60)) % 24);
        String uptimeMessage = hours + " hour(s), " + minutes + " minute(s), " + seconds + " second(s)";
        data.sendMessage(Lang.important("Uptime", "The server has been up for: %s", uptimeMessage));
        return CommandReturn.EXIT;
    }
}
