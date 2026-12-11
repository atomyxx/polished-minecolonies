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
    @Test void invalidCountsAndNativeIntegerOverflowAreRejected() {
        for(String value:List.of("","0","-1","1.5","2147483648","9999999999"))
            assertThrows(IllegalArgumentException.class,()->StockDisplay.parse(value,64));
        assertEquals(33554431,StockDisplay.parse("33554431",64));
        assertThrows(IllegalArgumentException.class,()->StockDisplay.parse("33554432",64));
        assertEquals(Integer.MAX_VALUE,StockDisplay.parse("2147483647",1));
    }
    @Test void customOrderSurvivesNativeResortingAndHandlesAddRemove() {
        assertEquals(List.of("b","a","c"),StockDisplay.reconcile(List.of("b","a"),List.of("a","c","b")));
        assertEquals(List.of("b","c"),StockDisplay.reconcile(List.of("b","a","b"),List.of("c","b")));
        assertEquals(List.of(),StockDisplay.reconcile(List.of("a"),List.of()));
    }
}
