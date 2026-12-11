package dev.afana.minecoloniesbeauty.recipes;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class RecipeOrderTest {
    @Test void movesInBothDirectionsWithoutReorderingOtherRecipes() {
        var values = new ArrayList<>(List.of("a","b","c","d","e"));
        RecipeOrder.move(values,1,3);
        assertEquals(List.of("a","c","d","b","e"),values);
        RecipeOrder.move(values,3,1);
        assertEquals(List.of("a","b","c","d","e"),values);
    }
    @Test void supportsTopBottomAndNoChange() {
        var values = new ArrayList<>(List.of(1,2,3));
        RecipeOrder.move(values,2,0); assertEquals(List.of(3,1,2),values);
        RecipeOrder.move(values,0,2); assertEquals(List.of(1,2,3),values);
        RecipeOrder.move(values,1,1); assertEquals(List.of(1,2,3),values);
    }
    @Test void invalidPositionsCannotModifyTheList() {
        var values = new ArrayList<>(List.of(1,2,3));
        assertThrows(IllegalArgumentException.class, () -> RecipeOrder.move(values,0,3));
        assertThrows(IllegalArgumentException.class, () -> RecipeOrder.move(values,-1,1));
        assertFalse(RecipeOrder.valid(0,0,0));
        assertEquals(List.of(1,2,3),values);
    }
}
