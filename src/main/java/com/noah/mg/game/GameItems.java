package com.noah.mg.game;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.mode.blockhunt.BlockHunt;
import com.noah.mg.game.mode.hungergames.HungerGames;
import com.noah.mg.game.mode.iceball.IceBall;
import com.noah.mg.game.mode.murdermystery.MurderMystery;
import com.noah.mg.game.mode.tnttag.TNTTag;
import com.noah.mg.game.mode.zombiesurvival.ZombieSurvival;
import com.noah.mg.player.SlimeRank;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.logging.Level;
import java.util.logging.Logger;

@Getter
public enum GameItems {

    TNTTAG(TNTTag.class, "TNT Tag", "Tag", "Blow up your friends in this fast paced game of tag!", Material.TNT),
    ZOMBIE_SURVIVAL(ZombieSurvival.class, "Zombie Survival", "Survival", "You vs 50 waves of zombies. Do you think you can survive?", Material.ZOMBIE_HEAD),
    //DOGFIGHT(Dogfight.class, "Dogfight", "Combat", "This game will make you feel like Tom Cruise.", Material.ELYTRA),
    HUNGER_GAMES(HungerGames.class, "Hunger Games", "Combat", "Our take on the Minecraft classic.", Material.DIAMOND_AXE),
    //BOAT_RACE(BoatRace.class, "Boat Race", "Race", "Think of any racing game you've ever played. Now make it 10x harder. That's this game.", Material.OAK_BOAT),
    MURDER_MYSTERY(MurderMystery.class, "Murder Mystery", "Mystery", "This is our take on a classic game. Solve the murder mystery before it's too late!", Material.IRON_SWORD),
    ICE_BALL(IceBall.class, "Ice Ball", "Spleef", "Bows shooting snowballs! We're just going to act like that's normal.", Material.BOW),
    BLOCK_HUNT(BlockHunt.class, "Block Hunt", "Hide and Seek", "Disguise yourself as a block and blend in, or sniff out the blocks that are players!", Material.BOOKSHELF);
    //MICRO_ARCADE(MicroArcade.class, "Micro Arcade", "Arcade", "The mini-mini-games! Players play \"micro\"-games to collect points. The person with the most points at the end wins!", Material.COMMAND_BLOCK_MINECART),
    //INTO_THE_DARKNESS(IntoTheDarkness.class, "Into The Darkness", "Horror", "Our first adventure story game: Something evil is lurking. Will you be able to stop it?", Material.SCULK_CATALYST);

    private Class<? extends Game> clazz;
    private String name;
    private String category;
    private String description;
    private Material material;

    GameItems(Class<? extends Game> clazz, String name, String category, String description, Material material) {
        this.clazz = clazz;
        this.name = name;
        this.category = category;
        this.description = description;
        this.material = material;
    }

    public ItemStack getItem(final GameManager handler) {
        GameLobbyCollection lobbies = handler.findAll(this);
        String description = Lang.separate(this.description, 30, "\n" + ChatColor.GRAY);
        final ItemBuilder ib = new ItemBuilder(this.material)
                .name(ServerConstants.PRIMARY_COLOR + this.name)
                .lore((lobbies.isBoosted() ? Lang.DOUBLE_COINS : ChatColor.DARK_GRAY + this.category),
                        " ",
                        ChatColor.GRAY + description,
                        " ",
                        ChatColor.GRAY + "There are " + ServerConstants.PRIMARY_COLOR + lobbies.size() + ChatColor.GRAY + " lobbies available.",
                        ServerConstants.PRIMARY_COLOR + "Click to select a lobby."
                ).flags(ItemFlag.HIDE_ATTRIBUTES);
        return ib.build();
    }

    public ItemStack getLobbyItem(GameManager handler, int lobbySerial) {
        GameLobbyCollection lobbies = handler.findAll(this);
        if (lobbySerial >= lobbies.size()) return null;
        final GameLobby gameLobby = lobbies.get(lobbySerial);
        final Game game = gameLobby.getGame();
        final int playersAmount = gameLobby.getGame().getPlayers().size();
        final ItemBuilder ib = new ItemBuilder(this.material)
                .name(ServerConstants.PRIMARY_COLOR + this.name + ChatColor.GRAY + " (#" + gameLobby.getId() + ")");

        SlimeRank required = game.getRequiredRank();
        if (required == SlimeRank.MEMBER) {
            ib.lore((lobbies.isBoosted() ? Lang.DOUBLE_COINS : ChatColor.DARK_GRAY + this.category),
                    " ",
                    ChatColor.GRAY + this.getInfo(game),
                    " ",
                    ChatColor.GRAY + "There are " + ServerConstants.PRIMARY_COLOR + playersAmount + " players" + ChatColor.GRAY + " in this lobby.",
                    ServerConstants.PRIMARY_COLOR + "Click to select this lobby."
            ).flags(ItemFlag.HIDE_ATTRIBUTES);
        } else {
            ib.lore((lobbies.isBoosted() ? Lang.DOUBLE_COINS : ChatColor.DARK_GRAY + this.category),
                    " ",
                    ChatColor.GRAY + this.getInfo(game),
                    " ",
                    ChatColor.GRAY + "You must have " + required.getPrefix() + ChatColor.RESET + ChatColor.GRAY + " or higher to join this lobby.",
                    " ",
                    ChatColor.GRAY + "There are " + ServerConstants.PRIMARY_COLOR + playersAmount + " players" + ChatColor.GRAY + " in this lobby.",
                    ServerConstants.PRIMARY_COLOR + "Click to select this lobby."
            ).flags(ItemFlag.HIDE_ATTRIBUTES);
        }

        return ib.build();
    }

    public String getInfo(Game game) {
        final Game.State state = game.getState();
        switch (state) {
            case STARTED:
            case PRE_STARTED: return "This game has already " + ServerConstants.PRIMARY_COLOR + "started" + ChatColor.GRAY + ".";
            case LOBBY: {
                int players = game.getPlayers().size();
                if (players < game.getMinPlayers()) return "Waiting for players...";
                return "Starting in " + ServerConstants.PRIMARY_COLOR + game.getLobby().getTime() + ChatColor.GRAY + " seconds.";
            }
            case ENDED: return "This game is " + ServerConstants.PRIMARY_COLOR + "ending" + ChatColor.GRAY + ".";
            default: return "This lobby is " + ChatColor.RED + "inactive" + ChatColor.GRAY + ".";

        }
    }

    public Game newInstance() {
        try {
            return this.clazz.newInstance();
        } catch (InstantiationException | IllegalAccessException e) {
            Logger.getLogger("GameItems").log(Level.SEVERE, "Failed to initialize game: " + this.clazz.getName(), e);
            return null;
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
        GameItems[] gameItems = GameItems.values();
        for (int i = 0; i < gameItems.length; i++) {
            if (i != 0 && i % 3 == 0) builder.append("\n");
            builder.append(ServerConstants.PRIMARY_COLOR + gameItems[i].getName() + ChatColor.GRAY + ", ");
        }
        return builder.substring(0, builder.length() - 2);
    }

    public static List<String> asList() {
        return Arrays.stream(GameItems.values()).map(GameItems::getName).collect(Collectors.toList());
    }

    public static void all(Consumer<GameItems> itemsConsumer) {
        for (GameItems item : GameItems.values()) itemsConsumer.accept(item);
    }

}
