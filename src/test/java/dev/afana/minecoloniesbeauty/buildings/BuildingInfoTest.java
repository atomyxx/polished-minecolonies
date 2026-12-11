package dev.afana.minecoloniesbeauty.buildings;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.nio.file.*;
import com.google.gson.JsonParser;
class BuildingInfoTest {
    @Test void recipeLabelsKeepOnlyNonVanillaSources(){
        assertEquals("Bread",RecipeLabels.label("Bread",List.of("null","minecraft:bread")));
        assertEquals("Fried Rice — Farmersdelight",RecipeLabels.label("Fried Rice",List.of("farmersdelight:fried_rice","farmersdelight:other")));
        assertEquals("Bread — Example",RecipeLabels.label("Bread",List.of("minecraft:bread","example:bread")));
    }
    @Test void wikiIntroductionsAreExpandedAndUseTheTargetVersion()throws Exception{
        var wiki=JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/polishedminecolonies/wiki/introductions.json"))).getAsJsonObject();
        assertEquals(51,wiki.size());
        for(var entry:wiki.entrySet()){assertFalse(entry.getValue().getAsString().contains("{%"),entry.getKey());assertFalse(entry.getValue().getAsString().contains("## Interface"),entry.getKey());}
        assertTrue(wiki.get("hospital").getAsString().contains("datapacks"));
        assertFalse(wiki.get("hospital").getAsString().contains("changed in the config file"));
        assertTrue(wiki.get("dyer").getAsString().contains("160"));
    }
}
