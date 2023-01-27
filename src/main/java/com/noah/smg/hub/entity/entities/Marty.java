package com.noah.smg.hub.entity.entities;

import com.noah.smg.Hub;
import com.noah.smg.hub.entity.Interactable;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.ServerConstants;
import com.noah.smg.util.world.EntityUtil;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Frog;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;

public class Marty implements Interactable {

    private Location location;
    private Frog frog;
    private Random random;

    public Marty(Location location) {
        this.location = location;
    }

    @Override
    public void spawn() {
        World world = this.location.getWorld();
        this.random = new Random();

        this.frog = world.spawn(this.location, Frog.class);
        this.frog.setVariant(Frog.Variant.COLD);
        this.frog.setCollidable(false);
        this.frog.setCustomName("Marty");
        this.frog.setAI(false);
    }

    @Override
    public void onClick(PlayerData player) {
        player.sendMessage(Lang.get("Marty", StringUtils.repeat("Ribbit. ", 1 + this.random.nextInt(2))));
    }

    @Override
    public void destroy() {
        EntityUtil.kill(this.frog);
    }

    @Override
    public boolean isEntity(Entity entity) {
        return entity.equals(this.frog);
    }

}
