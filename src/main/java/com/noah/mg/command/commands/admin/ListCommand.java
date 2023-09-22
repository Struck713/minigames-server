package com.noah.mg.command.commands.admin;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.PlayerUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class ListCommand extends Command {

    public ListCommand() {
        super("list", SlimeRank.HELPER.getPower(), Lang.get("List", "/list"));
    }

    @Override
    public CommandReturn execute(SlimePlayer data, String[] args) {
        List<String> playerNames = PlayerUtil.getOnlinePlayersNames();
        data.sendMessage(Lang.get("List", "There are %s online: %s", Lang.number(playerNames.size(), "player"), StringUtils.join(playerNames, ", ")));
        return CommandReturn.EXIT;
    }
    
}
