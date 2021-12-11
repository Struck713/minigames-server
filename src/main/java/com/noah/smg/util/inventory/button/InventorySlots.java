package com.noah.smg.util.inventory.button;

public class InventorySlots {
    public static final int SINGLE_ROW = 9;
    public static final int DOUBLE_ROW = 18;
    public static final int ABNORMNAL_1 = 36;
    public static final int ABNORMNAL_2 = 45;
    public static final int SINGLE_CHEST = 27;
    public static final int DOUBLE_CHEST = 54;

    public int getClosestValue(final int num) {
        return (int) (Math.ceil(num / 9.0) * 9.0);
    }
}
