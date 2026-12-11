package dev.afana.minecoloniesbeauty.recipes;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.afana.minecoloniesbeauty.recipes.TeachingDecision.Action.*;

class TeachingDecisionTest {
    @Test void onlyAnUnambiguousAcceptedRecipeIsTransferred() {
        assertEquals(TRANSFER, TeachingDecision.decide(1, true, false));
        assertEquals(CHOOSE, TeachingDecision.decide(2, true, false));
        assertEquals(CHOOSE, TeachingDecision.decide(100, true, false));
    }
    @Test void rejectionAndShiftPreserveTheChoice() {
        assertEquals(CHOOSE, TeachingDecision.decide(1, false, false));
        assertEquals(CHOOSE, TeachingDecision.decide(1, true, true));
    }
    @Test void missingRecipeDoesNotClearTheGrid() {
        assertEquals(NO_RECIPE, TeachingDecision.decide(0, false, false));
        assertEquals(NO_RECIPE, TeachingDecision.decide(0, true, true));
    }
}
