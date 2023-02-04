package com.noah.smg.hub;

import com.noah.smg.game.Game;
import com.noah.smg.game.GameManager;
import com.noah.smg.game.GameLobby;
import com.noah.smg.util.Lang;
import com.noah.smg.ServerConstants;
import com.noah.smg.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum GameItems {
    TNTTAG("TNT Tag", "Tag", "Blow up your friends in this fast paced game of tag!", Material.TNT),
    //MAZE_RUNNER("Maze Runner", "Puzzle", "Can you solve the maze in enough time? Find out in this new game mode!", Material.STONE_BRICKS),
    //EGG_HUNT("Egg Hunt", "Puzzle", "Be the king of the crop with this egg-celent game. Find eggs as fast as you can!", Material.EGG),
    ZOMBIE_SURVIVAL("Zombie Survival", "Survival", "You vs 50 waves of zombies. Do you think you can survive?", Material.ZOMBIE_HEAD),
    DOGFIGHT("Dogfight", "Combat", "This game will make you feel like Tom Cruise.", Material.ELYTRA),
    BOAT_RACE("Boat Race", "Race", "This sounds like a bad idea.", Material.OAK_BOAT);


    private String name;
    private String category;
    private String description;
    private Material material;

    GameItems(String name, String category, String description, Material material) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.material = material;
    }

    public String getName() {
        return this.name;
    }

    public String getCategory() {
        return this.category;
    }

    public String getDescription() {
        return this.description;
    }

    public Material getMaterial() {
        return this.material;
    }

    public ItemStack getItem(final GameManager handler) {
        final List<GameLobby> lobbies = handler.search(this.name);
        String description = Lang.separate(this.description, 30, "\n" + ChatColor.GRAY);
        final ItemBuilder ib = new ItemBuilder(this.material)
                .name(ServerConstants.PRIMARY_COLOR + this.name)
                .lore(ChatColor.DARK_GRAY + this.category,
                        " ",
                        ChatColor.GRAY + description,
                        " ",
                        ChatColor.GRAY + "There are " + ServerConstants.PRIMARY_COLOR + lobbies.size() + ChatColor.GRAY + " lobbies available.",
                        ServerConstants.PRIMARY_COLOR + "Click to select a lobby."
                ).flags(ItemFlag.HIDE_ATTRIBUTES);
        lobbies.clear();
        return ib.build();
    }

    public ItemStack getLobbyItem(GameManager handler, int lobbySerial) {
        final List<GameLobby> lobbies = handler.search(this.name);
        if (lobbySerial >= lobbies.size()) return null;
        final GameLobby gameLobby = lobbies.get(lobbySerial);
        final int playersAmount = gameLobby.getGame().getPlayers().size();
        final ItemBuilder ib = new ItemBuilder(this.material)
                .name(ServerConstants.PRIMARY_COLOR + this.name + ChatColor.GRAY + " (#" + gameLobby.getId() + ")")
                .lore(ChatColor.DARK_GRAY + this.category,
                        " ",
                        ChatColor.GRAY + this.getInfo(gameLobby),
                        " ",
                        ChatColor.GRAY + "There are " + ServerConstants.PRIMARY_COLOR + playersAmount + " players" + ChatColor.GRAY + " in this lobby.",
                        ServerConstants.PRIMARY_COLOR + "Click to select this lobby."
                ).flags(ItemFlag.HIDE_ATTRIBUTES);
        lobbies.clear();

        return ib.build();
    }

    public String getInfo(GameLobby gameLobby) {
        final Game game = gameLobby.getGame();
        final Game.State state = game.getState();
        switch (state) {
            case STARTED:
            case PRESTARTED: return "This game has already " + ServerConstants.PRIMARY_COLOR + "started" + ChatColor.GRAY + ".";
            case LOBBY: {
                int players = game.getPlayers().size();
                if (players < game.getMinPlayers()) return "Waiting for players...";
                return "Starting in " + ServerConstants.PRIMARY_COLOR + game.getLobbyTime() + ChatColor.GRAY + " seconds.";
            }
            case ENDED: return "This game is " + ServerConstants.PRIMARY_COLOR + "ending" + ChatColor.GRAY + ".";
            default: return "This lobby is " + ChatColor.RED + "inactive" + ChatColor.GRAY + ".";

        }
    }

    public static GameItems from(String name) {
        return Arrays.stream(GameItems.values())
                .filter(item -> item.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public static String listNames() {
        StringBuilder builder = new StringBuilder();
        GameItems.asList().forEach(name -> builder.append(ServerConstants.PRIMARY_COLOR + name + ChatColor.GRAY + ", "));
        return builder.substring(0, builder.length() - 2);
    }

    public static List<String> asList() {
        return Arrays.stream(GameItems.values()).map(GameItems::getName).collect(Collectors.toList());
    }


}
