package dev.afana.minecoloniesbeauty.townhall;

import java.util.Arrays;

/** Rectangular Hungarian algorithm: globally minimum total cost, one distinct column per row. */
public final class AssignmentSolver {
    public static int[] minimize(long[][] costs) {
        int n = costs.length;
        if (n == 0) return new int[0];
        int m = costs[0].length;
        if (m < n || Arrays.stream(costs).anyMatch(row -> row.length != m)) throw new IllegalArgumentException("Invalid assignment matrix");
        long[] u = new long[n + 1], v = new long[m + 1];
        int[] p = new int[m + 1], way = new int[m + 1];
        for (int i = 1; i <= n; i++) {
            p[0] = i; int j0 = 0;
            long[] minimum = new long[m + 1]; Arrays.fill(minimum, Long.MAX_VALUE / 4);
            boolean[] used = new boolean[m + 1];
            do {
                used[j0] = true; int i0 = p[j0], j1 = 0; long delta = Long.MAX_VALUE / 4;
                for (int j = 1; j <= m; j++) if (!used[j]) {
                    long current = costs[i0 - 1][j - 1] - u[i0] - v[j];
                    if (current < minimum[j]) { minimum[j] = current; way[j] = j0; }
                    if (minimum[j] < delta) { delta = minimum[j]; j1 = j; }
                }
                for (int j = 0; j <= m; j++) {
                    if (used[j]) { u[p[j]] += delta; v[j] -= delta; } else minimum[j] -= delta;
                }
                j0 = j1;
            } while (p[j0] != 0);
            do { int j1 = way[j0]; p[j0] = p[j1]; j0 = j1; } while (j0 != 0);
        }
        int[] result = new int[n];
        for (int j = 1; j <= m; j++) if (p[j] != 0) result[p[j] - 1] = j - 1;
        return result;
    }
    private AssignmentSolver() { }
}
