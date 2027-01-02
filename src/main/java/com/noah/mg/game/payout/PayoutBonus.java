package com.noah.mg.game.payout;

/** Extra on top of the base payout: a fraction of 1 pays the base twice. */
public class PayoutBonus extends PayoutItem {

    private double bonusFraction;

    public PayoutBonus(PayoutType type, double bonusFraction, String reason) {
        super(type, 0, reason);
        this.bonusFraction = bonusFraction;
    }

    public PayoutItem construct(int baseTotal) {
        return new PayoutItem(this.getType(), (int) Math.ceil(this.bonusFraction * baseTotal), this.getReason());
    }

}
