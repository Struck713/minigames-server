package com.noah.mg.game.games.boatrace;

import com.noah.mg.game.Game;
import com.noah.mg.game.games.boatrace.kits.BoatKit;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.Lang;
import com.noah.mg.util.TimeUtil;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.player.TitleUtil;
import com.noah.mg.util.world.Cuboid;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

public class BoatRace extends Game {

    private java.util.Map<PlayerData, LapData> laps;
    private List<Cuboid> states;
    private List<String> topPlayers;

    private int maxWinners;

    @AllArgsConstructor
    @Data
    private static class LapData {

        private int lap;
        private int lapState;
        private int lastLapTime;

        public String display(int lapTime) {
            return ChatColor.GREEN + "Lap " + this.lap + " of 3" + ChatColor.GRAY + " | " + ChatColor.WHITE + TimeUtil.formatHHMM(lapTime - this.lastLapTime);
        }

        public Pair<PlayerData, Integer> score(List<Cuboid> states, PlayerData player) {
            Location location = player.toBukkit().getLocation();
            Cuboid region = states.get(this.lapState);
            return Pair.of(player, ((int)Math.pow(lap, lap) * ((lapState + 1) * 120)) + (int)location.distance(region.getMidpoint()));
        }

    }

    @Override
    public void load() {
        this.setName("Boat Race");
        this.setShortName("BR");
        this.setInformation(
                "Lap the course " + ChatColor.GRAY + "3 times" + ChatColor.RESET + " to win!",
                "Hit " + ChatColor.GRAY + "pressure plates" + ChatColor.RESET + " to get a jump boost!"
        );

        this.setMinPlayers(1);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(600);
        this.setGameScoreboard(new BoatRaceScoreboard(this, this.getPlayerManager()));

        this.setKitManager(new KitManager(
                this,
                new BoatKit(Boat.Type.OAK, Material.OAK_BOAT, "Oak Boat", "Beats walking..", 0),
                new BoatKit(Boat.Type.JUNGLE, Material.JUNGLE_BOAT, "Jungle Boat", "Monkey certified!", 2500),
                new BoatKit(Boat.Type.MANGROVE, Material.MANGROVE_BOAT, "Mangrove Boat", "What the hell even is Mangrove?", 5000),
                new BoatKit(Boat.Type.BAMBOO, Material.BAMBOO_BLOCK, "Bamboo Boat", "This can't be real.", 10000)
        ));
    }

    @Override
    public void start() {
        Map map = this.getSelectedMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = map.getPoints();

        this.states = new ArrayList<>();
        this.laps = new HashMap<>();
        this.tick = 0;
        this.topPlayers = Arrays.asList("None", "None", "None");

        // generate states
        for (int i = 0; i < filePoints.size(); i += 2) {
            MapPoint a = filePoints.get(i);
            MapPoint b = filePoints.get(i + 1);
            this.states.add(new Cuboid(a.toLocation(world), b.toLocation(world)));
        }

        Cuboid region = this.states.get(0);
        for (PlayerData player : this.getAlive()) {
            player.teleport(region.getRandom());
            this.laps.put(player, new LapData(1, 0, 0));
        }

        // clear winner!
        this.setWinners(new ArrayList<>());
        this.maxWinners = Math.min(this.getAlive().size(), 3);
    }

    private final List<String> titles = Arrays.asList(ChatColor.RED + "On your marks..", ChatColor.YELLOW + "Get set..", ChatColor.GREEN + "GO!");

    @Override
    public void preUpdate() {
        for (PlayerData player : this.getAlive()) this.spawnBoat(player.toBukkit());
    }

    private boolean freeze = true;
    private int countdownIndex = 0;
    private int tick;

    @Override
    public void update() {
        if (this.freeze) {
            this.getAlive().forEach(data -> {
                Player bukkitPlayer = data.toBukkit();
                TitleUtil.sendTitle(bukkitPlayer, this.titles.get(this.countdownIndex), "");
                SoundUtil.send(bukkitPlayer, Sound.BLOCK_NOTE_BLOCK_PLING, this.countdownIndex / 3f, 1);
            });
            this.countdownIndex++;
            if (this.countdownIndex >= this.titles.size()) this.freeze = false;
            return;
        }

        this.recalculateTopPlayers();
        this.getAlive().forEach(data -> TitleUtil.sendActionBar(
                data.toBukkit(),
                this.laps.get(data).display(this.tick)
        ));

        this.tick++;
        if (this.getWinners().size() < this.maxWinners) return;
        setState(State.ENDED);
    }

