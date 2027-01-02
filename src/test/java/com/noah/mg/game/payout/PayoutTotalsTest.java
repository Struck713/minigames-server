package com.noah.mg.game.payout;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PayoutTotalsTest {

    @Test
    void aBonusOfOneDoublesTheBase() {
        List<PayoutItem> paid = PayoutTotals.applyBonuses(List.of(
                coins(25),
                new PayoutBonus(PayoutType.COIN, 1, "double coins")));

        assertEquals(50, PayoutTotals.total(paid, PayoutType.COIN));
    }

    @Test
    void bonusesWorkFromTheBaseAndNotFromEachOther() {
        List<PayoutItem> paid = PayoutTotals.applyBonuses(List.of(
                new PayoutBonus(PayoutType.COIN, 1, "double coins"),
                coins(100),
                new PayoutBonus(PayoutType.COIN, 0.5, "rank"),
                coins(20)));

        assertEquals(List.of(100, 20, 120, 60), paid.stream().map(PayoutItem::getValue).toList());
    }

    @Test
    void aBonusOnlyCountsItemsOfItsOwnType() {
        List<PayoutItem> paid = PayoutTotals.applyBonuses(List.of(
                coins(25),
                new PayoutItem(PayoutType.EXPERIENCE, 5, "Participation"),
                new PayoutBonus(PayoutType.EXPERIENCE, 1, "rank")));

        assertEquals(25, PayoutTotals.total(paid, PayoutType.COIN));
        assertEquals(10, PayoutTotals.total(paid, PayoutType.EXPERIENCE));
    }

    @Test
    void fractionsOfABonusRoundUp() {
        List<PayoutItem> paid = PayoutTotals.applyBonuses(List.of(
                coins(25),
                new PayoutBonus(PayoutType.COIN, 0.5, "rank")));

        assertEquals(38, PayoutTotals.total(paid, PayoutType.COIN));
    }

    private static PayoutItem coins(int value) {
        return new PayoutItem(PayoutType.COIN, value, "test");
    }
}
