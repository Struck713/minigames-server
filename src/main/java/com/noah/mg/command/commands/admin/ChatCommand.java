package com.noah.mg.command.commands.admin;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;

public class ChatCommand extends Command {

    public ChatCommand() {
        super("chat",
                SlimeRank.ADMIN.getPower(),
                Lang.helpMenu(
                        "Chat",
                        "/chat commands",
                        "/chat messages"
                )
        );
    }

    @Override
    public CommandReturn execute(SlimePlayer data, String[] args) {
        if (args.length == 1) {
            String selector = args[0].toLowerCase();
//            switch (selector) {
//                case "commands": changeFlag("Commands", data, PlayerData.Flags.ADMIN_COMMANDS); break;
//                case "messages": changeFlag("Commands", data, PlayerData.Flags.ADMIN_MESSAGES); break;
//                default: break;
//            }

            data.sendMessage(Lang.wrong("Chat", "The flag, %s, cannot be enabled.", selector));
            return CommandReturn.EXIT;
        }
        return CommandReturn.HELP;
    }

    public void changeFlag(String name, SlimePlayer data, SlimePlayer.Flags flag) {
        boolean last = !data.getFlag(flag);
        data.setFlag(flag, last);
        data.sendMessage(Lang.important("Chat", name + " are now %s.", (last ? "shown" : "hidden")));
    }

}
