package com.noah.mg.hub.parkour;

import com.noah.mg.database.DatabaseExecutor;
import com.noah.mg.database.ParkourRepository;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.SoundUtil;
import org.bukkit.Sound;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ParkourManager {

    private ParkourRepository repository;
    private final DatabaseExecutor database;
    private List<Parkour> parkours;

    public ParkourManager(ParkourRepository repository, DatabaseExecutor database) {
        this.repository = repository;
        this.database = database;
        this.parkours = new ArrayList<>();
    }

    /** Pays the course's prize, unless the player has had it before. */
    public void complete(SlimePlayer player, Parkour parkour) {
        this.database.prepare("record the parkour " + parkour.getName() + " for " + player.getUUID(),
                () -> this.repository.recordFirstCompletion(player.getUUID(), parkour.getName())).then(
                first -> this.reward(player, parkour, first),
                () -> player.sendMessage(Lang.wrong("Parkour", "Your run could not be recorded.")));
    }

    private void reward(SlimePlayer player, Parkour parkour, boolean first) {
        if (!player.isOnline()) return;
        if (!first) {
            player.sendMessage(Lang.get("Parkour", "You completed %s! Its prize is only paid the first time.", parkour.getName()));
            return;
        }

        player.setCoins(player.getCoins() + parkour.getPrize());
        player.sendMessage(Lang.get("Parkour", "You completed %s! Here is %s.", parkour.getName(), Lang.number(parkour.getPrize(), "coin")));
        SoundUtil.send(player, Sound.ENTITY_PLAYER_LEVELUP, 2f, 1f);
    }

    public Parkour find(String name) {
        return this.parkours.stream()
                .filter(parkour -> parkour.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public void add(Parkour parkour) {
        this.parkours.add(parkour);
    }

    public void clean() {
        this.parkours.forEach(Parkour::destroy);
    }

    public List<String> getNames() {
        return this.parkours.stream()
                .map(Parkour::getName)
                .collect(Collectors.toList());
    }
}
