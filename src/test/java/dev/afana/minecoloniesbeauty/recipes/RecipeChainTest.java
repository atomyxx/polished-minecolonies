package dev.afana.minecoloniesbeauty.recipes;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RecipeChainTest {
    private RecipeChain.Edge<String, String> edge(String from, String to) { return new RecipeChain.Edge<>(from, to, from + "->" + to); }
    private List<RecipeChain.Edge<String, String>> recipes() {
        return List.of(edge("water", "awkward"), edge("awkward", "night3"), edge("night3", "night8"),
            edge("night8", "splash8"), edge("night3", "splash3"), edge("splash3", "splash8"), edge("night8", "awkward"));
    }
    @Test void buildsOrderedChainWithoutTakingACycle() {
        assertEquals(List.of("water->awkward", "awkward->night3", "night3->night8", "night8->splash8"),
            RecipeChain.find("splash8", List.of("water"), recipes(), 32).orElseThrow());
    }
    @Test void knownIntermediateAvoidsUnneededPrerequisites() {
        assertEquals(List.of("night8->splash8"), RecipeChain.find("splash8", List.of("water", "night8"), recipes(), 32).orElseThrow());
    }
    @Test void exactTargetAndDepthLimitAreRespected() {
        assertTrue(RecipeChain.find("unknown", List.of("water"), recipes(), 32).isEmpty());
        assertTrue(RecipeChain.find("splash8", List.of("water"), recipes(), 2).isEmpty());
        assertFalse(RecipeChain.find("splash3", List.of("water"), recipes(), 32).orElseThrow().contains("night3->night8"));
    }
}
