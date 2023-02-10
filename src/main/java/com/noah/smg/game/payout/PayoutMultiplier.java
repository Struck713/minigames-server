package com.noah.smg.game.payout;

public class PayoutMultiplier extends PayoutItem {

    private double multiplier;

    public PayoutMultiplier(PayoutType type, double multiplier, String reason) {
        super(type, 0, reason);
        this.multiplier = multiplier;
    }

    public PayoutItem construct(int total) {
        return new PayoutItem(this.getType(), (int) Math.ceil(this.multiplier * total), this.getReason());
    }


}
