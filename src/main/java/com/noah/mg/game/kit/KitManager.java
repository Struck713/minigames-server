package com.noah.mg.game.kit;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.data.PlayerData;
import com.noah.mg.player.statistics.GameStats;
import com.noah.mg.player.statistics.StatisticsManager;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.SoundUtil;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;

import java.util.*;

public class KitManager {

    public static final Kit DEFAULT_KIT = new Kit("Default", "The kit of champions. The infamous default kit!", Material.GRASS_BLOCK, 0) {};

    @Getter @Setter
    private boolean overrideDefault = false;

    private Game game;
    private HashMap<PlayerData, Kit> selectedKit;
    @Getter private List<Kit> kits;

    public KitManager(Game game, Kit... kits) {
        this.game = game;
        this.kits = new ArrayList<>(Arrays.asList(kits));
        this.selectedKit = new HashMap<>();
    }

    public void open(PlayerData playerData, StatisticsManager statisticsManager) {
        Menu menu = new Menu(playerData, "Kits", (int) (Math.ceil(this.kits.size() / 9D) * 9));
        GameStats gameStats = statisticsManager.getGameStatistic(playerData, this.game.getName());

        int i = 0;
        for (Kit kit : this.getKits()) {
            int price = kit.getPrice();
            boolean owns = gameStats.has(kit);
            ItemBuilder builder = new ItemBuilder(kit.getMaterial()).name(ServerConstants.PRIMARY_COLOR + kit.getName());
            if (owns) builder.lore(
                    ChatColor.GRAY + kit.getDescription(),
                    " ",
                    (!this.hasSelected(playerData, kit) ? ChatColor.GREEN + "Click to select!" : ChatColor.RED + "You have selected this kit!"));
            else builder.lore(
                    ChatColor.GRAY + kit.getDescription(),
                    " ",
                    ChatColor.GRAY + "This kit cost " + ChatColor.WHITE + price + " coins" + ChatColor.GRAY + ".",
                    ChatColor.RED + "Click to purchase."
            );

            menu.addButton(i, builder.build(), clickType -> {
                int coins = playerData.getCoins();
                if (owns) {
                    if (this.select(playerData, kit)) playerData.sendMessage(Lang.get("Kit", "Selected the kit, %s", kit.getName()));
                    else playerData.sendMessage(Lang.wrong("Kit", "You already selected %s!", kit.getName()));
                    menu.close();
                    return;
                }

                if (coins < price) {
                    playerData.sendMessage(Lang.wrong("Kit", "You need %s to purchase this kit!", (kit.getPrice() - coins) + " more coins"));
                    SoundUtil.send(playerData, Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 1f);
                    menu.close();
                    return;
                }

                statisticsManager.addKit(playerData, game.getName(), kit);
                this.select(playerData, kit);

                playerData.setCoins(coins - price);
                playerData.sendMessage(Lang.get("Kit", "You bought the kit, %s.", kit.getName()));
                SoundUtil.send(playerData, Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f);
                menu.close();
            });
            i++;
        }

        menu.open();
    }

    public void activate(PlayerData player) {
        Kit kit = this.get(player);
        if (kit == null) {
            return;
        }
        kit.activate(player);
    }

    public void applyAll() {
        for (Map.Entry<PlayerData, Kit> entries : selectedKit.entrySet()) {
            PlayerData data = entries.getKey();
            Kit kit = entries.getValue();
            kit.apply(data);
        }
    }

    public void updateAll() {
        for (Map.Entry<PlayerData, Kit> entries : selectedKit.entrySet()) {
            PlayerData data = entries.getKey();
            Kit kit = entries.getValue();
            kit.update(data);
        }
    }

    public boolean select(PlayerData player, Kit kit) {
        if (hasSelected(player, kit)) return false;
        this.selectedKit.put(player, kit);
        return true;
    }

    public void clear(PlayerData player) {
        this.selectedKit.remove(player);
    }

    public boolean hasSelected(PlayerData player, Kit kit) {
        Kit selected = this.get(player);
        return selected != null && selected.equals(kit);
    }

    public Kit get(PlayerData player) {
        return this.selectedKit.get(player);
    }

    public Kit getDefaultKit() {
        return this.overrideDefault ? this.kits.get(0) : KitManager.DEFAULT_KIT;
    }

    public Kit getKitByName(String name) {
        return this.getKits().stream()
                .filter(kit -> kit.getName().equals(name))
                .findFirst()
                .orElse(null);
    }
}
