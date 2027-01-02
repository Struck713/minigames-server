package com.noah.mg.command.commands.admin;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.hub.world.WorldManager;
import com.noah.mg.menu.menus.WorldMenu;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;

public class WorldCommand extends Command {
    private WorldManager worldManager;

    public WorldCommand(final WorldManager worldManager) {
        super("world", SlimeRank.BUILDER.getPower(), Lang.helpMenu("WorldManager",
                "/world help",
                "/world list",
                "/world create <name>"));
        this.worldManager = worldManager;
    }

    @Override
    public CommandReturn execute(SlimePlayer player, String[] args) {

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("help")) return CommandReturn.HELP;
        }

        if (args.length == 2) {
            final String name = args[1];
            if (args[0].equalsIgnoreCase("create")) {
                this.worldManager.create(args[1], true);
                player.sendMessage(Lang.get("WorldManager", "Created world with name: %s", name));
                return CommandReturn.EXIT;
            }
        }

        new WorldMenu(this.worldManager, player);

        return CommandReturn.EXIT;
    }
}
