package dev.afana.minecoloniesbeauty.stock;

import java.util.*;

public final class StockDisplay {
    public static final int MAX_STACKS = 999;
    private StockDisplay() { }
    public static int parse(String text, int stackSize) {
        if (!text.matches("[0-9]{1,10}")) throw new IllegalArgumentException();
        long value = Long.parseLong(text);
        int stacks = (int) Math.min(value, MAX_STACKS);
        if (stackSize <= 0 || stacks < 1 || stacks > Integer.MAX_VALUE / stackSize) throw new IllegalArgumentException();
        return stacks;
    }
    public static long items(int stacks, int stackSize) { return (long) stacks * stackSize; }
    public static List<String> reconcile(List<String> saved, List<String> current) {
        var remaining = new LinkedHashSet<>(current);
        var result = new ArrayList<String>();
        for (String key : saved) if (remaining.remove(key)) result.add(key);
        result.addAll(remaining);
        return result;
    }
}
