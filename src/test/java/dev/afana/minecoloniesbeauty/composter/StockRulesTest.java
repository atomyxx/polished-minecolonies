package dev.afana.minecoloniesbeauty.composter;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StockRulesTest {
    @Test void individualValueWinsAboveAndBelowGeneral() {
        assertEquals(64, StockRules.effective(64, 16));
        assertEquals(4, StockRules.effective(4, 16));
        assertEquals(0, StockRules.effective(0, 16));
    }
    @Test void resetFollowsSubsequentGeneralChanges() {
        assertEquals(16, StockRules.effective(-1, 16));
        assertEquals(128, StockRules.effective(-1, 128));
    }
    @Test void reserveLeavesExactlyTheSpecifiedStock() {
        assertEquals(36, StockRules.surplus(100, StockRules.effective(64, 16)));
        assertEquals(84, StockRules.surplus(100, StockRules.effective(-1, 16)));
        assertEquals(100, StockRules.surplus(100, StockRules.effective(0, 16)));
        assertEquals(0, StockRules.surplus(64, 64));
        assertEquals(0, StockRules.surplus(10, 64));
    }
    @Test void rejectsInvalidAndUnboundedValues() {
        assertTrue(StockRules.valid(-1)); assertTrue(StockRules.valid(0));
        assertTrue(StockRules.valid(1_000_000));
        assertFalse(StockRules.valid(-2)); assertFalse(StockRules.valid(1_000_001));
        assertFalse(StockRules.valid(Integer.MAX_VALUE));
    }
}
