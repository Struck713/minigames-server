package com.noah.mg.cosmetics.arm;


import com.google.common.util.concurrent.AtomicDouble;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.TrigUtil;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.world.BlockUtil;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class Tendril extends BukkitRunnable implements Listener {

    private final Arm arm;
    private final Location center;
    private final Location mouth;
    private final Location block;

    private ArmorStand display;
    private boolean active;
    private boolean moving;

    private int frozenTime = 0;
    private int age = 0;

    public Tendril(Location block, Location center) {
        this.center = center;
        this.mouth = center.clone().add(0, 3, 0);

        this.display = center.getWorld().spawn(center, ArmorStand.class);
        this.display.setGravity(false);
        this.display.setVisible(false);
        this.display.setInvulnerable(true);
        this.display.setSmall(true);
        this.display.setArms(false);

        AtomicDouble rotate = new AtomicDouble();
        double rotateAmount = .25;
        this.arm = new Arm(this.center,
                new Arm.Segment(this.center, new Vector(.0, .5, .0), .3),
                new Arm.Segment(this.center, new Vector(.0, .5, .0), .3),
                new Arm.Segment(this.center, new Vector(.0, .5, .0), .2),
                new Arm.Segment(this.center, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(-rotateAmount)), .2),
                new Arm.Segment(this.center, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(-rotateAmount)),.2),
                new Arm.Segment(this.center, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(-rotateAmount)),.1),
                new Arm.Segment(this.center, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(-rotateAmount)),.1),
                new Arm.Segment(this.center, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.1),
                new Arm.Segment(this.center, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.1),
                new Arm.Segment(this.center, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.1),
                new Arm.Segment(this.center, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.1),
                new Arm.Segment(this.center, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.00),
                new Arm.Segment(this.center, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.00),
                new Arm.Segment(this.center, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.00),
                new Arm.Segment(this.center, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.00),
                new Arm.Segment(this.center, new Vector(.0, .5, .0).rotateAroundX(rotate.addAndGet(rotateAmount)),.00)
        );
        this.arm.connectSegments();

        this.block = block;
        BlockUtil.setBlock(this.block, Material.ENDER_CHEST, false);

        this.reset();
    }

    @Override
    public void run() {
        this.update();

        ArmRenderer.drawArm(this.arm);

        this.age++;
        if (this.frozenTime > 0) this.frozenTime--;
    }

    public void activate() {
        this.frozenTime = 30;
        this.active = true;
        this.display.getEquipment().setHelmet(new ItemStack(Material.CYAN_CONCRETE));
    }

    private void update() {
        // ambient noise
        if (this.age % 200 == 0)
            SoundUtil.send(this.arm.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 0.1f);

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

        if (!this.active) return;

        Location targetLocation = this.display.getLocation().add(0.0, this.display.getHeight(), 0.0);
        double moveSpeed = 3.0;
        if (this.moving) {
            if (this.frozenTime == 0) _followTarget(this.mouth, moveSpeed, 3.0);
            this.display.teleport(this.arm.getTip().add(0, -this.display.getHeight(), 0));
        } else {
            double distance = this.arm.getTip().distance(targetLocation);
            if (distance > .3) {
                double chaseDistance = 3.5;
                double chaseSpeed = 12.0;
                if (this.frozenTime == 0) _followTarget(targetLocation, chaseDistance > distance ? chaseSpeed : moveSpeed, 0.0);
            } else {
                this.moving = true;
                this.frozenTime = 10;
            }
        }

        if (this.mouth.distance(this.display.getLocation()) <= 1) {

            Firework firework = this.mouth.getWorld().spawn(this.mouth, Firework.class);
            FireworkMeta meta = firework.getFireworkMeta();
            meta.setPower(0);
            meta.addEffect(FireworkEffect.builder()
                    .withColor(Color.GREEN, Color.LIME, Color.WHITE, Color.GRAY)
                    .with(FireworkEffect.Type.BALL_LARGE)
                    .withTrail()
                    .withFlicker()
                    .build()
            );
            firework.setFireworkMeta(meta);
            firework.detonate();

            this.reset();
        }

    }

    public void reset() {
        this.display.getEquipment().setHelmet(null);
        Pair<Double, Double> pair = RandomUtil.random(TrigUtil.CIRCLE_12);
        double offset = 4;
        this.display.teleport(this.center.clone().add(pair.getLeft() * offset, -4, pair.getRight() * offset));

        this.moving = false;
        this.active = false;
        this.frozenTime = 20;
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

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (!(action == Action.LEFT_CLICK_BLOCK || action == Action.RIGHT_CLICK_BLOCK)) return;

        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.ENDER_CHEST || !BlockUtil.equals(this.block, block.getLocation())) return;

        event.setCancelled(true);

        Player player = event.getPlayer();
        if (this.active) {
            player.sendMessage(Lang.wrong("Interdimensional Well", "You cannot use the well at this time."));
            return;
        }

        this.activate();
    }

}

