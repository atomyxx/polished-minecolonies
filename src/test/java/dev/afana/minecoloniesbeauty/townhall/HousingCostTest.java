package dev.afana.minecoloniesbeauty.townhall;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HousingCostTest {
    @Test void tavernNeedsMoreThanFiftyBlocksOfSavings() {
        long house = HousingCost.cost(100, false, true, 10);
        assertTrue(HousingCost.cost(51, true, false, 10) > house);
        assertTrue(HousingCost.cost(50, true, false, 10) > house);
        assertTrue(HousingCost.cost(49, true, true, 10) < house);
    }
    @Test void citizensWithoutWorkPreferHouses() {
        assertTrue(HousingCost.cost(0, false, true, 10) < HousingCost.cost(0, true, false, 10));
    }
    @Test void homelessCitizenUsesTavernWhenHouseCapacityIsExhausted() {
        long homeless = 1_000_000_000_000_000L;
        long[][] costs = {
            {HousingCost.cost(1, false, false, 2), HousingCost.cost(100, true, true, 2), homeless * 2, homeless * 2},
            {HousingCost.cost(100, false, true, 2), HousingCost.cost(1, true, true, 2), homeless, homeless}
        };
        assertArrayEquals(new int[]{0, 1}, AssignmentSolver.minimize(costs));
    }
    @Test void maximumColonyTravelCostsCannotOutweighHousingOneCitizen() {
        assertTrue(512 * HousingCost.cost(Double.MAX_VALUE, true, true, 512) < 1_000_000_000_000_000L);
    }
}
