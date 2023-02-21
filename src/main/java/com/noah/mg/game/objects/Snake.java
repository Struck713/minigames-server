package com.noah.mg.game.objects;

import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.world.EntityUtil;
import net.minecraft.world.entity.ai.control.ControllerMove;
import net.minecraft.world.entity.animal.EntitySheep;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_19_R2.entity.CraftSheep;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;

import java.util.ArrayDeque;
import java.util.LinkedList;
import java.util.Queue;

public class Snake {

    private PlayerData player;
    private LinkedList<Sheep> sheep;

    public Snake(PlayerData player) {
        this.player = player;
        this.sheep = new LinkedList<>();
    }

    public void update() {
        if (this.sheep.isEmpty()) return;

        Sheep riding = this.sheep.peekFirst();
        EntitySheep entitySheep = ((CraftSheep) riding).getHandle();

        Location playerLocation = this.player.toBukkit().getLocation();
        entitySheep.p(playerLocation.getPitch());
        entitySheep.q(playerLocation.getYaw());

        ControllerMove move = entitySheep.B();
        move.a(0.5f, 0);
        move.a(1, 0, 1, 0);

        Location last = riding.getLocation();
        for (int i = 1; i < this.sheep.size(); i++) {
            Sheep next = this.sheep.get(i);
            next.teleport(getRelativeBehind(last, 1.25));
            last = next.getLocation();
        }
    }

    public void add() {
        Player bukkitPlayer = player.toBukkit();
        Sheep newSheep;
        if (this.sheep.isEmpty()) {
            newSheep = this.spawn(bukkitPlayer.getLocation());
            newSheep.addPassenger(bukkitPlayer);
        } else {
            Sheep last = this.sheep.peekLast();
            Location behind = getRelativeBehind(last.getLocation(), 1.25);
            newSheep = this.spawn(behind);
        }
        this.sheep.add(newSheep);
    }

    public void remove() {
        this.sheep.forEach(EntityUtil::kill);
        this.sheep.clear();
        this.player = null;
    }

    private Location getRelativeForward(Location location, double distance) {
        Location ret = location.add(location.getDirection().normalize().setY(0).multiply(distance));
        ret.setDirection(location.getDirection());
        return ret;
    }

    private Location getRelativeBehind(Location location, double distance) {
        Location ret = location.subtract(location.getDirection().normalize().setY(0).multiply(distance));
        ret.setDirection(location.getDirection());
        return ret;
    }

    private Sheep spawn(Location location) {
        Sheep newSheep = location.getWorld().spawn(location, Sheep.class);
        newSheep.setAI(false);
        newSheep.setAdult();
        return newSheep;
    }

}
