package com.noah.mg.game.games.murder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import com.noah.mg.game.Game;
import com.noah.mg.game.cooldown.CooldownManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.game.payout.Payout;
import com.noah.mg.game.payout.PayoutItem;
import com.noah.mg.game.payout.PayoutType;
import com.noah.mg.listeners.PlayerGameListener;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.PlayerManager;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.item.ItemUtil;
import com.noah.mg.util.player.CorpseUtil;
import com.noah.mg.util.player.SoundUtil;
import com.noah.mg.util.player.TitleUtil;

public class MurderMystery extends Game {

    public static final ItemStack KNIFE = new ItemBuilder(Material.IRON_SWORD).name(ChatColor.RED + "Knife").build();
    public static final ItemStack GUN = new ItemBuilder(Material.DIAMOND_HOE).name(ChatColor.DARK_AQUA + "Gun").build();

    public static final String MURDERER_TAG = ChatColor.RED + "Murderer";
    public static final String SHERIFF_TAG = ChatColor.DARK_AQUA + "Sheriff";
    public static final String INNOCENT_TAG = ChatColor.GREEN + "Innocent";

    public static final int COOLDOWN = 22;
    public static final int SPAWN_PARTS_TIMER = 25;
    public static final ItemStack PART = new ItemBuilder(Material.GOLD_INGOT).name(ChatColor.DARK_AQUA + "Parts").build();
    public static final ItemStack SHOP = new ItemBuilder(Material.CRAFTING_TABLE).name(ChatColor.DARK_AQUA + "Craft").build();

    public class CraftingMenu extends Menu {

        public CraftingMenu(SlimePlayer player) {
            super(player, "Crafting", 9);

            int parts = MurderMystery.this.getParts(player);
            this.addButton(0, new ItemBuilder(Material.DIAMOND_HOE)
                    .name(ChatColor.GRAY + "Gun")
                    .lore(
                            ChatColor.GRAY + "This item can be crafted with " + ChatColor.WHITE + "10 parts" + ChatColor.GRAY + ".",
                            " ",
                            (parts >= 10) ? ChatColor.GREEN + "Click to craft!" : ChatColor.RED + "You don't have enough parts to craft."
                    ).build(),
                    clickType -> {
                        if (parts < 10 || isMurder(player) || isSheriff(player)) {
                            player.sendMessage(Lang.get("Crafting", "You cannot craft a gun!"));
                            return;
                        }

                        MurderMystery.this.setParts(player, parts - 10);

                        ItemStack parts10 = PART.clone();
                        parts10.setAmount(10);
                        player.getInventory().removeItem(parts10);

                        player.toBukkit().getInventory().addItem(GUN);
                        player.sendMessage(Lang.get("Crafting", "Crafted a gun! Go hunt down that murderer!"));
                        SoundUtil.send(player, Sound.BLOCK_ANVIL_USE);
                    });

            this.addButton(1, new ItemBuilder(Material.POTION)
                    .name(ChatColor.GRAY + "Revive Kit")
                    .flags(ItemFlag.HIDE_POTION_CONTENTS, ItemFlag.HIDE_ATTRIBUTES)
                    .lore(
                            ChatColor.GRAY + "This item can be crafted with " + ChatColor.WHITE + "15 parts" + ChatColor.GRAY + ".",
                            " ",
                            (parts >= 15) ? ChatColor.GREEN + "Click to craft!" : ChatColor.RED + "You don't have enough parts to craft."
                    ).build());

            this.open();
        }

    }

    @Override
    public void load() {
        this.setName("Murder Mystery");
        this.setShortName("MM");
        this.setInformation(
                "Catch the killer before it's too late!",
                MURDERER_TAG + ChatColor.GRAY + " - " + ChatColor.WHITE + "Take out all of the innocent as quickly and swiftly as possible.",
                SHERIFF_TAG + ChatColor.GRAY + " - " + ChatColor.WHITE + "Catch the murderer before it's too late.",
                INNOCENT_TAG + ChatColor.GRAY + " - " + ChatColor.WHITE + "Run for your life! Help the Sheriff find the murderer."
        );

        this.setMinPlayers(3);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(360);
        this.setGameScoreboard(new MurderMysteryScoreboard(this, this.getPlayerManager()));

        this.canSwapHands(false);
        this.canDropItems(false);

//        this.setKitManager(new KitManager(
//                this,
//                KitManager.DEFAULT_KIT
//        ));

        this.cooldownManager = new CooldownManager(this, 20, ChatColor.GRAY, ChatColor.WHITE);
    }

    private CooldownManager cooldownManager;
    private java.util.Map<UUID, Integer> parts;
    private List<CorpseUtil> corpses;

    private SlimePlayer murder;
    private SlimePlayer sheriff;
    private int kills;

