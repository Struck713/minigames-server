package com.noah.mg.command.commands.admin;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.game.map.MapDraft;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class MapCommand extends Command {

    private static final String DEFAULT_GROUP = "spawns";
    /** The point groups the games read. */
    private static final List<String> KNOWN_GROUPS = List.of(DEFAULT_GROUP, "zombie", "basic", "center", "legend");

    /** The draft and the world it belongs to: its points mean nothing anywhere else. */
    private record Session(MapDraft draft, UUID world) {}

    private java.util.Map<UUID, Session> editor;

    public MapCommand() {
        super("map", SlimeRank.BUILDER.getPower(), Lang.helpMenu("Map",
                "/map init <name>",
                     "/map name <name>",
                     "/map description <description>",
                     "/map points add [group]",
                     "/map points clear [group]",
                     "/map authors add <name>",
                     "/map authors remove <name>",
                     "/map print",
                     "/map export"));
        this.editor = new HashMap<>();
    }

    @Override
    public CommandReturn execute(SlimePlayer data, String[] args) {
        if (args.length == 0) return CommandReturn.HELP;
        String action = args[0].toLowerCase(Locale.ROOT);
        String rest = StringUtils.join(args, " ", 1, args.length);

        if (action.equals("init")) {
            if (rest.isEmpty()) return CommandReturn.HELP;
            this.init(data, rest);
            return CommandReturn.EXIT;
        }

        if (!List.of("name", "description", "points", "authors", "print", "export").contains(action)) return CommandReturn.HELP;

        Session session = this.editor.get(data.getUUID());
        if (session == null) {
            data.sendMessage(Lang.get("Map", "Please initialize a map context with: %s", "/map init <name>"));
            return CommandReturn.EXIT;
        }
        MapDraft draft = session.draft();
        String mapName = draft.getInformation().getName();

        if (action.equals("name") && !rest.isEmpty()) {
            draft.getInformation().setName(rest);
            data.sendMessage(Lang.get("Map", "Changed %s's name to: %s", mapName, rest));
            return CommandReturn.EXIT;
        }

        if (action.equals("description")) {
            draft.getInformation().setDescription(rest);
            data.sendMessage(Lang.get("Map", "Set %s's description to: %s", mapName, rest));
            return CommandReturn.EXIT;
        }

        if (action.equals("points") && (args.length == 2 || args.length == 3)) {
            String group = args.length == 3 ? args[2].toLowerCase(Locale.ROOT) : null;
            if (args[1].equalsIgnoreCase("add")) {
                this.addPoint(data, session, group == null ? DEFAULT_GROUP : group);
                return CommandReturn.EXIT;
            }
            if (args[1].equalsIgnoreCase("clear")) {
                if (group == null) {
                    draft.getMap().clearPoints();
                    data.sendMessage(Lang.get("Map", "Cleared all the map points from %s.", mapName));
                } else {
                    draft.getMap().clearPoints(group);
                    data.sendMessage(Lang.get("Map", "Cleared the %s points from %s.", group, mapName));
                }
                return CommandReturn.EXIT;
            }
        }

        if (action.equals("authors") && args.length == 3) {
            if (args[1].equalsIgnoreCase("add")) {
                draft.getInformation().addAuthor(args[2]);
                data.sendMessage(Lang.get("Map", "Added author to %s: %s", mapName, args[2]));
                return CommandReturn.EXIT;
            }
            if (args[1].equalsIgnoreCase("remove")) {
                draft.getInformation().removeAuthor(args[2]);
                data.sendMessage(Lang.get("Map", "Removed author from %s: %s", mapName, args[2]));
                return CommandReturn.EXIT;
            }
        }

        if (action.equals("print") && args.length == 1) {
            data.sendMessage(Lang.get("Map", "%s by %s: %s", mapName, draft.getInformation().listAuthors(), draft.getInformation().getDescription()));
            for (String group : draft.getMap().getPointGroups()) {
                data.sendMessage(Lang.get("Map", "%s: %s", group, Lang.number(draft.getMap().getPoints(group).size(), "point")));
            }
            return CommandReturn.EXIT;
        }

        if (action.equals("export") && args.length == 1) {
            this.export(data, session);
            return CommandReturn.EXIT;
        }

        return CommandReturn.HELP;
    }

    @Override
    public List<String> tabComplete(SlimePlayer data, String[] args) {
        Session session = this.editor.get(data.getUUID());
        if (session == null) return completions(args, Set.of(), List.of());

        List<String> authors = session.draft().getInformation().getAuthors();
        return completions(args, session.draft().getMap().getPointGroups(), authors == null ? List.of() : authors);
    }

    static List<String> completions(String[] args, Collection<String> groups, Collection<String> authors) {
        Collection<String> options = List.of();
        if (args.length == 1) {
            options = List.of("init", "name", "description", "points", "authors", "print", "export");
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("points")) options = List.of("add", "clear");
            if (args[0].equalsIgnoreCase("authors")) options = List.of("add", "remove");
        } else if (args.length == 3) {
            if (args[0].equalsIgnoreCase("points")) {
                Set<String> all = new LinkedHashSet<>(KNOWN_GROUPS);
                all.addAll(groups);
                options = all;
            }
            if (args[0].equalsIgnoreCase("authors") && args[1].equalsIgnoreCase("remove")) options = authors;
        }

        if (args.length == 0) return List.of();
        String typed = args[args.length - 1].toLowerCase(Locale.ROOT);
        return options.stream().filter(option -> option.toLowerCase(Locale.ROOT).startsWith(typed)).toList();
    }

    private void init(SlimePlayer data, String name) {
        World world = data.toBukkit().getWorld();
        try {
            this.editor.put(data.getUUID(), new Session(MapDraft.open(world.getWorldFolder(), name), world.getUID()));
        } catch (IOException e) {
            data.sendMessage(Lang.wrong("Map", "Could not read this world's map files: %s", e.getMessage()));
            return;
        }
        data.sendMessage(Lang.get("Map", "Initialized map context for %s!", name));
    }

    private void addPoint(SlimePlayer data, Session session, String group) {
        Location location = data.toBukkit().getLocation();
        if (!this.isInSessionWorld(data, session)) return;

        location.setX(location.getBlockX() + 0.5);
        location.setZ(location.getBlockZ() + 0.5);
        session.draft().getMap().addPoint(group, MapPoint.fromLocation(location));
        data.sendMessage(Lang.get("Map", "Added a %s point to %s: %s", group, session.draft().getInformation().getName(), Lang.location(location)));
    }

    private void export(SlimePlayer data, Session session) {
        if (!this.isInSessionWorld(data, session)) return;
        if (session.draft().getInformation().getDescription().isBlank()) {
            data.sendMessage(Lang.wrong("Map", "The map needs a description first: %s", "/map description <description>"));
            return;
        }

        File folder = data.toBukkit().getWorld().getWorldFolder();
        try {
            session.draft().save(folder);
        } catch (IOException e) {
            data.sendMessage(Lang.wrong("Map", "Could not write the map files: %s", e.getMessage()));
            return;
        }
        data.sendMessage(Lang.get("Map", "Wrote %s and %s in the world folder: %s", "config.json", "data.json", folder.getPath()));
    }

    private boolean isInSessionWorld(SlimePlayer data, Session session) {
        if (data.toBukkit().getWorld().getUID().equals(session.world())) return true;
        data.sendMessage(Lang.wrong("Map", "Go back to the world you ran %s in.", "/map init"));
        return false;
    }

}
