package dev.afana.minecoloniesbeauty.crusher;

public final class CrusherAmounts {
    /** Whole crafting batches only, without requesting below-reserve stock for an incomplete batch. */
    public static int requestCount(int surplus, int inputPerCraft) {
        if (inputPerCraft <= 0 || surplus < inputPerCraft) return 0;
        int available = Math.min(64, surplus);
        return available - available % inputPerCraft;
    }
    private CrusherAmounts() { }
}
