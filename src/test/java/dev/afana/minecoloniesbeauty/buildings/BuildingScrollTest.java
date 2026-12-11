package dev.afana.minecoloniesbeauty.buildings;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.zip.ZipFile;
import com.google.gson.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

class BuildingScrollTest {
    @Test void levelSelectionDoesNotMixDiningHallAndKitchen() {
        assertTrue(BlueprintNames.matches("cook1.blueprint","cook",1));
        assertTrue(BlueprintNames.matches("altcook1.blueprint","cook",1));
        assertFalse(BlueprintNames.matches("cookery1.blueprint","cook",1));
        assertFalse(BlueprintNames.matches("cook2.blueprint","cook",1));
        assertFalse(BlueprintNames.matches("cook11.blueprint","cook",1));
        assertTrue(BlueprintNames.matches("AltBuilder5.blueprint","builder",5));
    }
    @Test void oldScrollIsNoLongerShipped() throws Exception {
        try(var jar=new ZipFile(System.getProperty("addonJar"))){
            assertNull(jar.getEntry("data/polishedminecolonies/recipes/building_scroll.json"));
            assertNull(jar.getEntry("data/polishedminecolonies/advancements/recipes/building_scroll.json"));
            assertNull(jar.getEntry("dev/afana/minecoloniesbeauty/buildings/BuildingScrollItem.class"));
            assertNotNull(jar.getEntry("dev/afana/minecoloniesbeauty/client/buildings/BuildToolInfo.class"));
        }
    }
    @Test void buildToolContextUsesExistingStaticFields() throws Exception {
        try(var jar=new ZipFile(System.getProperty("structurizeJar"))){
            var node=new ClassNode();
            new ClassReader(jar.getInputStream(jar.getEntry("com/ldtteam/structurize/client/gui/WindowExtendedBuildTool.class"))).accept(node,0);
            for(String field:java.util.List.of("depth","currentBlueprintCat"))
                assertTrue(node.fields.stream().anyMatch(f->f.name.equals(field)&&f.desc.equals("Ljava/lang/String;")&&(f.access&Opcodes.ACC_STATIC)!=0));
        }
    }
}
