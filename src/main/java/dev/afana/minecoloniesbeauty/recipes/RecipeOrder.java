package dev.afana.minecoloniesbeauty.recipes;
import java.util.List;
public final class RecipeOrder {
    public static boolean valid(int size, int from, int to) { return from >= 0 && to >= 0 && from < size && to < size; }
    public static <T> void move(List<T> values, int from, int to) {
        if (!valid(values.size(), from, to)) throw new IllegalArgumentException("Invalid recipe position");
        if (from != to) values.add(to, values.remove(from));
    }
    private RecipeOrder() { }
}
