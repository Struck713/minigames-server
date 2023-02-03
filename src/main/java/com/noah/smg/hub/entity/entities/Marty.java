package com.noah.smg.hub.entity.entities;

import com.noah.smg.hub.entity.Interactable;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.util.Lang;
import com.noah.smg.util.world.EntityUtil;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Frog;

import java.util.Random;

public class Marty implements Interactable {

    private Location location;
    private Frog frog;
    private Random random;

    public Marty(World world) {
        this.location = new Location(world, 83.5, 65, 13.5, 10f, 0.5f);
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
        if (this.random.nextInt(100) <= 1) {
            player.sendMessage(Lang.get("Marty", "Fuck off."));
            return;
        }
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
