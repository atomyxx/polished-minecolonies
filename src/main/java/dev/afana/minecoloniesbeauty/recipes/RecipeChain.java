package dev.afana.minecoloniesbeauty.recipes;

import java.util.*;

/** Finds a shortest dependency chain; visited nodes prevent cyclic mod recipes from looping. */
public final class RecipeChain {
    public record Edge<K, V>(K input, K output, V recipe) { }

    public static <K, V> Optional<List<V>> find(K target, Collection<K> roots, List<Edge<K, V>> edges, int limit) {
        Map<K, List<Edge<K, V>>> outgoing = new HashMap<>();
        for (var edge : edges) outgoing.computeIfAbsent(edge.input(), ignored -> new ArrayList<>()).add(edge);
        Map<K, Edge<K, V>> previous = new HashMap<>();
        Set<K> visited = new HashSet<>(roots);
        ArrayDeque<K> queue = new ArrayDeque<>(roots);
        while (!queue.isEmpty()) {
            K input = queue.remove();
            for (var edge : outgoing.getOrDefault(input, List.of())) {
                if (!visited.add(edge.output())) continue;
                previous.put(edge.output(), edge);
                if (edge.output().equals(target)) {
                    LinkedList<V> result = new LinkedList<>();
                    K key = target;
                    while (previous.containsKey(key)) {
                        var step = previous.get(key);
                        result.addFirst(step.recipe());
                        if (result.size() > limit) return Optional.empty();
                        key = step.input();
                    }
                    return Optional.of(List.copyOf(result));
                }
                queue.add(edge.output());
            }
        }
        return Optional.empty();
    }
    private RecipeChain() { }
}
