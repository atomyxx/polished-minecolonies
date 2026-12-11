package dev.afana.minecoloniesbeauty.research;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ResearchNavigationTest {
    @Test void onlyUnlockablesUseFitAsMinimumZoom() {
        assertEquals(0.29, ResearchNavigation.minimumZoom("civilian", 612, 312, 1200, 1800));
        assertEquals(0.29, ResearchNavigation.minimumZoom("combat", 612, 312, 1200, 1800));
        assertEquals(0.29, ResearchNavigation.minimumZoom("technology", 612, 312, 1200, 1800));
        assertEquals(ResearchNavigation.fit(612, 312, 1200, 1800),
            ResearchNavigation.minimumZoom("unlockables", 612, 312, 1200, 1800));
    }
    @Test void lockedLastColumnStopsAtActualTreeEdge() {
        assertEquals(215, ResearchNavigation.columnWidth(860, 1268));
        assertEquals(193, ResearchNavigation.columnWidth(1075, 1268));
        assertEquals(0, ResearchNavigation.columnWidth(1290, 1268));
    }
    @Test void searchMatchesAllWordsAcrossNameAndEffectIgnoringCase() {
        assertTrue(ResearchNavigation.matches("Higher Learning: Citizen capacity +25", "  CAPACITY learning "));
        assertFalse(ResearchNavigation.matches("Higher Learning: Citizen capacity +25", "learning armor"));
        assertTrue(ResearchNavigation.matches("Keen", " "));
    }
    @Test void fitUsesBothDimensionsWithoutUpscalingSmallTrees() {
        assertEquals(0.5, ResearchNavigation.fit(612, 412, 1200, 800), 0.0001);
        assertEquals(0.25, ResearchNavigation.fit(612, 212, 1200, 800), 0.0001);
        assertEquals(1, ResearchNavigation.fit(612, 412, 200, 100));
        assertTrue(Double.isFinite(ResearchNavigation.fit(0, 0, 0, 0)));
    }
    @Test void navigationWrapsAndHandlesNoResults() {
        assertEquals(0, ResearchNavigation.nextIndex(2, 1, 3));
        assertEquals(2, ResearchNavigation.nextIndex(0, -1, 3));
        assertEquals(-1, ResearchNavigation.nextIndex(0, 1, 0));
    }
}