    @Override
    public void start() {

        Map map = this.getMap();
        World world = map.getWorld();

        this.murder = RandomUtil.random(this.getAlive());
        List<SlimePlayer> clone = new ArrayList<>(this.getAlive());
        clone.remove(this.murder);
        this.sheriff = RandomUtil.random(clone);
        clone.clear();

        List<MapPoint> filePoints = new ArrayList<>(map.getPoints());
        for (SlimePlayer player : this.getAlive()) {
            MapPoint point = RandomUtil.random(filePoints);
            player.teleport(point.toLocation(world));
            filePoints.remove(point);

            Player bukkitPlayer = player.toBukkit();
            bukkitPlayer.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100 * 20, 10, true, false));
            if (player.equals(this.murder)) TitleUtil.sendTitle(bukkitPlayer,  MURDERER_TAG, ChatColor.GRAY + "Stay secretive: do what you have to.", 1, 5, 1);
            else if (player.equals(this.sheriff)) TitleUtil.sendTitle(bukkitPlayer, SHERIFF_TAG, ChatColor.GRAY + "Catch the murderer before it's too late!", 1, 5, 1);
            else TitleUtil.sendTitle(bukkitPlayer, INNOCENT_TAG, ChatColor.GRAY + "Stay alive as long as possible.", 1, 5, 1);
        }

        this.corpses = new ArrayList<>();
        this.parts = new HashMap<>();

        this.spawnParts = SPAWN_PARTS_TIMER;
        this.kills = 0;
    }

    @Override
    public void preUpdate() {
        for (SlimePlayer player : this.getPlayers()) {
            Player bukkitPlayer = player.toBukkit();
            bukkitPlayer.removePotionEffect(PotionEffectType.BLINDNESS);
            PlayerInventory playerInventory = bukkitPlayer.getInventory();
            playerInventory.setHeldItemSlot(4);

            if (player.equals(this.murder)) playerInventory.addItem(MurderMystery.KNIFE);
            else if (player.equals(this.sheriff)) playerInventory.addItem(MurderMystery.GUN);
            else playerInventory.clear();

            playerInventory.setItem(8, MurderMystery.SHOP);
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
            World world = getMap().getWorld();
            for (int i = 0; i < (this.getPlayers().size()) * 2; i++) {
                MapPoint random = RandomUtil.random(getMap().getPoints());
                Location location = random.toLocation(world);
                world.dropItemNaturally(location.add(0, 2, 0), PART);
            }
        }

        this.spawnParts--;
    }

    @Override
    public void stop() {
        this.murder = null;
        this.sheriff = null;
        this.parts = null;
        this.corpses.forEach(corpse -> corpse.destroy(this.getPlayers()));
        this.corpses = null;
        this.cooldownManager.reset();
    }

    @Override
    public List<SlimePlayer> winnersWhenTimeRunsOut() {
        return MurderMysteryRules.winnersWhenTimeRunsOut(this.getAlive(), this.murder);
    }

    @Override
    public Payout getPayout(SlimePlayer player) {
        Payout payout = super.getPayout(player);
        if (isMurder(player)) payout.add(new PayoutItem(PayoutType.COIN, (this.kills * 25), Lang.number(this.kills, "kill")));
        return payout;
    }

    @Override
    public boolean playerDamage(SlimePlayer player, SlimePlayer attacker, double damage) {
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
    public boolean playerInteractWithItem(SlimePlayer player, PlayerGameListener.ClickType type, ItemStack itemStack) {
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

        if (name.equalsIgnoreCase("Craft")) {
            new CraftingMenu(player);
//            if (player.equals(this.murder)) {
//                player.sendMessage(Lang.get("Crafting", "You cannot craft a gun!"));
//                return true;
//            }
//
//            int amount = itemStack.getAmount();
//            int needed = REQUIRED_TO_CRAFT - amount;
//            if (needed > 0) {
//                player.sendMessage(Lang.get("Crafting", "You need %s more parts to craft a gun!", Integer.toString(needed)));
//                return true;
//            }
//
//            itemStack.setAmount(Math.abs(needed));
//
//            Inventory inventory = player.toBukkit().getInventory();
//            inventory.remove(itemStack);
//            if (needed < 0) inventory.addItem(itemStack);
//
//            player.toBukkit().getInventory().addItem(GUN);
//            player.sendMessage(Lang.get("Crafting", "Crafted a gun! Go hunt down that murderer!"));

        }

        return false;
    }

    @Override
    public boolean playerPickupItem(SlimePlayer player, Item item) {
        ItemStack itemStack = item.getItemStack();
        String name = ItemUtil.getName(itemStack);
        if (name == null) return true;

        if (name.equalsIgnoreCase("Gun")) {
            item.remove();
            return true;
        }

        if (name.equalsIgnoreCase("Parts")) {
            UUID uuid = player.getUUID();
            this.parts.put(uuid, this.parts.getOrDefault(uuid, 0) + itemStack.getAmount());
            SoundUtil.send(player, Sound.BLOCK_NOTE_BLOCK_PLING, 2f, 0.5f);
            item.remove();
            return false;
        }

        return true;
    }

    @Override
    public void kill(SlimePlayer player, String reason) {
        CorpseUtil corpse = new CorpseUtil(player.toBukkit());
        corpse.spawn(this.getPlayers());
        this.corpses.add(corpse);

        super.kill(player, reason);
    }

    private void shoot(SlimePlayer playerData, int blocks) {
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
            world.spawnParticle(Particle.DUST, p1.getX(), p1.getY(), p1.getZ(), 1, new Particle.DustOptions(Color.WHITE, 1));
            length += space;
        }

        SoundUtil.send(player, Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 2f, 0.5f);
        RayTraceResult result = world.rayTraceEntities(start, direction, blocks, entity -> (entity instanceof Player target) && !player.equals(target) && !(target.getGameMode() == GameMode.SPECTATOR));
        if (result == null) return;

        Entity entity = result.getHitEntity();
        if (!(entity instanceof Player target)) return;

        PlayerManager playerManager = this.getPlayerManager();
        SlimePlayer targetData = playerManager.getByPlayer(target);
        if (targetData.equals(this.murder)) {
            kill(this.murder, "was caught.");
        } else {
            kill(playerData, "made a poor decision.");
            kill(targetData, "was caught in the crossfire.");
        }
    }

    public boolean isMurder(SlimePlayer player) { return player.equals(this.murder); }
    public boolean isSheriff(SlimePlayer player) { return player.equals(this.sheriff); }
    public int getParts(SlimePlayer player) { return this.parts.getOrDefault(player.getUUID(), 0); }
    public void setParts(SlimePlayer player, int parts) { this.parts.put(player.getUUID(), parts); }
    public int getKills() { return this.kills; }

}
