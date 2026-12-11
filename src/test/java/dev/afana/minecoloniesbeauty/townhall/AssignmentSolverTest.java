package dev.afana.minecoloniesbeauty.townhall;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AssignmentSolverTest {
    @Test void improvesOnGreedyChoice() {
        assertArrayEquals(new int[]{1, 0}, AssignmentSolver.minimize(new long[][]{{1, 2}, {2, 100}}));
    }
    @Test void supportsCapacitySlotsAndUnassignedCitizens() {
        long[][] costs = {{0, 0, 1000}, {2, 2, 1000}, {10, 10, 1000}};
        var result = AssignmentSolver.minimize(costs);
        assertEquals(2, result[2]);
        assertEquals(1002, total(costs, result));
    }
    @Test void handlesLargePrioritiesAndNegativeSkillCosts() {
        long priority = 1_000_000_000_000_000L;
        long[][] costs = {{-priority - 100, -20, 0}, {-priority - 10, -80, 0}};
        assertArrayEquals(new int[]{0, 1}, AssignmentSolver.minimize(costs));
    }
    @Test void equalScoresPreferUnchangedPlacements() {
        assertArrayEquals(new int[]{1, 0}, AssignmentSolver.minimize(new long[][]{{-99, -100}, {-100, -99}}));
    }
    @Test void matchesExhaustiveSearchForSmallColonies() {
        var random = new Random(781342);
        for (int n = 1; n <= 5; n++) for (int repeat = 0; repeat < 100; repeat++) {
            long[][] costs = new long[n][n + 2];
            for (long[] row : costs) for (int j = 0; j < row.length; j++) row[j] = random.nextInt(201) - 100;
            int[] result = AssignmentSolver.minimize(costs);
            assertEquals(n, Arrays.stream(result).distinct().count());
            assertEquals(brute(costs, 0, new boolean[n + 2]), total(costs, result));
        }
    }
    @Test void rejectsInvalidMatricesAndAcceptsEmptyColony() {
        assertArrayEquals(new int[0], AssignmentSolver.minimize(new long[0][]));
        assertThrows(IllegalArgumentException.class, () -> AssignmentSolver.minimize(new long[][]{{1}, {2}}));
        assertThrows(IllegalArgumentException.class, () -> AssignmentSolver.minimize(new long[][]{{1, 2}, {3}}));
    }
    private static long total(long[][] costs, int[] assignment) {
        long sum = 0; for (int i = 0; i < costs.length; i++) sum += costs[i][assignment[i]]; return sum;
    }
    private static long brute(long[][] costs, int row, boolean[] used) {
        if (row == costs.length) return 0;
        long best = Long.MAX_VALUE;
        for (int j = 0; j < used.length; j++) if (!used[j]) {
            used[j] = true; best = Math.min(best, costs[row][j] + brute(costs, row + 1, used)); used[j] = false;
        }
        return best;
    }
}
