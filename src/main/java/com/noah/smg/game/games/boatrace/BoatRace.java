package com.noah.smg.game.games.boatrace;

import com.noah.smg.game.Game;
import com.noah.smg.game.games.boatrace.kits.BoatKit;
import com.noah.smg.game.kit.Kit;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.player.PlayerManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.ServerConstants;
import com.noah.smg.util.player.SoundUtil;
import com.noah.smg.util.player.TitleUtil;
import com.noah.smg.util.world.Cuboid;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public class BoatRace extends Game {

    private PlayerManager playerManager;
    private java.util.Map<UUID, Integer> lapStates;
    private List<Cuboid> states;
    private java.util.Map<UUID, Integer> laps;
    private List<String> topPlayers;

    public BoatRace(PlayerManager playerManager) {
        this.playerManager = playerManager;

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
        this.setGameScoreboard(new BoatRaceScoreboard(this, this.playerManager));

        this.setKitManager(new KitManager(
                this,
                new BoatKit(Boat.Type.OAK, Material.OAK_BOAT, "Oak Boat", "Beats walking..", 0),
                new BoatKit(Boat.Type.JUNGLE, Material.JUNGLE_BOAT, "Jungle Boat", "Monkey certified!", 2500),
                new BoatKit(Boat.Type.MANGROVE, Material.MANGROVE_BOAT, "Mangrove Boat", "What the hell even is Mangrove?", 5000),
                new BoatKit(Boat.Type.BAMBOO, Material.BAMBOO_BLOCK, "Bamboo Boat", "This can't be real.", 10000)
        ));
    }

    @Override
    public void load() {}

    @Override
    public void start() {
        Map map = this.getSelectedMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = map.getData().getPoints();

        this.states = new ArrayList<>();
        this.laps = new HashMap<>();
        this.lapStates = new HashMap<>();
        this.topPlayers = Arrays.asList("None", "None", "None");

        // generate states
        for (int i = 0; i < filePoints.size(); i += 2) {
            MapPoint a = filePoints.get(i);
            MapPoint b = filePoints.get(i + 1);
            this.states.add(new Cuboid(a.toLocation(world), b.toLocation(world)));
        }

        Cuboid region = this.states.get(0);
        for (PlayerData player : this.getAlive()) {
            Location location = region.getRandom();
            player.toBukkit().teleport(location);

            UUID uuid = player.getUUID();
            this.laps.put(uuid, 1);
            this.lapStates.put(uuid, 0);
        }

        // clear winner!
        setWinner(null);
    }

    private List<String> titles = Arrays.asList(ChatColor.RED + "On your marks..", ChatColor.YELLOW + "Get set..", ChatColor.GREEN + "GO!");

    @Override
    public void preUpdate() {
        for (PlayerData player : this.getAlive()) this.spawnBoat(player.toBukkit());
    }

    private boolean freeze = true;
    private int countdownIndex = 0;

    @Override
    public void update() {
        if (this.freeze) {
            this.getAlive().forEach(data -> {
                Player bukkitPlayer = data.toBukkit();
                TitleUtil.sendTitle(bukkitPlayer, this.titles.get(this.countdownIndex), "");
                SoundUtil.send(bukkitPlayer, Sound.BLOCK_NOTE_BLOCK_PLING, this.countdownIndex / 3, 1);
            });
            this.countdownIndex++;
            if (this.countdownIndex >= this.titles.size()) this.freeze = false;
            return;
        }

        this.recalculateTopPlayers();
        this.getAlive().forEach(data -> TitleUtil.sendActionBar(
                data.toBukkit(),
                ServerConstants.PRIMARY_COLOR + "You are currently on " + ChatColor.WHITE + "Lap " + this.laps.getOrDefault(data.getUUID(), 1)
        ));

        if (this.getWinner() == null) return;
        setState(State.ENDED);
    }

    @Override
    public boolean playerMove(PlayerData playerData) {
        Player player = playerData.toBukkit();
        Entity vehicle = player.getVehicle();
        if (vehicle == null || !(vehicle instanceof Boat)) return super.playerMove(playerData);

        Boat boat = (Boat) vehicle;
        Location location = player.getLocation();
        UUID uuid = playerData.getUUID();

        if (this.freeze) {
            boat.setVelocity(boat.getVelocity().multiply(-1));
            return false;
        }

        int lapState = this.lapStates.getOrDefault(uuid, 0);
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
                int lap = this.laps.getOrDefault(uuid, 1) + 1;
                if (lap == 4) this.setWinner(playerData);
                this.laps.put(uuid, lap);
            }
            this.lapStates.put(uuid, nextLapState);
        }

        //boat.setRotation(location.getPitch(), );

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
        if (vehicle == null || !(vehicle instanceof Boat)) return true;

        Boat boat = (Boat) vehicle;
        boat.setVelocity(boat.getVelocity().setY(.95));
        return false;
    }

    @Override
    public boolean vehicleExit(PlayerData playerData) {
        TitleUtil.sendActionBar(playerData.toBukkit(), ChatColor.RED + "You cannot leave the boat!");
        return true;
    }

    @Override
    public void stop() {
        this.getPlayers().forEach(data -> {
            Player bukkitPlayer = data.toBukkit();
            Entity vehicle = bukkitPlayer.getVehicle();
            if (vehicle == null || !(vehicle instanceof Boat)) return;

            Boat boat = (Boat) vehicle;
            boat.removePassenger(bukkitPlayer);
            boat.remove();
        });

        this.freeze = true;
        this.countdownIndex = 0;
        this.topPlayers.clear();
        this.topPlayers = null;
        this.laps.clear();
        this.laps = null;
        this.states.clear();
        this.states = null;
        this.lapStates.clear();
        this.lapStates = null;
    }

    public List<String> getTopPlayers() {
        return this.topPlayers;
    }

    private void spawnBoat(Player player) {
        World world = this.getSelectedMap().getWorld();
        Location location = player.getLocation();

        PlayerData playerData = this.playerManager.getByPlayer(player);
        final KitManager kitManager = this.getKitManager();
        BoatKit kit = (BoatKit) kitManager.get(playerData);

        Boat boat = world.spawn(location, Boat.class);
        boat.setBoatType(kit.getBoatType());
        boat.setInvulnerable(true);
        boat.setGlowing(true);
        boat.addPassenger(player);
    }

    private void recalculateTopPlayers() {
        java.util.Map<UUID, Integer> scores = new HashMap<>(this.laps);
        this.topPlayers = scores.entrySet()
                .stream()
                .map(this::score)
                .sorted(java.util.Map.Entry.<UUID, Integer>comparingByValue().reversed())
                .limit(3)
                .map(java.util.Map.Entry::getKey)
                .map(uuid -> this.playerManager.getByUUID(uuid))
                .map(PlayerData::getName)
                .collect(Collectors.toList());
    }

    private java.util.Map.Entry<UUID, Integer> score(java.util.Map.Entry<UUID, Integer> entry) {
        UUID uuid = entry.getKey();
        int lap = entry.getValue();
        Player player = Bukkit.getPlayer(uuid);
        Location location = player.getLocation();
        int lapState = this.lapStates.getOrDefault(uuid, 0);
        Cuboid region = this.states.get(lapState);
        entry.setValue(((int)Math.pow(lap, lap) * ((lapState + 1) * 120)) + (int)location.distance(region.getMidpoint()));
        return entry;
    }


}
