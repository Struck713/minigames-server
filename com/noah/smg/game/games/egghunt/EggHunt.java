package com.noah.smg.game.games.egghunt;

import com.noah.smg.game.Game;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.player.ConnectedPlayer;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.util.Lang;
import com.noah.smg.util.RandomUtil;
import com.noah.smg.util.SoundUtil;
import com.noah.smg.util.TitleUtil;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Skull;
import org.bukkit.entity.Player;

import java.util.*;

public class EggHunt extends Game {

    public EggHunt(PlayerManager playerManager) {
        this.setName("Egg Hunt");
        this.setShortName("EH");
        this.setMinPlayers(2);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(120);
        this.setGameScoreboard(new EggHuntScoreboard(this, playerManager));
    }

    @Override
    public void load() {

    }

    private java.util.Map<UUID, Integer> foundEggs;
    private int prespawn;
    private int randomize;

    @Override
    public void start() {
        for (ConnectedPlayer player : this.getAlive()) {
            Location location = randomMapLocation();
            player.getPlayer().teleport(location);
        }
        this.prespawn = 10;
        this.randomize = 20;
        this.eggs = new ArrayList<>();
        this.foundEggs = new HashMap<>();
        this.sendGameMessage("The eggs will spawn in " + ChatColor.WHITE + "10 seconds" + ChatColor.GRAY + ".");
    }

    @Override
    public void update() {
        if (this.prespawn >= 0) {
            this.prespawn--;
            if (this.prespawn == 0) {
                this.randomizeEggs();
            }
            return;
        }

        updateHighestScore();
        for (ConnectedPlayer player : getAlive()) {
            int eggs = foundEggs.getOrDefault(player.getUUID(), 0);
            TitleUtil.sendActionBar(player.getPlayer(),
                    "You have found " + ChatColor.YELLOW + eggs + " eggs" + ChatColor.WHITE + ".");
        }

        randomize--;
        if (this.randomize <= 0) {
            randomizeEggs();
            this.randomize = 20;
        }

    }

    @Override
    public void stop() {
        eggs.clear();
        foundEggs.clear();
    }

    @Override
    public boolean playerInteractAtBlock(Player player, Block block) {
        if (block.getType() == Material.PLAYER_HEAD) {
            Skull skull = (Skull)block.getState();
            OfflinePlayer offlinePlayer = skull.getOwningPlayer();
            if (offlinePlayer == null) {
                return false;
            }
            UUID currentUUID = player.getUniqueId();
            UUID uuid = skull.getOwningPlayer().getUniqueId();

            if (!currentUUID.equals(uuid)) {
                return false;
            }

            int current = foundEggs.getOrDefault(currentUUID, 0);
            foundEggs.put(uuid, ++current);

            player.sendMessage(
                    Lang.get("Egg Hunt", "You collected an egg, you now have " + ChatColor.WHITE + current + ChatColor.GRAY + "."));
            SoundUtil.send(player, Sound.ENTITY_CHICKEN_EGG, 1f, 1f);


            setBlock(block, Material.AIR);
            eggs.remove(block);

            createEgg(player);

        }
        return true;
    }

    private List<Block> eggs;

    public void randomizeEggs() {
        for (Block block : eggs) {
            setBlock(block.getLocation(), Material.AIR);
        }

        for (ConnectedPlayer player : getAlive()) {
            for (int i = 0; i<5; i++) {
                createEgg(player.getPlayer());
            }
        }

        this.sendGameMessage("The eggs have been randomized.");
    }

    public BlockState setBlock(Location location, Material material) {
        Block block = location.getBlock();
        block.setType(material);
        BlockState state = block.getState();
        state.update(true);
        return state;
    }

    public BlockState setBlock(Block block, Material material) {
        return setBlock(block.getLocation(), material);
    }

    public void createEgg(Player player) {
        Location location = randomMapLocation();

        if (!(location.getBlock().getType() == Material.AIR)) {
            createEgg(player);
            return;
        }

        BlockState state = setBlock(location, Material.PLAYER_HEAD);
        Skull skull = (Skull)state;
        skull.setOwningPlayer(player);
        skull.update(true);

        eggs.add(state.getBlock());
    }

    public Location randomMapLocation() {
        Map map = this.getSelectedMap();

        ArrayList<MapPoint> filePoints = map.getPoints();
        MapPoint a = filePoints.get(0);
        MapPoint b = filePoints.get(1);

        MapPoint rand = RandomUtil.randomPoint(a, b);
        World world = map.getWorld();

        Location location = rand.toLocation(world);
        location.setY(a.getY());

        return location;
    }

    private UUID highestScorer;

    public void updateHighestScore() {
        TreeMap<UUID, Integer> sorted = new TreeMap<>(foundEggs);
        if (sorted.isEmpty() || sorted.size() <= 0) {
            this.highestScorer = null;
            return;
        }
        List<java.util.Map.Entry<UUID, Integer>> sortedList = new ArrayList<>(sorted.entrySet());
        Collections.sort(sortedList, Comparator.comparing(java.util.Map.Entry::getValue));

        this.highestScorer = sortedList.get(sortedList.size() - 1).getKey();
    }

    @Override
    public UUID getWinner() {
        return highestScorer;
    }

    public UUID getHighestScorer() {
        return highestScorer;
    }

    public java.util.Map<UUID, Integer> getFoundEggs() {
        return foundEggs;
    }

    public int getPrespawn() {
        return prespawn;
    }

    public int getRandomize() {
        return randomize;
    }
}
