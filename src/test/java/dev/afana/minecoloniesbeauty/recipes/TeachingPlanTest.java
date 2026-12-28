package dev.afana.minecoloniesbeauty.recipes;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TeachingPlanTest {
    private static TeachingPlan.Step<String,String> step(String name, String... inputs) {
        return new TeachingPlan.Step<>(List.of(inputs), name);
    }

    @Test void sharedPrerequisiteIsTaughtOnceBeforeBothBranches() {
        var lookup = Map.of("a", List.of(step("A","c")), "b", List.of(step("B","c")),
            "c", List.of(step("C","raw")));
        assertEquals(List.of("C","A","B"), TeachingPlan.missing("root", List.of("a","b","a"),
            Set.of(), key -> lookup.getOrDefault(key,List.of())));
    }

    @Test void knownOrDisabledOutputsAreNotRetaught() {
        assertTrue(TeachingPlan.missing("stairs", List.of("planks"), Set.of("planks"),
            key -> { throw new AssertionError(key); }).isEmpty());
    }

    @Test void rejectsSelfAndReverseConversionsAndUsesAlternative() {
        var result = TeachingPlan.missing("block", List.of("ingot"), Set.of("nugget"),
            key -> List.of(step("loop","ingot"), step("reverse","block"), step("make","nugget")));
        assertEquals(List.of("make"), result);
    }

    @Test void finiteOnLongOrCyclicChains() {
        var result = TeachingPlan.missing(0, List.of(1), Set.of(),
            key -> List.of(new TeachingPlan.Step<>(List.of(key+1), key)));
        assertTrue(result.size() <= 32);
        assertEquals(1, result.get(result.size()-1));
        assertEquals(List.of("A"), TeachingPlan.missing("root", List.of("a"), Set.of(),
            key -> key.equals("a") ? List.of(step("A","b")) : List.of(step("B","a"))));
    }

    @Test void countOnlySelectedStepsAndMissingFinal() {
        BitSet selected = new BitSet();
        selected.set(0,3);
        assertEquals(4, TeachingPlan.slots(selected,false));
        selected.clear(1);
        assertEquals(3, TeachingPlan.slots(selected,false));
        assertEquals(2, TeachingPlan.slots(selected,true));
        selected.clear();
        assertEquals(1, TeachingPlan.slots(selected,false));
        assertEquals(0, TeachingPlan.slots(selected,true));
    }
}
