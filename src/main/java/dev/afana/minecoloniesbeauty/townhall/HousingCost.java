package dev.afana.minecoloniesbeauty.townhall;

/** Distance objective with a 50-block tavern penalty; equal distances prefer a house. */
public final class HousingCost {
    public static long cost(double distance, boolean tavern, boolean changed, int citizens) {
        long travel = Math.min(1_000_000_000L, Math.round(distance * 1000));
        return (travel + (tavern ? 50_000L : 0)) * (3L * citizens + 1)
            + (tavern ? 2 : 0) + (changed ? 1 : 0);
    }
    private HousingCost() { }
}
