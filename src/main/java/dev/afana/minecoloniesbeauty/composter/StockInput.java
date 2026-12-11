package dev.afana.minecoloniesbeauty.composter;

/** Blank is inheritance; only unsigned whole numbers can be entered. Old larger saved values are preserved. */
public final class StockInput {
    public static int parse(String text) {
        if (text.isBlank()) return StockRules.INHERIT;
        if (!text.matches("[0-9]{1,7}")) throw new IllegalArgumentException("Invalid reserve");
        int value = Integer.parseInt(text);
        if (!StockRules.valid(value)) throw new IllegalArgumentException("Invalid reserve");
        return value;
    }
    public static String display(int value) { return value == StockRules.INHERIT ? "" : Integer.toString(value); }
    private StockInput() { }
}
