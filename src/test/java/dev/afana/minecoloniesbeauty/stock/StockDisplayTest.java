package dev.afana.minecoloniesbeauty.stock;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class StockDisplayTest {
    @Test void stackSizesUseTheItemsActualMaximum() {
        assertEquals(128,StockDisplay.items(2,64));
        assertEquals(32,StockDisplay.items(2,16));
        assertEquals(2,StockDisplay.items(2,1));
    }
    @Test void invalidCountsAreRejected() {
        for(String value:List.of("","0","-1","1.5","10000000000"))
            assertThrows(IllegalArgumentException.class,()->StockDisplay.parse(value,64));
        assertThrows(IllegalArgumentException.class,()->StockDisplay.parse("1",0));
    }
    @Test void editMatchesNativeStackLimit() {
        for (int size : List.of(1, 16, 64)) {
            assertEquals(998, StockDisplay.parse("998", size));
            assertEquals(999, StockDisplay.parse("999", size));
            assertEquals(999, StockDisplay.parse("1000", size));
            assertEquals(999, StockDisplay.parse("9999999999", size));
        }
    }
    @Test void customOrderSurvivesNativeResortingAndHandlesAddRemove() {
        assertEquals(List.of("b","a","c"),StockDisplay.reconcile(List.of("b","a"),List.of("a","c","b")));
        assertEquals(List.of("b","c"),StockDisplay.reconcile(List.of("b","a","b"),List.of("c","b")));
        assertEquals(List.of(),StockDisplay.reconcile(List.of("a"),List.of()));
    }
}
