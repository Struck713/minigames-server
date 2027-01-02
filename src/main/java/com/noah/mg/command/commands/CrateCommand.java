package com.noah.mg.command.commands;

import com.noah.mg.command.Command;
import com.noah.mg.command.CommandReturn;
import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticManager;
import com.noah.mg.game.payout.PayoutType;
import com.noah.mg.player.SlimePlayer;
import com.noah.mg.util.Lang;
import com.noah.mg.util.RandomUtil;
import com.noah.mg.util.player.SoundUtil;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.ChatColor;
import org.bukkit.Sound;

import java.util.*;

public class CrateCommand extends Command {

    public static final java.util.Map<Pair<PayoutType, Integer>, Double> TABLE = new HashMap<>() {{
        put(Pair.of(PayoutType.COIN, 0), 10D);
        put(Pair.of(PayoutType.COIN, 250), 30D);
        put(Pair.of(PayoutType.COIN, 500), 15D);
        put(Pair.of(PayoutType.COIN, 1000), 5D);
        put(Pair.of(PayoutType.COIN, 1500), 1D);
        put(Pair.of(PayoutType.EXPERIENCE, 25), 10D);
        put(Pair.of(PayoutType.EXPERIENCE, 50), 5D);
        put(Pair.of(PayoutType.EXPERIENCE, 100), 1D);
        put(Pair.of(PayoutType.COSMETIC, 1), 8D);
    }};

    public static final double TABLE_TOTALS = TABLE.entrySet()
            .stream()
            .mapToDouble(Map.Entry::getValue)
            .sum();

    private static final int COINS_WHEN_EVERY_COSMETIC_IS_OWNED = 500;

    private CosmeticManager cosmeticManager;

    public CrateCommand(CosmeticManager cosmeticManager) {
        super("crate", Lang.helpMenu("Crate",
                "/crate amount",
                "/crate open",
                "/crate chances"));
        this.cosmeticManager = cosmeticManager;
    }

    @Override
    public CommandReturn execute(SlimePlayer data, String[] args) {
        if (args.length == 1) {
            int crates = data.getCrates();
            if (args[0].equalsIgnoreCase("amount")) {
                data.sendMessage(Lang.get("Crate", "You currently have %s.", Lang.number(crates, "crate")));
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("open")) {
                if (crates <= 0) {
                    data.sendMessage(Lang.wrong("Crate", "You don't have any crates!"));
                    return CommandReturn.EXIT;
                }

                this.roll(data);
                return CommandReturn.EXIT;
            }
            if (args[0].equalsIgnoreCase("chances")) {
                data.sendMessage(Lang.get("Crate", "Here are the crate chances:"));
                for (Map.Entry<Pair<PayoutType, Integer>, Double> entry : TABLE.entrySet()) {
                    Pair<PayoutType, Integer> pair = entry.getKey();
                    PayoutType type = pair.getKey();
                    int amount = pair.getValue();
                    double percentage = (entry.getValue() / TABLE_TOTALS) * 100;
                    data.sendMessage(ChatColor.GRAY + " - " + Lang.NUMBER_FORMAT.format(percentage) + "%: " + ChatColor.WHITE + type.getText(amount));
                }
                return CommandReturn.EXIT;
            }
        }
        return CommandReturn.HELP;
    }

    @Override
    public List<String> tabComplete(SlimePlayer data, String[] args) {
        return Arrays.asList("amount", "open", "chances");
    }

    public void roll(SlimePlayer player) {
        Pair<PayoutType, Integer> payout = RandomUtil.weightedRandom(TABLE.entrySet().stream(), new Random());
        PayoutType type = payout.getKey();
        int amount = payout.getValue();

        // Taken first: a cosmetic arrives later, and the crate must not be opened twice meanwhile.
        player.setCrates(player.getCrates() - 1);
        if (type == PayoutType.COSMETIC) this.rewardCosmetic(player);
        else {
            type.execute(player, amount);
            if (amount == 0) player.sendMessage(Lang.get("Crate", "Uh oh! You opened an %s.", "empty crate"));
            else player.sendMessage(Lang.get("Crate", "You found %s in the crate!", type.getText(amount)));
        }
        SoundUtil.send(player, Sound.BLOCK_CHEST_CLOSE, 1f, 1f);
    }

    private void rewardCosmetic(SlimePlayer player) {
        this.cosmeticManager.unlockRandom(player, new Random(), unlocked -> this.announceCosmetic(player, unlocked), () -> {
            player.setCrates(player.getCrates() + 1);
            player.sendMessage(Lang.wrong("Crate", "Your crate could not be opened, so you still have it."));
        });
    }

    private void announceCosmetic(SlimePlayer player, Optional<Cosmetic> unlocked) {
        if (unlocked.isPresent()) {
            Cosmetic cosmetic = unlocked.get();
            player.sendMessage(Lang.get("Crate", "You found the %s %s in the crate!", cosmetic.getName(), cosmetic.getType().getKey()));
            return;
        }

        PayoutType.COIN.execute(player, COINS_WHEN_EVERY_COSMETIC_IS_OWNED);
        player.sendMessage(Lang.get("Crate", "You own every cosmetic, so you found %s instead!", PayoutType.COIN.getText(COINS_WHEN_EVERY_COSMETIC_IS_OWNED)));
    }

}
