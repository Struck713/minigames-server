package com.noah.mg.game.payout;

import java.util.ArrayList;
import java.util.List;

public final class PayoutTotals {

    private PayoutTotals() {}

    /**
     * Replaces each bonus with the item it is worth, listed after the base items. Every bonus is
     * worked out from the base items alone, so bonuses do not compound.
     */
    public static List<PayoutItem> applyBonuses(List<PayoutItem> items) {
        List<PayoutItem> baseItems = items.stream().filter(item -> !(item instanceof PayoutBonus)).toList();

        List<PayoutItem> paidItems = new ArrayList<>(baseItems);
        for (PayoutItem item : items) {
            if (item instanceof PayoutBonus bonus) paidItems.add(bonus.construct(total(baseItems, bonus.getType())));
        }
        return paidItems;
    }

    public static int total(List<PayoutItem> items, PayoutType type) {
        return items.stream().filter(item -> item.getType() == type).mapToInt(PayoutItem::getValue).sum();
    }

}
