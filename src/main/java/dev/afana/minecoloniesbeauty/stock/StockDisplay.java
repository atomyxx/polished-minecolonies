package dev.afana.minecoloniesbeauty.stock;

import java.util.*;

public final class StockDisplay {
    private StockDisplay() { }
    public static int parse(String text, int stackSize) {
        if (!text.matches("[0-9]{1,10}")) throw new IllegalArgumentException();
        long value = Long.parseLong(text);
        if (stackSize <= 0 || value < 1 || value > Integer.MAX_VALUE / stackSize) throw new IllegalArgumentException();
        return (int) value;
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
