package dev.afana.minecoloniesbeauty.resources;

import org.junit.jupiter.api.Test;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;

class ResourceListLogicTest {
    @Test void searchHandlesRussianEnglishAndWhitespace() {
        assertTrue(ResourceListLogic.matches("Дубовые доски", " ДУБ "));
        assertTrue(ResourceListLogic.matches("Oak Planks", "plank"));
        assertTrue(ResourceListLogic.matches("Oak Planks", "  "));
        assertFalse(ResourceListLogic.matches("Oak Planks", "stone"));
        assertTrue(ResourceListLogic.matches("Écorce", "E\u0301CORCE"));
    }
    @Test void searchDoesNotDependOnOperatingSystemLocale() {
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertTrue(ResourceListLogic.matches("IRON", "iron"));
        } finally { Locale.setDefault(before); }
    }
    @Test void countsDecreaseWhenTakingItemsAndNeverGoNegative() {
        assertEquals(55, ResourceListLogic.toCollect(100, 25, 20));
        assertEquals(23, ResourceListLogic.toCollect(100, 25, 52));
        assertEquals(0, ResourceListLogic.toCollect(100, 25, 128));
        assertEquals(0, ResourceListLogic.toCollect(100, 120, 0));
    }
    @Test void filteringAndEmptyListsClampScrollPosition() {
        assertEquals(93, ResourceListLogic.clampOffset(999, 100, 7));
        assertEquals(0, ResourceListLogic.clampOffset(93, 3, 7));
        assertEquals(0, ResourceListLogic.clampOffset(93, 0, 7));
        assertEquals(0, ResourceListLogic.clampOffset(-1, 100, 7));
    }
    @Test void panelWidthDependsOnlyOnScreenSize() {
        assertEquals(106,ResourceListLogic.pinnedWidth(320));
        assertEquals(210,ResourceListLogic.pinnedWidth(640));
        assertEquals(100,ResourceListLogic.pinnedWidth(280));
    }
    @Test void pinnedPanelHalvesVisibleMarginWithoutCroppingPaper() {
        for (int width : new int[]{100, 128, 210}) {
            int transparent = (int) Math.ceil(width * 6.0 / 190);
            int edge = ResourceListLogic.pinnedPaperLeft(width) + transparent;
            assertTrue(edge >= 0);
            assertEquals(Math.round((4 + transparent) / 2.0f), edge);
        }
    }
    @Test void listClipsAtPaperInteriorAcrossGuiScales() {
        assertEquals(243, ResourceListLogic.paperContentBottom(8, 244));
        assertEquals(478, ResourceListLogic.paperContentBottom(8, 488));
        assertTrue(ResourceListLogic.paperContentBottom(8, 224) < 8 + 224 - 4);
    }
}
