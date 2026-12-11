package dev.afana.minecoloniesbeauty.composter;

public final class StockRules {
    public static final int INHERIT = -1;
    public static final int MAX = 1_000_000;
    public static boolean valid(int value) { return value >= INHERIT && value <= MAX; }
    public static int effective(int individual, int general) { return individual == INHERIT ? general : individual; }
    public static int surplus(int stored, int reserve) { return Math.max(0, stored - reserve); }
    /** Local ingredients do not reduce warehouse stock, but cannot bypass an unfilled reserve. */
    public static boolean mayProcessLocal(int stored, int reserve) { return stored >= Math.max(0, reserve); }
    private StockRules() { }
}
