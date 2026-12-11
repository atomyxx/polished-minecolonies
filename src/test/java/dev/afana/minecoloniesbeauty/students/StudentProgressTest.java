package dev.afana.minecoloniesbeauty.students;
import com.minecolonies.core.util.ExperienceUtils;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class StudentProgressTest {
    @Test void usesCurrentLevelXpAgainstTheNativeThreshold() {
        double required = ExperienceUtils.getXPNeededForNextLevel(17);
        assertEquals(110.565,required,0.000001);
        assertEquals(43 / required,StudentProgress.fraction(43,required),0.000001);
        assertTrue(ExperienceUtils.getXPNeededForNextLevel(18) > required);
    }
    @Test void barsStayWithinBounds() {
        assertEquals(0,StudentProgress.fraction(-1,78));
        assertEquals(1,StudentProgress.fraction(80,78));
        assertEquals(0,StudentProgress.fraction(1,0));
        assertEquals(0,StudentProgress.fraction(Double.NaN,78));
        assertEquals(0.5,StudentProgress.fraction(39,78));
    }
    @Test void fractionsAreReadableWithoutRoundingUpToAFalseLevelUp() {
        assertEquals("43",StudentProgress.number(43));
        assertEquals("43.12",StudentProgress.number(43.129));
        assertEquals("77.99",StudentProgress.number(77.9999));
        assertEquals("0",StudentProgress.number(Double.NaN));
    }
}
