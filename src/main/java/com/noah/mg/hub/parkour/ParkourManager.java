package com.noah.mg.hub.parkour;

import com.noah.mg.Hub;
import com.noah.mg.database.repository.ParkourRepository;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.AsyncUtil;
import com.noah.mg.util.Lang;
import com.noah.mg.util.player.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Sound;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ParkourManager {

    private Hub plugin;
    private ParkourRepository repository;
    private List<Parkour> parkours;

    public ParkourManager(Hub plugin, ParkourRepository repository) {
        this.plugin = plugin;
        this.repository = repository;
        this.parkours = new ArrayList<>();
    }

    /** Pays the course's prize, unless the player has had it before. */
    public void complete(SlimePlayer player, Parkour parkour) {
        AsyncUtil.runAsync(this.plugin, () -> {
            boolean first = this.repository.recordFirstCompletion(player.getUUID(), parkour.getName());
            Bukkit.getScheduler().runTask(this.plugin, () -> this.reward(player, parkour, first));
        });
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
