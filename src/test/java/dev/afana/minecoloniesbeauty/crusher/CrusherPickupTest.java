package dev.afana.minecoloniesbeauty.crusher;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CrusherPickupTest {
    @Test void requiresMoreThanTwoActualStacks(){
        for(int stackSize:new int[]{1,16,64}) {
            assertFalse(CrusherPickup.aboveThreshold(2*stackSize,stackSize));
            assertTrue(CrusherPickup.aboveThreshold(2*stackSize+1,stackSize));
        }
    }
}
