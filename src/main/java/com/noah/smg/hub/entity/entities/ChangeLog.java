package com.noah.smg.hub.entity.entities;

import com.noah.smg.hub.entity.Interactable;
import com.noah.smg.hub.message.MessageManager;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.ServerConstants;
import com.noah.smg.util.world.EntityUtil;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;

import java.util.ArrayList;
import java.util.List;

public class ChangeLog implements Interactable {

    private Location location;
    private List<ArmorStand> stands;
    private List<String> changelog;

    public ChangeLog(MessageManager messageManager, World world) {
        this.location = new Location(world, 76.5, 67, 3.5);
        this.stands = new ArrayList<>();
        this.changelog = messageManager.getAll(MessageManager.MessageType.CHANGELOG);
    }

    @Override
    public void spawn() {
        this.stands.add(EntityUtil.spawnStand(this.location, ServerConstants.PRIMARY_COLOR + ChatColor.BOLD.toString() + "Changelog:"));
        this.changelog.forEach(item -> this.stands.add(
                EntityUtil.spawnStand(this.location.subtract(0, EntityUtil.DISTANCE_BETWEEN_ARMOR_STANDS, 0), item)
        ));
    }

    @Override
    public void onClick(PlayerData player) {}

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