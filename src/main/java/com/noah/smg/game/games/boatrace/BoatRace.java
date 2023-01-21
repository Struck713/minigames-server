package com.noah.smg.game.games.boatrace;

import com.noah.smg.game.Game;
import com.noah.smg.game.GameState;
import com.noah.smg.game.games.boatrace.kits.DefaultKit;
import com.noah.smg.game.kit.KitManager;
import com.noah.smg.game.map.Map;
import com.noah.smg.game.map.MapPoint;
import com.noah.smg.player.PlayerDataManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.player.TitleUtil;
import com.noah.smg.util.world.Cuboid;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class BoatRace extends Game {

    private PlayerDataManager playerManager;
    private java.util.Map<UUID, Integer> lapStates;
    private List<Cuboid> states;
    private java.util.Map<UUID, Integer> laps;

    public BoatRace(PlayerDataManager playerManager) {
        this.playerManager = playerManager;

        this.setName("Boat Race");
        this.setShortName("BR");
        this.setMinPlayers(1);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(300);
        this.setGameScoreboard(new BoatRaceScoreboard(this, this.playerManager));

        this.setKitManager(new KitManager(
                this,
                new DefaultKit()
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
    }

    public static final int LAPS = 4;

    private boolean spawnBoats;

    @Override
    public void update() {

        if (!this.spawnBoats) {
            World world = this.getSelectedMap().getWorld();
            for (PlayerData player : this.getAlive()) {
                Player bukkitPlayer = player.toBukkit();
                Location location = bukkitPlayer.getLocation();

                Boat boat = world.spawn(location, Boat.class);
                boat.setInvulnerable(true);
                boat.setGlowing(true);
                boat.addPassenger(bukkitPlayer);
            }
            this.spawnBoats = true;
        }

        if (!this.laps.containsValue(LAPS)) return;
        UUID uuid = this.laps.entrySet().stream().filter(e -> e.getValue() == 3)
                .map(java.util.Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        setWinner(uuid);
        setGameState(GameState.ENDED);
    }

    @Override
    public boolean playerMove(PlayerData playerData) {
        Player player = playerData.toBukkit();
        Entity vehicle = player.getVehicle();
        if (vehicle == null || !(vehicle instanceof Boat)) return super.playerMove(playerData);

        Boat boat = (Boat) vehicle;
        Location location = player.getLocation();
        UUID uuid = player.getUniqueId();

        int lapState = this.lapStates.getOrDefault(uuid, 0);
        if (location.getY() <= 15) {
            Cuboid region = this.states.get(lapState);
            Location returnLocation = region.getRandom();

            boat.removePassenger(player);
            boat.teleport(returnLocation);
            player.teleport(returnLocation);
            boat.addPassenger(player);
            return false;
        }

        int nextLapState = lapState + 1;
        if (nextLapState >= this.states.size()) nextLapState = 0;
        Cuboid region = this.states.get(nextLapState);
        if (region.containsLocation(location)) {
            if (nextLapState == 0) {
                int lap = this.laps.getOrDefault(uuid, 1);
                this.laps.put(uuid, lap + 1);
            }
            this.lapStates.put(uuid, nextLapState);
        }

        //boat.setRotation(location.getPitch(), );

        return false;
    }

    @Override
    public boolean playerHitPlayer(PlayerData playerData, PlayerData attacker) {
        return true;
    }

    @Override
    public boolean playerTakeDamage(PlayerData playerData) {
        return true;
    }

    @Override
    public boolean vehicleExit(PlayerData playerData) {
        TitleUtil.sendActionBar(playerData.toBukkit(), ChatColor.GRAY + "Please do not try and exit the boat!");
        return true;
    }

    @Override
    public void stop() {
        this.spawnBoats = false;
        this.laps.clear();
        this.laps = null;
        this.states.clear();
        this.states = null;
        this.lapStates.clear();
        this.lapStates = null;
    }

    public String getPlayerNameInFirst() {
        int highestScore = 0;
        UUID highestUUID = null;

        for (java.util.Map.Entry<UUID, Integer> lapEntry : this.laps.entrySet()) {
            UUID uuid = lapEntry.getKey();
            int lap = lapEntry.getValue();
            int lapState = this.lapStates.getOrDefault(uuid, 0);

            int score = (lap * 9) + lapState;
            if (score < highestScore) continue;
            highestScore = score;
            highestUUID = uuid;
        }

        if (highestUUID == null) return "Nobody";
        PlayerData data = this.playerManager.getByUUID(highestUUID);
        return data.getName();
    }

    public int getLaps(PlayerData playerData) {
        return this.laps.getOrDefault(playerData.getUUID(), 1);
    }

}
