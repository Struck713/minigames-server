package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.RankData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.TimeUtil;

public class UptimeCommand extends Command {

    private long initialized;

    public UptimeCommand() {
        super("uptime", RankData.ADMIN.getPower(), Lang.get("Uptime", "/uptime"));
        this.initialized = System.currentTimeMillis();
    }

    @Override
    public CommandReturn execute(PlayerData data, String[] args) {
        long uptime = System.currentTimeMillis() - this.initialized;
        data.sendMessage(Lang.important("Uptime", "The server has been up for: %s", TimeUtil.format(uptime)));
        return CommandReturn.EXIT;
    }
}
