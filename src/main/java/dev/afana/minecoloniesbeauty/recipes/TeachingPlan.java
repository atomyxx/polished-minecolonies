package dev.afana.minecoloniesbeauty.recipes;

import java.util.*;
import java.util.function.Function;

/** Walk dependencies once in teaching order. Never propose a conversion back to an ancestor. */
public final class TeachingPlan {
    public record Step<K, R>(List<K> inputs, R recipe) {}
    private static final int LIMIT = 32;

    public static <K, R> List<R> missing(K output, List<K> inputs, Set<K> known,
                                        Function<K, List<Step<K, R>>> lookup) {
        var path = new HashSet<K>();
        path.add(output);
        var result = new LinkedHashMap<K, R>();
        for (K input : inputs) visit(input, path, known, result, lookup);
        return List.copyOf(result.values());
    }

    private static <K, R> void visit(K key, Set<K> path, Set<K> known, Map<K, R> result,
                                     Function<K, List<Step<K, R>>> lookup) {
        if (known.contains(key) || result.containsKey(key) || result.size() >= LIMIT
                || path.size() >= LIMIT || !path.add(key)) return;
        for (var step : lookup.apply(key)) {
            if (step.inputs().isEmpty() || !Collections.disjoint(path, step.inputs())) continue;
            for (K input : step.inputs()) visit(input, path, known, result, lookup);
            if (result.size() < LIMIT) result.put(key, step.recipe());
            break;
        }
        path.remove(key);
    }

    public static int slots(BitSet selected, boolean finalKnown) {
        return selected.cardinality() + (finalKnown ? 0 : 1);
    }

    private TeachingPlan() {}
}
