package com.noah.mg.game.games.murder;

import com.noah.mg.game.Game;
import com.noah.mg.game.games.murder.kits.DefaultKit;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.game.cooldown.CooldownManager;
import com.noah.mg.listeners.PlayerGameListener;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import com.noah.mg.util.player.CorpseUtil;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.player.TitleUtil;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class MurderMystery extends Game {

    public static final ItemStack KNIFE = new ItemBuilder(Material.IRON_SWORD).name(ChatColor.RED + "Knife").build();
    public static final ItemStack GUN = new ItemBuilder(Material.DIAMOND_HOE).name(ChatColor.DARK_AQUA + "Gun").build();

    public static final int COOLDOWN = 22;
    public static final int SPAWN_PARTS_TIMER = 25;
    public static final int REQUIRED_TO_CRAFT = 10;
    public static final ItemStack GUN_PART = new ItemBuilder(Material.GOLD_INGOT).name(ChatColor.DARK_AQUA + "Gun Parts").build();

    @Override
    public void load() {
        this.setName("Murder Mystery");
        this.setShortName("MM");
        this.setInformation(
                "Catch the killer before it's too late!",
                ChatColor.RED + "Murderer" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Take out all of the innocent as quickly and swiftly as possible.",
                ChatColor.DARK_AQUA + "Sheriff" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Catch the murderer before it's too late.",
                ChatColor.GREEN + "Innocent" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Run for your life! Help the Sheriff find the murderer."
        );

        this.setMinPlayers(3);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(360);
        this.setGameScoreboard(new MurderMysteryScoreboard(this, this.getPlayerManager()));

        this.canSwapHands(false);
        this.canDropItems(false);

        this.setKitManager(new KitManager(
                this,
                new DefaultKit()
        ));

        this.cooldownManager = new CooldownManager(this, 20, ChatColor.GRAY, ChatColor.WHITE);
    }

    private CooldownManager cooldownManager;
    private List<CorpseUtil> corpses;

    private PlayerData murder;
    private PlayerData sheriff;
    private int kills;

    @Override
    public void start() {

        Map map = this.getSelectedMap();
        World world = map.getWorld();

        this.murder = RandomUtil.random(this.getAlive());
        List<PlayerData> clone = new ArrayList<>(this.getAlive());
        clone.remove(this.murder);
        this.sheriff = RandomUtil.random(clone);
        clone.clear();

        List<MapPoint> filePoints = new ArrayList<>(map.getPoints());
        for (PlayerData player : this.getAlive()) {
            MapPoint point = RandomUtil.random(filePoints);
            player.teleport(point.toLocation(world));
            filePoints.remove(point);

            Player bukkitPlayer = player.toBukkit();
            bukkitPlayer.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100 * 20, 10, true, false));
            if (player.equals(this.murder)) TitleUtil.sendTitle(bukkitPlayer,  ChatColor.RED + "Murderer", ChatColor.GRAY + "Stay secretive, get as many eliminations as possible.", 1, 5, 1);
            else if (player.equals(this.sheriff)) TitleUtil.sendTitle(bukkitPlayer, ChatColor.DARK_AQUA + "Sheriff", ChatColor.GRAY + "Catch the murderer before it's too late!", 1, 5, 1);
            else TitleUtil.sendTitle(bukkitPlayer, ChatColor.GREEN + "Innocent", ChatColor.GRAY + "Stay alive as long as possible.", 1, 5, 1);
        }

        this.corpses = new ArrayList<>();

        this.spawnParts = SPAWN_PARTS_TIMER;
        this.kills = 0;
    }

    @Override
    public void preUpdate() {
        for (PlayerData player : this.getPlayers()) {
            Player bukkitPlayer = player.toBukkit();
            bukkitPlayer.removePotionEffect(PotionEffectType.BLINDNESS);
            PlayerInventory playerInventory = bukkitPlayer.getInventory();
            playerInventory.setHeldItemSlot(4);

            if (player.equals(this.murder)) playerInventory.addItem(MurderMystery.KNIFE);
            else if (player.equals(this.sheriff)) playerInventory.addItem(MurderMystery.GUN);
            else playerInventory.clear();
        }

        this.cooldownManager.add(this.sheriff, "Gun", (COOLDOWN / 3));
        this.cooldownManager.add(this.murder, "Knife", COOLDOWN);
    }

    private int spawnParts;

    @Override
    public void update() {

        if (!getAlive().contains(this.murder) || getAlive().size() <= 1) {
            setWinners(getAlive());
            setState(State.ENDED);
            return;
        }

        this.cooldownManager.update();

        if (this.spawnParts <= 0) {
            this.spawnParts = SPAWN_PARTS_TIMER;
            World world = getSelectedMap().getWorld();
            for (int i = 0; i < 5; i++) {
                MapPoint random = RandomUtil.random(getSelectedMap().getPoints());
                Location location = random.toLocation(world);
                world.dropItemNaturally(location.add(0, 2, 0), GUN_PART);
            }
        }

        this.spawnParts--;
    }

    @Override
    public void stop() {
        this.murder = null;
        this.sheriff = null;
        this.corpses.forEach(CorpseUtil::destroy); // for (CorpseUtil corpse : this.corpses) corpse.destroy();
        this.corpses = null;
        this.cooldownManager.reset();
    }

    @Override
    public boolean playerDamage(PlayerData player, PlayerData attacker) {
        if (attacker.equals(this.murder)) {
            ItemStack hand = attacker.toBukkit().getInventory().getItemInMainHand();
            String name = ItemUtil.getName(hand);
            if (name == null) return true;

            if (name.equalsIgnoreCase("Knife")) {
                if (this.cooldownManager.is(attacker)) {
                    attacker.sendMessage(Lang.wrong("Cooldown", "You are still cooling down!"));
                    return true;
                }

                this.kill(player, null);
                this.kills++;
                this.cooldownManager.add(attacker, "Knife", COOLDOWN);
            }
            return false;
        }
        return true;
    }

    @Override
    public boolean playerInteractWithItem(PlayerData player, PlayerGameListener.ClickType type, ItemStack itemStack) {
        String name = ItemUtil.getName(itemStack);
        if (name == null) return true;

        if (name.equalsIgnoreCase("Gun")) {
            if (this.cooldownManager.is(player)) {
                player.sendMessage(Lang.wrong("Cooldown", "You are still cooling down!"));
                return true;
            }

            shoot(player, 20);
            this.cooldownManager.add(player, "Gun", COOLDOWN / 2);
            return true;
        }

        if (name.equalsIgnoreCase("Gun Parts")) {
            if (player.equals(this.murder)) {
                player.sendMessage(Lang.get("Crafting", "You cannot craft a gun!"));
                return true;
            }

            int amount = itemStack.getAmount();
            int needed = REQUIRED_TO_CRAFT - amount;
            if (needed > 0) {
                player.sendMessage(Lang.get("Crafting", "You need %s more parts to craft a gun!", Integer.toString(needed)));
                return true;
            }

            itemStack.setAmount(Math.abs(needed));

            Inventory inventory = player.toBukkit().getInventory();
            inventory.remove(itemStack);
            if (needed < 0) inventory.addItem(itemStack);

            player.toBukkit().getInventory().addItem(GUN);
            player.sendMessage(Lang.get("Crafting", "Crafted a gun! Go hunt down that murderer!"));
        }

        return false;
    }

    @Override
    public boolean playerPickupItem(PlayerData player, Item item) {
        ItemStack itemStack = item.getItemStack();
        String name = ItemUtil.getName(itemStack);
        if (name == null) return true;

        if (name.equalsIgnoreCase("Gun")) {
            item.remove();
            return true;
        }

        if (name.equalsIgnoreCase("Gun Parts")) {
            if (player.equals(this.murder)) return false;

            Player bukkitPlayer = player.toBukkit();
            Inventory inventory = bukkitPlayer.getInventory();

            int index = inventory.first(GUN_PART);
            if (index == -1) return false;
            int amount = inventory.getItem(index).getAmount();
            if (amount < REQUIRED_TO_CRAFT) return false;

            player.sendMessage(Lang.get("Crafting", ChatColor.GREEN + "You have enough gun parts! " + ChatColor.WHITE + "Right-click" + ChatColor.GREEN + " your gun parts to craft a gun!"));
            return false;
        }

        return true;
    }

    @Override
    public void kill(PlayerData player, String reason) {
        super.kill(player, reason);

        CorpseUtil corpse = new CorpseUtil(player.toBukkit());
        corpse.spawn();
        this.corpses.add(corpse);
    }

    private void shoot(PlayerData playerData, int blocks) {
        Player player = playerData.toBukkit();
        World world = player.getWorld();

        Location start = player.getEyeLocation();
        Vector direction = start.getDirection();
        Vector scaledDir = direction.clone().normalize().multiply(blocks);
        double x = scaledDir.getX() + start.getX();
        double y = scaledDir.getY() + start.getY();
        double z = scaledDir.getZ() + start.getZ();
        Location end = new Location(world, x, y, z);

        double space = 0.25;
        double distance = start.distance(end);
        Vector p1 = start.toVector();
        Vector p2 = end.toVector();
        Vector vector = p2.clone().subtract(p1).normalize().multiply(space);
        double length = 0;

        for (; length < distance; p1.add(vector)) {
            world.spawnParticle(Particle.REDSTONE, p1.getX(), p1.getY(), p1.getZ(), 1, new Particle.DustOptions(Color.WHITE, 1));
            length += space;
        }

        SoundUtil.send(player, Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 2f, 0.5f);
        RayTraceResult result = world.rayTraceEntities(start, direction, blocks, entity -> (entity instanceof Player target) && !player.equals(target) && !(target.getGameMode() == GameMode.SPECTATOR));
        if (result == null) return;

        Entity entity = result.getHitEntity();
        if (!(entity instanceof Player target)) return;

        PlayerManager playerManager = this.getPlayerManager();
        PlayerData targetData = playerManager.getByPlayer(target);
        if (targetData.equals(this.murder)) {
            kill(this.murder, "was caught.");
        } else {
            kill(playerData, "made a poor decision.");
            kill(targetData, "was caught in the crossfire.");
        }
    }
}
