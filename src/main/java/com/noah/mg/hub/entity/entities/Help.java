package com.noah.mg.hub.entity.entities;

import com.noah.mg.ServerConstants;
import com.noah.mg.hub.entity.Interactable;
import com.noah.mg.hub.message.MessageManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.world.EntityUtil;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;

import java.util.ArrayList;
import java.util.List;

public class Help implements Interactable {

    public static final String[] HELP_1 = { "/help", "/friend", "/crate", "/shop", "/game", "/hub", "/parkour", "/message" };

    private Location location;
    private List<ArmorStand> stands;

    public Help(World world) {
        this.location = new Location(world, 70.5, 67, 3.5);
        this.stands = new ArrayList<>();
    }

    @Override
    public void spawn() {
        this.stands.add(EntityUtil.spawnStand(this.location, ServerConstants.PRIMARY_COLOR + ChatColor.BOLD + "Commands"));

        Location right = this.location.clone().subtract(0.5, 0, 0.5);
        Location left = this.location.clone().add(0.5, 0, 0.5);
        for (int i = 0; i < HELP_1.length; i++) {
            String text = HELP_1[i];
            if (i % 2 == 0) this.stands.add(EntityUtil.spawnStand(left.subtract(0, EntityUtil.DISTANCE_BETWEEN_ARMOR_STANDS, 0), text));
            else this.stands.add(EntityUtil.spawnStand(right.subtract(0, EntityUtil.DISTANCE_BETWEEN_ARMOR_STANDS, 0), text));
        }

    }

    @Override
    public void onClick(SlimePlayer player) {}

    @Override
    public void destroy() {
        this.stands.forEach(EntityUtil::kill);
        this.stands.clear();
    }

    @Override
    public boolean isEntity(Entity entity) {
        return false;
    }

}