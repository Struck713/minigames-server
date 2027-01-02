package com.noah.mg.game.kit;

import com.noah.mg.ServerConstants;
import com.noah.mg.game.Game;
import com.noah.mg.menu.Menu;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.item.ItemBuilder;
import com.noah.mg.util.player.SoundUtil;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/** Lets a player select one of their kits for a game, or buy another. */
public class KitMenu extends Menu {

    private final SlimePlayer player;
    private final Game game;
    private final KitManager kitManager;
    private final OwnedKitManager ownedKitManager;

    public static void open(SlimePlayer player, Game game, OwnedKitManager ownedKitManager) {
        ownedKitManager.getDatabase().call("load the kits of " + player.getUUID(),
                () -> ownedKitManager.load(player, game.getName()).owned(),
                owned -> {
                    // They may have left the lobby, or the server, while it loaded.
                    if (player.isOnline() && player.getGame() == game) new KitMenu(player, game, ownedKitManager, owned).open();
                },
                failure -> player.sendMessage(Lang.wrong("Kit", "Your kits could not be loaded.")));
    }

    private KitMenu(SlimePlayer player, Game game, OwnedKitManager ownedKitManager, List<String> owned) {
        super(player, "Kits", sizeFor(game.getKitManager().getKits().size()));
        this.player = player;
        this.game = game;
        this.kitManager = game.getKitManager();
        this.ownedKitManager = ownedKitManager;

        List<Kit> kits = this.kitManager.getKits();
        for (int slot = 0; slot < kits.size(); slot++) {
            Kit kit = kits.get(slot);
            if (owned.contains(kit.getName())) this.addButton(slot, this.ownedItem(kit), clickType -> this.select(kit));
            else this.addButton(slot, this.itemFor(kit,
                    ChatColor.GRAY + "This kit cost " + ChatColor.WHITE + kit.getPrice() + " coins" + ChatColor.GRAY + ".",
                    ChatColor.RED + "Click to purchase."), clickType -> this.purchase(kit));
        }
    }

    private ItemStack ownedItem(Kit kit) {
        return this.itemFor(kit, this.kitManager.hasSelected(this.player, kit)
                ? ChatColor.RED + "You have selected this kit!"
                : ChatColor.GREEN + "Click to select!");
    }

    private ItemStack itemFor(Kit kit, String... action) {
        return new ItemBuilder(kit.getMaterial())
                .name(ServerConstants.PRIMARY_COLOR + kit.getName())
                .lore(ChatColor.GRAY + kit.getDescription() + "\n \n" + String.join("\n", action))
                .build();
    }

    private void select(Kit kit) {
        if (this.kitManager.select(this.player, kit)) this.player.sendMessage(Lang.get("Kit", "Selected the kit, %s", kit.getName()));
        else this.player.sendMessage(Lang.wrong("Kit", "You already selected %s!", kit.getName()));
        this.close();
    }

    private void purchase(Kit kit) {
        this.close();

        int missing = kit.getPrice() - this.player.getCoins();
        if (missing > 0) {
            this.player.sendMessage(Lang.wrong("Kit", "You need %s to purchase this kit!", missing + " more coins"));
            SoundUtil.send(this.player, Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 1f);
            return;
        }

        this.ownedKitManager.purchase(this.player, this.game.getName(), kit, () -> {
            if (this.player.getGame() == this.game) this.kitManager.select(this.player, kit);
            this.player.sendMessage(Lang.get("Kit", "You bought the kit, %s.", kit.getName()));
            SoundUtil.send(this.player, Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f);
        }, () -> this.player.sendMessage(Lang.wrong("Kit", "You could not purchase %s.", kit.getName())));
    }

}
