package com.noah.mg.command.commands.admin;

import com.noah.mg.Hub;
import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.FileUtil;
import com.noah.mg.util.Lang;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Location;
import org.bukkit.World;
import org.checkerframework.checker.units.qual.A;

import java.io.File;
import java.util.*;

public class MapCommand extends Command {

    @Getter
    @AllArgsConstructor
    private class MapData {

        @Setter private String name;
        @Setter private String description;
        private List<String> authors;
        private List<MapPoint> points;

        @Override
        public String toString() {
            return "MapData{" +
                    "name='" + name + '\'' +
                    ", description='" + description + '\'' +
                    ", authors=" + authors +
                    ", points=" + points +
                    '}';
        }
    }

    private java.util.Map<UUID, MapData> editor;

    public MapCommand() {
        super("map", Ranks.BUILDER.getPower(), Lang.helpMenu("Map",
                "/map init <name>",
                     "/map name <name>",
                     "/map description <description>",
                     "/map points add",
                     "/map points clear",
                     "/map authors add <name>",
                     "/map authors remove <name>",
                     "/map export"));
        this.editor = new HashMap<>();
    }

    @Override
    public CommandReturn execute(PlayerData data, String[] args) {
        if (args.length >= 1) {

            if (args[0].equalsIgnoreCase("init")) {
                String name = StringUtils.join(args, " ", 1, args.length);
                data.sendMessage(Lang.get("Map", "Initialized map context for %s!", name));
                this.editor.put(data.getUUID(), new MapData(name, "", new ArrayList<>(), new ArrayList<>()));
                return CommandReturn.EXIT;
            }

            if (args[0].equalsIgnoreCase("name")) {
                MapData mapData = this.editor.get(data.getUUID());
                if (mapData == null) {
                    data.sendMessage(Lang.get("Map", "Please initialize a map context with: %s", "/map init <name>"));
                    return CommandReturn.EXIT;
                }

                String name = StringUtils.join(args, " ", 1, args.length);
                String oldName = mapData.getName();
                mapData.setName(name);
                data.sendMessage(Lang.get("Map", "Changed %s's name to: %s", oldName, name));
                return CommandReturn.EXIT;
            }

            if (args[0].equalsIgnoreCase("description")) {
                MapData mapData = this.editor.get(data.getUUID());
                if (mapData == null) {
                    data.sendMessage(Lang.get("Map", "Please initialize a map context with: %s", "/map init <name>"));
                    return CommandReturn.EXIT;
                }

                String name = StringUtils.join(args, " ", 1, args.length);
                mapData.setDescription(name);
                data.sendMessage(Lang.get("Map", "Set %s's description to: %s", mapData.getName(), name));
                return CommandReturn.EXIT;
            }

            if (args.length == 1) {
                if (args[0].equalsIgnoreCase("export")) {
                    MapData mapData = this.editor.get(data.getUUID());
                    if (mapData == null) {
                        data.sendMessage(Lang.get("Map", "Please initialize a map context with: %s", "/map init <name>"));
                        return CommandReturn.EXIT;
                    }
                    World world = data.toBukkit().getWorld();
                    File folder = world.getWorldFolder();
                    FileUtil.write(Hub.GSON.toJson(mapData), new File(folder, "config.json"));
                    data.sendMessage(Lang.get("Map", "Wrote to the %s in the world folder: %s", "config.json", folder.getPath()));
                    return CommandReturn.EXIT;
                }

                if (args[0].equalsIgnoreCase("print")) {
                    MapData mapData = this.editor.get(data.getUUID());
                    if (mapData == null) {
                        data.sendMessage(Lang.get("Map", "Please initialize a map context with: %s", "/map init <name>"));
                        return CommandReturn.EXIT;
                    }
                    data.sendMessage(Lang.get("Map", "%s", mapData.toString()));
                    return CommandReturn.EXIT;
                }

            }
            if (args.length == 2) {
                if (args[0].equalsIgnoreCase("points")) {
                    if (args[1].equalsIgnoreCase("add")) {
                        MapData mapData = this.editor.get(data.getUUID());
                        if (mapData == null) {
                            data.sendMessage(Lang.get("Map", "Please initialize a map context with: %s", "/map init <name>"));
                            return CommandReturn.EXIT;
                        }
                        Location location = data.toBukkit().getLocation();
                        MapPoint mapPoint = new MapPoint(location.getBlockX() + 0.5, location.getY(), location.getBlockZ() + 0.5);
                        mapData.getPoints().add(mapPoint);
                        data.sendMessage(Lang.get("Map", "Added map point to %s: %s", mapData.getName(), Lang.location(mapPoint.toLocation(location.getWorld()))));
                        return CommandReturn.EXIT;
                    }
                    if (args[1].equalsIgnoreCase("clear")) {
                        MapData mapData = this.editor.get(data.getUUID());
                        if (mapData == null) {
                            data.sendMessage(Lang.get("Map", "Please initialize a map context with: %s", "/map init <name>"));
                            return CommandReturn.EXIT;
                        }
                        mapData.getPoints().clear();
                        data.sendMessage(Lang.get("Map", "Cleared all the map points from %s.", mapData.getName()));
                        return CommandReturn.EXIT;
                    }
                }
            }
            if (args.length == 3) {
                if (args[0].equalsIgnoreCase("authors")) {
                    if (args[1].equalsIgnoreCase("add")) {
                        MapData mapData = this.editor.get(data.getUUID());
                        if (mapData == null) {
                            data.sendMessage(Lang.get("Map", "Please initialize a map context with: %s", "/map init <name>"));
                            return CommandReturn.EXIT;
                        }
                        mapData.getAuthors().add(args[2]);
                        data.sendMessage(Lang.get("Map", "Added author to %s: %s", mapData.getName(), args[2]));
                        return CommandReturn.EXIT;
                    }
                    if (args[1].equalsIgnoreCase("remove")) {
                        MapData mapData = this.editor.get(data.getUUID());
                        if (mapData == null) {
                            data.sendMessage(Lang.get("Map", "Please initialize a map context with: %s", "/map init <name>"));
                            return CommandReturn.EXIT;
                        }
                        mapData.getAuthors().remove(args[2]);
                        data.sendMessage(Lang.get("Map", "Removed author from %s: %s", mapData.getName(), args[2]));
                        return CommandReturn.EXIT;
                    }
                }
            }
        }
        return CommandReturn.HELP;
    }
}