    @Override
    public void leave(PlayerData data) {
       this.laps.remove(data);
    }

    @Override
    public boolean playerMove(PlayerData playerData) {
        Player player = playerData.toBukkit();
        Entity vehicle = player.getVehicle();
        if (!(vehicle instanceof Boat boat)) return super.playerMove(playerData);

        Location location = player.getLocation();
        LapData data = this.laps.get(playerData);

        if (this.freeze) {
            boat.setVelocity(boat.getVelocity().multiply(-1));
            return false;
        }

        int lapState = data.getLapState();
        if (location.getY() <= 30) {
            Cuboid region = this.states.get(lapState);
            Location returnLocation = region.getRandom();

            boat.removePassenger(player);
            player.teleport(returnLocation);
            boat.remove();

            this.spawnBoat(player);
            return false;
        }

        int nextLapState = lapState + 1;
        if (nextLapState >= this.states.size()) nextLapState = 0;
        Cuboid region = this.states.get(nextLapState);
        if (region.containsLocation(location)) {
            if (nextLapState == 0) {
                int lap = data.getLap() + 1;
                if (lap == 4) {
                    // finished!
                    this.getWinners().add(playerData);
                    this.kill(playerData, null);
                    boat.remove();

                    return false;
                }
                data.setLastLapTime(this.tick);
                data.setLap(lap);
            }
            data.setLapState(nextLapState);
        }

        return false;
    }

    @Override
    public boolean playerDamage(PlayerData playerData, PlayerData attacker) {
        return true;
    }

    @Override
    public boolean playerInteractAtBlock(PlayerData playerData, Block block) {
        Material material = block.getType();
        if (material != Material.WARPED_PRESSURE_PLATE) return false;

        Player player = playerData.toBukkit();
        Entity vehicle = player.getVehicle();
        if (!(vehicle instanceof Boat boat)) return true;

        boat.setVelocity(boat.getVelocity().setY(.95));
        return false;
    }

    @Override
    public boolean vehicleExit(PlayerData playerData) {
        if (!this.getAlive().contains(playerData)) return false;
        TitleUtil.sendActionBar(playerData.toBukkit(), ChatColor.RED + "You cannot leave the boat!");
        return true;
    }

    @Override
    public void stop() {
        this.getPlayers().forEach(data -> {
            Player bukkitPlayer = data.toBukkit();
            Entity vehicle = bukkitPlayer.getVehicle();
            if (!(vehicle instanceof Boat boat)) return;

            boat.removePassenger(bukkitPlayer);
            boat.remove();
        });

        this.freeze = true;
        this.countdownIndex = 0;
        this.topPlayers = null;
        this.laps = null;
        this.states = null;
    }

    public List<String> getTopPlayers() {
        return this.topPlayers;
    }

    private void spawnBoat(Player player) {
        World world = this.getSelectedMap().getWorld();
        Location location = player.getLocation();

        PlayerData playerData = this.getPlayerManager().getByPlayer(player);
        final KitManager kitManager = this.getKitManager();
        BoatKit kit = (BoatKit) kitManager.get(playerData);

        Boat boat = world.spawn(location, Boat.class);
        boat.setBoatType(kit.getBoatType());
        boat.setInvulnerable(true);
        boat.setGlowing(true);
        boat.addPassenger(player);
    }

    private void recalculateTopPlayers() {
        java.util.Map<PlayerData, LapData> scores = new HashMap<>(this.laps);
        this.topPlayers = scores.entrySet()
                .stream()
                .map(entry -> entry.getValue().score(this.states, entry.getKey()))
                .sorted(Comparator.comparingInt(Pair::getRight))
                .limit(3)
                .map(java.util.Map.Entry::getKey)
                .map(PlayerData::getName)
                .collect(Collectors.toList());
    }


}
