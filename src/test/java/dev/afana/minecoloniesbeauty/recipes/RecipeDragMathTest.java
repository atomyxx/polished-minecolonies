package dev.afana.minecoloniesbeauty.recipes;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class RecipeDragMathTest {
    @Test void insertionMatchesTheHighlightedEdgeInBothDirections(){
        var down=RecipeDragMath.drop(10,40,0,95,200,0,true);
        assertEquals(3,down.boundary());assertEquals(2,down.index());
        var up=RecipeDragMath.drop(10,40,0,95,200,5,false);
        assertEquals(2,up.boundary());assertEquals(2,up.index());
        var reverse=RecipeDragMath.drop(10,40,0,95,200,5,true);
        assertEquals(3,reverse.boundary());assertEquals(3,reverse.index());
    }
    @Test void autoscrollAcceleratesOutsideTheListAndStopsInTheMiddle(){
        assertEquals(0,RecipeDragMath.speed(90,200));
        assertTrue(RecipeDragMath.speed(250,200)>RecipeDragMath.speed(205,200));
        assertTrue(RecipeDragMath.speed(-50,200)<RecipeDragMath.speed(-5,200));
        assertEquals(1000,RecipeDragMath.speed(10000,200));
    }
    @Test void scrolledListsUseContentCoordinates() {
        assertEquals(7,RecipeDragMath.target(100,51,255,110,150));
        assertEquals(99,RecipeDragMath.target(100,51,4950,149,150));
    }
    @Test void edgesClampToVisibleAreaAndValidRecipes() {
        assertEquals(5,RecipeDragMath.target(100,51,255,-100,150));
        assertEquals(7,RecipeDragMath.target(100,51,255,1000,150));
        assertEquals(0,RecipeDragMath.target(1,50,0,100,150));
        assertEquals(-1,RecipeDragMath.target(0,50,0,100,150));
    }
}
