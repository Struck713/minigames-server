package com.noah.smg.game.kit;

import com.noah.smg.Hub;
import com.noah.smg.ServerConstants;
import com.noah.smg.game.Game;
import com.noah.smg.player.data.PlayerData;
import com.noah.smg.player.statistics.GameStats;
import com.noah.smg.player.statistics.StatisticsManager;
import com.noah.smg.util.Lang;
import com.noah.smg.util.item.ItemBuilder;
import com.noah.smg.util.item.ItemUtil;
import com.noah.smg.util.player.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class KitSelectInventory implements Listener {

    private Game game;
    private KitManager kitManager;
    private StatisticsManager statisticsManager;
    private PlayerData playerData;
    private GameStats gameStats;
    private Inventory inventory;

    public KitSelectInventory(Hub hub, Game game, KitManager kitManager, StatisticsManager statisticsManager, PlayerData playerData) {
        this.game = game;
        this.kitManager = kitManager;
        this.statisticsManager = statisticsManager;
        this.playerData = playerData;
        this.inventory = Bukkit.createInventory(null, 9, "Kits");
        hub.registerEvents(this);

        this.gameStats = this.statisticsManager.getGameStatistic(playerData, game.getName());

        int i = 0;
        for (Kit kit : kitManager.getKits()) {
            int price = kit.getPrice();
            boolean owns = this.gameStats.has(kit);
            ItemBuilder builder = new ItemBuilder(kit.getMaterial()).name(ServerConstants.PRIMARY_COLOR + kit.getName());
            if (owns) builder.lore(
                    ChatColor.GRAY + kit.getDescription(),
                    " ",
                    (!kitManager.hasSelected(playerData, kit) ? ChatColor.GREEN + "Click to select!" : ChatColor.RED + "You have selected this kit!"));
            else builder.lore(
                    ChatColor.GRAY + kit.getDescription(),
                    " ",
                    ChatColor.GRAY + "This kit cost " + ChatColor.WHITE + price + " coins" + ChatColor.GRAY + ".",
                    ChatColor.RED + "Click to purchase."
            );
            this.inventory.setItem(i, builder.build());
            i++;
        }

        this.playerData.toBukkit().openInventory(this.inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory inventory = event.getClickedInventory();
        if (inventory == null) return;
        if (inventory.equals(this.inventory)) {
            event.setCancelled(true);

            ItemStack clicked = event.getCurrentItem();
            String itemName = ItemUtil.getName(clicked);
            if (itemName == null) return;

            Player bukkitPlayer = this.playerData.toBukkit();
            int coins = this.playerData.getCoins();
            Kit kit = this.kitManager.getKitByName(itemName);
            int price = kit.getPrice();

            boolean owns = this.gameStats.has(kit);
            if (owns) {
                if (this.kitManager.select(this.playerData, kit)) bukkitPlayer.sendMessage(Lang.get("Kit", "Selected the kit, %s", kit.getName()));
                else bukkitPlayer.sendMessage(Lang.wrong("Kit", "You already selected %s!", kit.getName()));
                bukkitPlayer.closeInventory();
                return;
            }

            if (coins < price) {
                this.playerData.sendMessage(Lang.wrong("Kit", "You need %s to purchase this kit!", (kit.getPrice() - coins) + " more coins"));
                SoundUtil.send(this.playerData, Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 1f);
                bukkitPlayer.closeInventory();
                return;
            }

            this.statisticsManager.addKit(this.playerData, this.game.getName(), kit);
            this.kitManager.select(this.playerData, kit);

            this.playerData.setCoins(coins - price);
            this.playerData.sendMessage(Lang.get("Kit", "You bought the kit, %s.", kit.getName()));
            SoundUtil.send(this.playerData, Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f);
            bukkitPlayer.closeInventory();
        }
    }

    @EventHandler
    public void onClick(InventoryCloseEvent event) { //destroy on close
        final Inventory inventory = event.getInventory();
        if (!inventory.equals(this.inventory)) return;

        this.inventory = null;
        this.playerData = null;
        this.kitManager = null;
        this.gameStats = null;
        this.game = null;
        this.statisticsManager = null;

        HandlerList.unregisterAll(this);
    }

}
