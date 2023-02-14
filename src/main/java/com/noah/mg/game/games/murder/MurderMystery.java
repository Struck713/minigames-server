package com.noah.mg.game.games.murder;

import com.noah.mg.game.Game;
import com.noah.mg.game.games.murder.kits.DefaultKit;
import com.noah.mg.game.kit.KitManager;
import com.noah.mg.game.map.Map;
import com.noah.mg.game.map.MapPoint;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.data.Ranks;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.TitleUtil;
import com.noah.mg.util.world.Cuboid;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

public class MurderMystery extends Game {

    public static final ItemStack KNIFE = new ItemBuilder(Material.IRON_SWORD).name(ChatColor.RED + "Knife").build();
    public static final ItemStack GUN = new ItemBuilder(Material.DIAMOND_HOE).name(ChatColor.DARK_AQUA + "Gun").build();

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

        this.setMinPlayers(1);
        this.setMaxPlayers(16);
        this.setLobbyTime(60);
        this.setGameTime(600);
        this.setGameScoreboard(new MurderMysteryScoreboard(this, this.getPlayerManager()));

        this.setRequiredRank(Ranks.MOD);

        this.setKitManager(new KitManager(
                this,
                new DefaultKit()
        ));
    }

    private PlayerData murder;
    private PlayerData sheriff;

    @Override
    public void start() {

        Map map = this.getSelectedMap();
        World world = map.getWorld();
        List<MapPoint> filePoints = map.getData().getPoints();
        MapPoint a = filePoints.get(0);
        MapPoint b = filePoints.get(1);

        Cuboid region = new Cuboid(a.toLocation(world), b.toLocation(world));
        for (PlayerData player : this.getAlive()) {
            player.teleport(region.getRandom());

            Player bukkitPlayer = player.toBukkit();
            bukkitPlayer.addPotionEffect(PotionEffectType.BLINDNESS.createEffect(100 * 20, 10));
            if (player.equals(this.murder)) TitleUtil.sendTitle(bukkitPlayer,  ChatColor.RED + "Murderer", ChatColor.GRAY + "Stay secretive, get as many eliminations as possible.", 1, 5, 1);
            else if (player.equals(this.sheriff)) TitleUtil.sendTitle(bukkitPlayer, ChatColor.DARK_AQUA + "Sheriff", ChatColor.GRAY + "Catch the murderer before it's too late!", 1, 5, 1);
            else TitleUtil.sendTitle(bukkitPlayer, ChatColor.GREEN + "Innocent", ChatColor.GRAY + "Stay alive as long as possible.", 1, 5, 1);
        }

        // logic to pick murderer and sheriff
        this.murder = RandomUtil.random(this.getAlive());
        List<PlayerData> clone = new ArrayList<>(this.getAlive());
        clone.remove(this.murder);
        this.sheriff = RandomUtil.random(clone);
        clone.clear();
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
    }

    @Override
    public void update() {

    }

    @Override
    public void stop() {

    }

    @Override
    public boolean playerDamage(PlayerData player, PlayerData attacker) {
        if (attacker.equals(this.murder)) this.kill(player, null);
        return false;
    }
}
