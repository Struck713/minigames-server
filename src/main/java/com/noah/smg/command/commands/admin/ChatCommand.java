package com.noah.smg.command.commands.admin;

import com.noah.smg.command.Command;
import com.noah.smg.command.CommandReturn;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.data.Ranks;
import com.noah.smg.util.Lang;

public class ChatCommand extends Command {

    public ChatCommand() {
        super("chat",
                Ranks.ADMIN.getPower(),
                Lang.helpMenu(
                        "Chat",
                        "/chat commands",
                        "/chat messages"
                )
        );
    }

    @Override
    public CommandReturn execute(PlayerData data, String[] args) {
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

    public void changeFlag(String name, PlayerData data, PlayerData.Flags flag) {
        boolean last = !data.getFlag(flag);
        data.setFlag(flag, last);
        data.sendMessage(Lang.important("Chat", name + " are now %s.", (last ? "shown" : "hidden")));
    }

}
