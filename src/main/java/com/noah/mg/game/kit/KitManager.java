package com.noah.mg.game.kit;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.SoundUtil;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;

import java.util.*;

public class KitManager {

    public static final Kit DEFAULT_KIT = new Kit("Default", "The kit of champions. The infamous default kit!", Material.GRASS_BLOCK, 0) {};

    @Getter @Setter
    private boolean overrideDefault = false;

    private Game game;
    private HashMap<SlimePlayer, Kit> selectedKit;
    @Getter private List<Kit> kits;

    public KitManager(Game game,  Kit... kits) {
        this.game = game;
        this.kits = new ArrayList<>(Arrays.asList(kits));
        this.selectedKit = new HashMap<>();
    }

    public void open(SlimePlayer playerData, com.noah.mg.player.KitManager playerKitManager) {
        playerKitManager.getDatabase().call("load the kits of " + playerData.getUUID(),
                () -> playerKitManager.load(playerData, this.game.getName()).getValue(),
                owned -> {
                    // They may have left the lobby, or the server, while it loaded.
                    if (playerData.isOnline() && playerData.getGame() == this.game) this.show(playerData, playerKitManager, owned);
                },
                failure -> playerData.sendMessage(Lang.wrong("Kit", "Your kits could not be loaded.")));
    }

    private void show(SlimePlayer playerData, com.noah.mg.player.KitManager playerKitManager, List<String> kits) {
        Menu menu = new Menu(playerData, "Kits", (int) (Math.ceil(this.kits.size() / 9D) * 9));

        int i = 0;
        for (Kit kit : this.getKits()) {
            int price = kit.getPrice();
            boolean owns = kits.contains(kit.getName());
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

                menu.close();
                playerKitManager.purchase(playerData, game.getName(), kit, () -> {
                    if (playerData.getGame() == this.game) this.select(playerData, kit);
                    playerData.sendMessage(Lang.get("Kit", "You bought the kit, %s.", kit.getName()));
                    SoundUtil.send(playerData, Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f);
                }, () -> playerData.sendMessage(Lang.wrong("Kit", "You could not purchase %s.", kit.getName())));
            });
            i++;
        }

        menu.open();
    }

    public void activate(SlimePlayer player) {
        Kit kit = this.get(player);
        if (kit == null) {
            return;
        }
        kit.activate(player);
    }

    public void applyAll() {
        for (Map.Entry<SlimePlayer, Kit> entries : selectedKit.entrySet()) {
            SlimePlayer data = entries.getKey();
            Kit kit = entries.getValue();
            kit.apply(data);
        }
    }

    public void updateAll() {
        for (Map.Entry<SlimePlayer, Kit> entries : selectedKit.entrySet()) {
            SlimePlayer data = entries.getKey();
            Kit kit = entries.getValue();
            kit.update(data);
        }
    }

    public boolean select(SlimePlayer player, Kit kit) {
        if (hasSelected(player, kit)) return false;
        this.selectedKit.put(player, kit);
        return true;
    }

    public void clear(SlimePlayer player) {
        this.selectedKit.remove(player);
    }

    public boolean hasSelected(SlimePlayer player, Kit kit) {
        Kit selected = this.get(player);
        return selected != null && selected.equals(kit);
    }

    public Kit get(SlimePlayer player) {
        return this.selectedKit.get(player);
    }

    public Kit getDefaultKit() {
        return this.kits.isEmpty() ? null : this.kits.get(0);
    }

    public Kit getKitByName(String name) {
        return this.getKits().stream()
                .filter(kit -> kit.getName().equals(name))
                .findFirst()
                .orElse(null);
    }
}
