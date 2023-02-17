package com.noah.mg.command.commands.admin;

import com.noah.mg.Hub;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.FileUtil;
import com.noah.mg.util.Lang;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.File;
import java.util.*;

public class MapCommand extends Command {

    //private Map<UUID, com.noah.mg.game.map.Map> editor;

    public MapCommand() {
        super("map", Ranks.BUILDER.getPower(), Lang.helpMenu("Map",
                "/map init <name>",
                     "/map points add",
                     "/map points clear",
                     "/map export"));
        //this.editor = new HashMap<>();
    }

    @Override
    public CommandReturn execute(PlayerData data, String[] args) {
        return CommandReturn.HELP;
//        if (args.length >= 1) {
//            if (args[0].equalsIgnoreCase("init")) {
//                String name = StringUtils.join(args, " ", 1, args.length);
//                data.sendMessage(Lang.get("Map", "Initialized map context for map: %s", name));
//                this.editor.put(data.getUUID(), new com.noah.mg.game.map.Map(new File(""), name, "Some description", Arrays.asList(data.getName()), new ArrayList<>()));
//                return CommandReturn.EXIT;
//            }
//            if (args.length == 1) {
//                if (args[0].equalsIgnoreCase("export")) {
//                    MapData mapData = this.editor.get(data.getUUID());
//                    if (mapData == null) {
//                        data.sendMessage(Lang.get("Map", "Please initialize a map context with: %s", "/map init <name>"));
//                        return CommandReturn.EXIT;
//                    }
//                    World world = data.toBukkit().getWorld();
//                    File folder = world.getWorldFolder();
//                    FileUtil.write(Hub.GSON.toJson(mapData), new File(folder, "config.json"));
//                    data.sendMessage(Lang.get("Map", "Wrote to the %s in the world folder: %s", "config.json", folder.getPath()));
//                    return CommandReturn.EXIT;
//                }
//            }
//            if (args.length == 2) {
//                if (args[0].equalsIgnoreCase("points")) {
//                    if (args[1].equalsIgnoreCase("add")) {
//                        MapData mapData = this.editor.get(data.getUUID());
//                        if (mapData == null) {
//                            data.sendMessage(Lang.get("Map", "Please initialize a map context with: %s", "/map init <name>"));
//                            return CommandReturn.EXIT;
//                        }
//                        Location location = data.toBukkit().getLocation();
//                        MapPoint mapPoint = new MapPoint(location.getBlockX() + 0.5, location.getY(), location.getBlockZ() + 0.5);
//                        mapData.getPoints().add(mapPoint);
//                        data.sendMessage(Lang.get("Map", "Added map point: %s", Lang.location(mapPoint.toLocation(location.getWorld()))));
//                        return CommandReturn.EXIT;
//                    }
//                    if (args[1].equalsIgnoreCase("clear")) {
//                        MapData mapData = this.editor.get(data.getUUID());
//                        if (mapData == null) {
//                            data.sendMessage(Lang.get("Map", "Please initialize a map context with: %s", "/map init <name>"));
//                            return CommandReturn.EXIT;
//                        }
//                        mapData.getPoints().clear();
//                        data.sendMessage(Lang.get("Map", "Cleared all the map points from your context."));
//                        return CommandReturn.EXIT;
//                    }
//                }
//            }
//        }
        //return CommandReturn.HELP;
    }
}
