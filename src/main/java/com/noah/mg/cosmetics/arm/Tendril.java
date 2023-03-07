package com.noah.mg.cosmetics.arm;


import com.google.common.util.concurrent.AtomicDouble;
import com.noah.mg.util.player.SoundUtil;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Consumer;
import org.bukkit.util.Vector;

public class Tendril extends BukkitRunnable {

    private Location mouthLocation;
    private Arm arm;
    private ArmorStand itemDisplay;
    private boolean displaying;
    private boolean moving;

    private int frozenTime = 0;
    private double moveSpeed = 3.0;
    private double chaseSpeed = 12.0;
    private double chaseDistance = 3.5;
    private int age = 0;

    public Tendril(Location location) {
        this.arm = createArm(location);
    }

    @Override
    public void run() {
        move();
        ArmRenderer.drawArm(arm);
        this.age++;
        if (this.frozenTime > 0) this.frozenTime--;
    }

    private Arm createArm(Location location) {

        this.mouthLocation = location.clone().add(0, 3, 0);
        this.itemDisplay = location.getWorld().spawn(location, ArmorStand.class);
        this.itemDisplay.setGravity(false);
        this.itemDisplay.setVisible(false);
        this.itemDisplay.setInvulnerable(true);
        this.itemDisplay.setSmall(true);
        this.itemDisplay.setArms(false);

        AtomicDouble rotate = new AtomicDouble();
        double rotateAmount = .25;
        Arm arm = new Arm(location,
            new Arm.Segment(location, new Vector(.0, .5, .0), .3),
            new Arm.Segment(location, new Vector(.0, .5, .0), .3),
            new Arm.Segment(location, new Vector(.0, .5, .0), .2),
            new Arm.Segment(location, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(-rotateAmount)), .2),
            new Arm.Segment(location, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(-rotateAmount)),.2),
            new Arm.Segment(location, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(-rotateAmount)),.1),
            new Arm.Segment(location, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(-rotateAmount)),.1),
            new Arm.Segment(location, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.1),
            new Arm.Segment(location, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.1),
            new Arm.Segment(location, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.1),
            new Arm.Segment(location, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.1),
            new Arm.Segment(location, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.00),
            new Arm.Segment(location, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.00),
            new Arm.Segment(location, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.00),
            new Arm.Segment(location, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.00),
            new Arm.Segment(location, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.00)
        );

        arm.connectSegments();
        return arm;
    }

    private void move() {
        // ambient noise
        if (this.age % 200 == 0)
            SoundUtil.send(this.arm.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 0.1f);

        Location location = this.arm.getLocation();
        World world = location.getWorld();
//        // follow players who are holding a stick
//        for (Player player : world.getPlayers()) {
//            // ignore players who are out of range
//            Location playerEyeLocation = player.getEyeLocation();
//            if (playerEyeLocation.distance(location) > 10) continue;
//            if (player.getInventory().getItemInMainHand().getType() == Material.CARROT_ON_A_STICK) {
//                Location target = player.getEyeLocation();
//                target.add(target.getDirection().normalize().multiply(3));
//                _followTarget(target, 5.0, 1.0);
//                return;
//            }
//        }

        if (!this.displaying) {
            for (Item item : world.getEntitiesByClass(Item.class)) {
                if (item == null) continue;
                if (_isViableTarget(item)) {

                    this.itemDisplay.teleport(item.getLocation().subtract(0, 0.80, 0));
                    this.itemDisplay.getEquipment().setHelmet(item.getItemStack());
                    this.displaying = true;
                    item.remove();

                    this.frozenTime = 30;
                    return;
                }
            }
            return;
        }

        Location targetLocation = this.itemDisplay.getLocation().add(0.0, this.itemDisplay.getHeight(), 0.0);
        if (this.moving) {
            if (this.frozenTime == 0) _followTarget(this.mouthLocation, this.moveSpeed, 3.0);
            this.itemDisplay.teleport(this.arm.getTip().add(0, -this.itemDisplay.getHeight(), 0));
        } else {
            double distance = this.arm.getTip().distance(targetLocation);
            if (distance > .3) {
                if (this.frozenTime == 0) _followTarget(targetLocation, this.chaseDistance > distance ? this.chaseSpeed : this.moveSpeed, 0.0);
            } else {
                this.moving = true;
                this.frozenTime = 10;
            }
        }

        if (this.mouthLocation.distance(this.itemDisplay.getLocation()) <= 1) {
            SoundUtil.send(this.itemDisplay.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 2f, 1f);
            this.itemDisplay.getEquipment().setHelmet(null);
            this.moving = false;
            this.displaying = false;
            this.frozenTime = 20;
        }

    }

    private void _followTarget(Location target, double speed, double lift) {
        target = target.clone();
        Location tip = this.arm.getTip();
        double distance = tip.distance(target);
        if (distance > 4) target.add(0.0, lift / 4, 0.0);
        if (distance > 3) target.add(0.0, lift / 4, 0.0);
        if (distance > 2) target.add(0.0, lift / 4, 0.0);
        if (distance > 1) target.add(0.0, lift / 4, 0.0);
        double expectedChange = speed / 20;

        this.arm.followIncrementally(target, expectedChange);
        double change = this.arm.getTip().distance(tip);
        if (change > expectedChange / 2)
            SoundUtil.send(this.arm.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, (float) change * 3, .5f);
    }

    private boolean _isViableTarget(Item item) {
        return item.isValid() && item.isOnGround() && item.getLocation().distance(this.arm.getLocation()) < 20;
    }

}

